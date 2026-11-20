# ql-member-app / ql-web-app 压测下探针饥饿故障 — 根因分析

> 时间：2026-11-08 23:00–23:20（Asia/Shanghai）
> 集群：c-cldj6（prod，namespace `snowy-cloud`）
> 现象：Rancher 显示 `ql-member-app`、`ql-web-app` 状态 `Updating`，提示 `Deployment does not have minimum availability.`

## 一、结论摘要

**根因：Tomcat 业务线程池被压测流量打满，探针与业务共用同一端口/同一线程池，导致 health 端点排队超时 → liveness 探针 SIGKILL 容器 → 重启后再次被打满 → 活锁，可用副本长期不足。**

不是应用启动失败，不是资源不足，不是镜像问题，不是配置中心问题。

## 二、实时证据（2026-11-08 23:15–23:20）

| 证据 | 数值 | 说明 |
|---|---|---|
| 压测机 `47.93.113.97` JMeter 引擎 | 3 个（1097/1098/1099），23:14 启动 | 压测正在进行 |
| 压测机 ESTABLISHED 连接 | **4,986** | 持续高压 |
| `ql-member-app` Pod 线程数 | **281 / 286 / 278 / 291** | 基础线程 ~80-100 + Tomcat max 200 = 满 |
| `ql-web-app` Pod 线程数 | **297 / 296** | 同上 |
| 未就绪 Pod（ksst6/wltsr/bpf9s） | 线程数同为 278–296，进程存活 | **线程饥饿的铁证** |
| 节点 CPU | .38 = 69%，.39 = 52% | 有压力但未饱和 |
| 节点内存 | 42%–67% | 充裕 |
| OOM / 驱逐事件 | **无** | 排除 OOM |
| 直连 `ql-member-app:9110`（port-forward 绕过 APISIX） | **HTTP 200 / 105ms**，health `UP` / 98ms | 应用本身正常 |

### 探针配置（两个 Deployment 相同）

```
startupProbe:   httpGet /actuator/health/readiness on port http(业务端口)
                periodSeconds=10  timeoutSeconds=5  failureThreshold=60
readinessProbe: httpGet /actuator/health/readiness on port http(业务端口)
                periodSeconds=5   timeoutSeconds=5  failureThreshold=3
livenessProbe:  httpGet /actuator/health/liveness  on port http(业务端口)
                periodSeconds=20  timeoutSeconds=5  failureThreshold=3
terminationGracePeriodSeconds: 30
```

**关键缺陷：探针打的是业务端口（9110 / 9101），与业务请求共用同一个 Tomcat 线程池。**

### 应用侧配置（Nacos `ql-member-app-prod.yaml`）

- 未配置 `server.tomcat.threads.max` → 使用 Spring Boot 默认 **200**
- `hikari.maximum-pool-size: 20` → DB 连接池仅 20

## 三、根因链

```
压测流量（~5000 并发，入口 wx.juqinglan.com:9080 → APISIX → ql-*-app）
  ↓
Tomcat worker 线程池（max 200）被业务请求占满，总线程数升至 280–300
  ↓
/actuator/health/{liveness,readiness} 与业务共用同一端口 → 排不进线程池
  ↓
5s timeoutSeconds 内拿不到响应 → "context deadline exceeded"
  ↓
readiness 失败 → Pod 从 Service endpoints 摘除（但线程依旧满）
liveness 失败 3 次（3 × 20s = 60s）→ kubelet SIGKILL 容器，exit 137
  ↓
容器重启 → JVM 17–21s 启动（日志确认 "Started QlMemberApp in 17.375 seconds"）
  ↓
启动完成立即接流量 → 再次打满 → 再被杀
  ↓
死循环（活锁）→ ready 长期 2/4、1/2，甚至 0/2
  ↓
Rancher: "Deployment does not have minimum availability."
```

### 关键区分：两种 probe 报错含义不同

| 报错 | 含义 | 出现时机 |
|---|---|---|
| `dial tcp ...: connection refused` | JVM 进程不存在（正在重启/刚启动） | 容器被杀后的重启窗口 |
| `context deadline exceeded (Client.Timeout exceeded)` | **端口在监听，但 5s 内无响应 = 线程饥饿** | 业务高峰期 |

两者的交替出现，正是"被打死—重启—再被打死"循环的外在表现。

## 四、已排除的假设（附证据）

| 假设 | 排除依据 |
|---|---|
| 应用启动失败 | 日志 `Started QlMemberApp in 17.375 seconds` + `QLMEMBERAPP STARTING SUCCESS`，每轮重启都能正常启动 |
| 镜像/配置错误 | 直连 port-forward 返回 HTTP 200 / 105ms，health `UP` |
| 节点资源不足 | CPU 峰值 69%、内存 67%，无 OOM，无驱逐 |
| Nacos 不可用 | Nacos gRPC 连接正常，服务注册/订阅日志正常 |
| APISIX 故障 | 80/443 正常响应（301/405，46-91ms）；**注：本机曾测得 502 是本地 mihomo 代理（127.0.0.1:7891）伪造，绕过代理后 9080 公网不可达，与集群无关** |
| Service endpoint 配置错误 | endpoints 正常列出 4 个 Pod IP |

## 五、次要问题（不导致本次不可用，但需处理）

1. **`TooManyResultsException: Expected one result (or null) to be returned by selectOne(), but found: 2`**
   - 接口：`/feign/client/login/user/getClientUserByAccount`
   - 库表：`ql-cloud-ent.client_user`（292 万行），至少 10 个 `ACCOUNT` 存在 2 条重复记录
   - 影响：该账号登录请求必抛异常，污染压测结果
2. **压测期间执行发布**：`kubectl set image` 于 23:04:10 更新 `ql-web-app`（RS f89d5c745 / revision 28），与压测叠加放大故障
3. **压测请求未携带 token**：日志显示 `token:TOKEN_MISSING`，走的是放行路径

## 六、解决方案

### P0 — 立即止血（不改变架构，最快恢复）

1. **暂停压测**（最直接，唯一能让活锁自解的动作）
2. 或临时放宽探针，让服务在压测下不自杀：
   ```yaml
   livenessProbe:  timeoutSeconds: 20  failureThreshold: 6
   readinessProbe: timeoutSeconds: 20  failureThreshold: 6
   ```
   > 代价：真实故障的发现时间从 60s 拉长到 120s+

### P1 — 根本修复（推荐，四项独立生效）

**1. 探针与业务线程池隔离（最关键）**

在 Nacos 配置中增加独立管理端口：

```yaml
management:
  server:
    port: 9191          # 独立 Tomcat，独立线程池
  endpoints:
    web:
      exposure:
        include: health
```

Deployment 增加 `management` 端口并改探针指向它：

```yaml
ports:
  - name: http
    containerPort: 9110
  - name: management
    containerPort: 9191
livenessProbe:
  httpGet: { path: /actuator/health/liveness,  port: management }
readinessProbe:
  httpGet: { path: /actuator/health/readiness, port: management }
startupProbe:
  httpGet: { path: /actuator/health/readiness, port: management }
```

效果：业务线程池打满时，actuator 拥有独立线程池，探针仍能正常响应，不再误杀。

**2. 扩大 Tomcat 线程池**

```yaml
server:
  tomcat:
    threads:
      max: 500
    accept-count: 500
```
> 前提：同步放大后端承载能力，否则只是把排队点后移。

**3. 放大 Hikari 连接池**

```yaml
spring.datasource.hikari.maximum-pool-size: 20 → 50~100
```
> 需先确认 RDS 实例 `max_connections` 余量；4 个 member 副本 × 100 = 400 连接。

**4. Feign 显式超时**（当前为阻塞式 `HttpURLConnection`）

```yaml
feign:
  client:
    config:
      default:
        connectTimeout: 2000
        readTimeout: 5000
```

### P2 — 数据修复

```sql
-- 定位重复
SELECT ACCOUNT, COUNT(*) c FROM `ql-cloud-ent`.client_user GROUP BY ACCOUNT HAVING c>1;
```
处理方式二选一：
- 清理重复行（保留最新），并加 `UNIQUE(ACCOUNT)` 约束防复发
- 或将 `getClientUserByAccount` 的查询由 `selectOne` 改为 `selectList` 取首条（代码层兜底）

### P3 — 流程约束

- **压测窗口内冻结发布**：本次 `kubectl set image`（23:04）与压测叠加，直接放大故障
- 压测前先完成 P1-1 与 P1-2 调优，再做容量验证

## 七、验证方法（修复后）

1. `kubectl -n snowy-cloud exec <pod> -- sh -c 'p=$(pgrep -f java|head -1); cat /proc/$p/status|grep Threads'` — 线程数应稳定低于 max 值
2. 压测达到目标并发时，`/actuator/health/readiness` 应保持 < 1s 响应
3. `kubectl -n snowy-cloud get deploy` 的 `AVAILABLE` 应等于 `UP-TO-DATE`
4. 观察 30 分钟无 `Liveness probe failed` / `Killing` 事件

## 八、附：本次排查中的一次误判（供后来者避坑）

初次用 `curl` 访问 `http://wx.juqinglan.com:9080/...` 得到 **502 + 精确 5.000s TTFB**，一度误判为 APISIX 上游故障。

实际是本机 `mihomo` 代理（`HTTP_PROXY=http://127.0.0.1:7891`）无法转发该端口，伪造了 502。响应头中的 `Proxy-Connection: keep-alive` 是代理特征。

**教训：排障时 curl 请求一律加 `--noproxy '*'` 复核；`/dev/tcp` 端口探测与 curl 结果冲突时，先怀疑本地代理。**