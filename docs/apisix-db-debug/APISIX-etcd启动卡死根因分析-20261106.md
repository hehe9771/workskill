# APISIX 数据库（etcd）启动卡死根因分析

> 分析对象：ACK 集群（4× ECS，v1.37.1-aliyun.1），namespace `ingress-apisix`，Helm release `apisix`（chart apisix-1.4.0 / APISIX 3.3.0）
> 操作入口：外部管理机 `121.41.221.253`（内网 `172.28.154.33`，VPC `vpc-bp15skgfpkgqcq5rhlj7w`，vSwitch `172.28.144.0/20`）
> 分析时间：2026-11-06

---

## 一、结论（一句话）

**"数据库卡死"不是 etcd 本身的问题，是存储层挂了**：etcd 的 PVC 走阿里云 NAS（StorageClass `alicloud-nas-subpath`），kubelet 在节点上执行 `NodePublishVolume` 挂载时，**NFS 2049 连不上 NAS 挂载点 `10.67.35.44`（每次 30s i/o timeout，无限重试）**，导致 3 个 etcd Pod 永久卡在 `ContainerCreating`，进而 APISIX / ingress-controller 卡在 `Init:0/1`（wait-etcd）、dashboard 进 `CrashLoopBackOff`。

---

## 二、现场证据链

### 1. 表面症状

```
NAME                                         READY   STATUS              RESTARTS   AGE
apisix-5db9fd7c89-2g78s                      0/1     Init:0/1            0          61m
apisix-dashboard-6c7fd96775-gg62j            0/1     CrashLoopBackOff    18         61m
apisix-etcd-0                                0/1     ContainerCreating   0          61m
apisix-etcd-1                                0/1     ContainerCreating   0          61m
apisix-etcd-2                                0/1     ContainerCreating   0          61m
apisix-ingress-controller-5fb7f4fcbd-77p9b   0/1     Init:0/1            0          61m
```

### 2. etcd Pod 事件（决定性证据）

```
$ kubectl -n ingress-apisix describe pod apisix-etcd-0
Warning  FailedMount  56s (x29 over 57m)  kubelet
  MountVolume.SetUp failed for volume "nas-d792ce6e-1d68-4bf1-a805-4d0129d0eae9" :
  rpc error: code = InvalidArgument desc = cannot connect to nas host
  002gorlitl6znqpsxkq-yfj0.cn-hangzhou.nas.aliyuncs.com: dial tcp 10.67.35.44:2049: i/o timeout
```

三个 etcd Pod 事件完全一致（对应三块 PV）。

### 3. 存储配置

| 项 | 值 |
|---|---|
| StorageClass | `alicloud-nas-subpath`（集群默认 SC） |
| 文件系统 | `002gorlitl6znqpsxkq` |
| 挂载点 | `002gorlitl6znqpsxkq-yfj0.cn-hangzhou.nas.aliyuncs.com` → **`10.67.35.44`** |
| PV 子路径 | `/k8s/nas-<pv-name>` |
| 挂载参数 | `nolock,tcp,noresvport` / `vers=3` |
| volumeBindingMode | Immediate |
| 自愈任务模板 | `volumeClaimTemplates` 未指定 storageClass → 落到默认 SC（NAS） |

三个 PVC 全部 `Bound`（PVC/PV 绑定成功 ≠ 网络可达，PV 的 subpath 由云侧创建，不经过节点 NFS）。

### 4. 网络对照实验（同一台管理机）

| 目标 | 结果 |
|---|---|
| 集群节点 `172.28.154.37/.38/.39/.40` ping | **OK** |
| API Server `172.28.154.35:6443` | **OK** |
| 云元数据 `100.100.100.200:80` | **OK** |
| NAS 挂载点 `10.67.35.44` ping | **100% 丢包** |
| NAS 挂载点 `10.67.35.44` 端口 111 / **2049** / 22 / 80 / 443 | **全部超时** |
| `tracepath 10.67.35.44` | 5 跳全 `no reply` |

结论：管理机与集群节点的内网通信完全正常，唯独到 `10.67.35.44` 这个地址无任何响应 → **不是节点网络故障，是 NAS 挂载点所在网络不可达**。

### 5. 节点侧同样的失败

`kube-system/csi-plugin`（每节点 4/4 Running）日志，在 `.37`/`.39`/`.40` 三个节点上一致重复：

```
E1105 15:40:59 interceptors.go:42 "GRPC error" err="... cannot connect to nas host
  002gorlitl6znqpsxkq-yfj0.cn-hangzhou.nas.aliyuncs.com: dial tcp 10.67.35.44:2049: i/o timeout"
  method="NodePublishVolume"
```

且 `--since=2h` 内 **0 条成功挂载记录** —— 从 Pod 创建（23:06:28）起就没有一次挂载成功过，不存在"曾经能用后来坏了"。

### 6. 上层组件的连锁反应

```
apisix-dashboard 日志：
  ERROR server/store.go:32  init stores fail: etcd get failed: context deadline exceeded
  ERROR cmd/root.go:87      The Manager API server start failed: etcd get failed: context deadline exceeded
  → 直接退出 → CrashLoopBackOff
```

`apisix` 与 `apisix-ingress-controller` 的 init 容器名都是 `wait-etcd`，etcd Service（`apisix-etcd:2379`）无后端 → init 永久阻塞。

---

## 三、依赖链（为什么一个存储问题能让整栈"卡死"）

```
NAS 挂载点 10.67.35.44:2049 不可达
        └─ csi-plugin NodePublishVolume 超时（30s）→ kubelet 无限重试
              └─ apisix-etcd-0/1/2 永远 ContainerCreating（无 Pod IP、无容器）
                    └─ apisix-etcd Service 无 Endpoints
                          ├─ apisix          initContainer wait-etcd  → Init:0/1
                          ├─ ingress-controller initContainer wait-etcd → Init:0/1
                          └─ apisix-dashboard manager-api 连 etcd 超时 → CrashLoopBackOff
```

**判定**：etcd 镜像 `bitnami/etcd:3.5.7-debian-11-r14` 连容器都没创建（`Container ID:` 为空），根本没进入 etcd 启动流程。所以不可能是 etcd 配置、集群 token、JWT、数据目录损坏之类的问题——**容器压根没跑起来**。

---

## 四、根因定位：为什么 2049 不通

`10.67.35.44` **不在集群所在网段**（vSwitch `172.28.144.0/20`，节点 `172.28.154.37-40`）。

阿里云 NAS 挂载点的 IP 必然取自**该挂载点绑定的 vSwitch 的 CIDR**。`10.67.35.44` 不属于 `172.28.144.0/20`，因此该挂载点绑定的 vSwitch **几乎可以断定不在本集群 VPC 里**（除非本 VPC 额外挂了一个含 `10.67.0.0/16` 的第二 CIDR——极其罕见，也不符合现状）。出现这种情况只有两种可能：

| 可能 | 说明 | 验证方式 |
|---|---|---|
| **A. 挂载点建在了别的 VPC**（最可能） | NAS 创建时 VPC 选了账号默认 VPC（常见 `10.0.0.0/8` 段），而本集群是独立 VPC `vpc-bp15skgfpkgqcq5rhlj7w`，两者无对等连接/CEN → 三层不可达 | NAS 控制台 → 文件系统 `002gorlitl6znqpsxkq` → 挂载点 → 看「VPC ID」 |
| **B. 同一 VPC 但权限组没放行** | 无响应（丢包）而非拒绝，符合权限组 ACL 丢弃特征 | NAS 控制台 → 权限组 → 查看绑定的规则是否包含 `172.28.144.0/20` |

两个可能的表现完全一样（NFS ACL 丢弃 = 超时），必须到控制台看挂载点的 VPC ID 才能二选一。

> 注意：`ping` 不通**不能单独作为判据**——阿里云 NAS 挂载点本身通常不响应 ICMP。真正的判据是 **TCP 2049 超时**，而这一点在节点侧（csi-plugin）和管理机侧都成立。

---

## 五、修复方案

### 方案 A（推荐）：在集群 VPC 下为同一 NAS 新建挂载点

1. NAS 控制台 → 文件系统 `002gorlitl6znqpsxkq` → 挂载使用 → 新建挂载点：
   - VPC：`vpc-bp15skgfpkgqcq5rhlj7w`（与集群一致）
   - vSwitch：`172.28.144.0/20` 网段内任意交换机
   - 权限组：放行 `172.28.144.0/20`（读写）
2. 拿到新挂载点域名后更新默认 SC：

```bash
kubectl patch storageclass alicloud-nas-subpath --type=merge \
  -p '{"parameters":{"server":"<新挂载点域名>:/k8s/"}}'
```

3. 重建 etcd 存储（**当前 etcd 从未启动，无任何数据，可安全删除**）：

```bash
kubectl -n ingress-apisix delete sts apisix-etcd
kubectl -n ingress-apisix delete pvc data-apisix-etcd-0 data-apisix-etcd-1 data-apisix-etcd-2
kubectl delete pv nas-d792ce6e-1d68-4bf1-a805-4d0129d0eae9 \
                nas-be668dd8-4865-4cd5-9583-db3c35237a2a \
                nas-e2447855-bfc5-47d2-87e0-3f9f8db23da7
# 重新 apply/upgrade 该 helm release，StatefulSet 会用新 SC 重新建 PVC
```

### 方案 B：若确认同一 VPC（只是权限组问题）

只需在 NAS 权限组中追加 `172.28.144.0/20` 读写规则，无需改任何 K8s 资源。改完 kubelet 下一轮重试（约 2 分钟一次）自动挂上。

### 方案 C（架构上更合适）：etcd 换成云盘 ESSD

etcd 是强 fsync 的写密集组件，NFSv3 的延迟和语义对它并不理想（即使挂上也容易选主抖动）。当前 4 个节点都在 `cn-hangzhou-b`，直接用块存储更稳：

```yaml
etcd:
  persistence:
    storageClass: alicloud-disk-essd   # 或 alicloud-disk-topology-alltype
```

改完同样需要重建 etcd 的 PVC/PV（当前无数据，零成本）。

---

## 六、修复执行记录（2026-11-06 00:17，已生效）

### 实际动作

| 步骤 | 结果 |
|---|---|
| 确认新挂载点 `002gorlitl6znqpsxkq-ltt47.cn-hangzhou.nas.aliyuncs.com` | 解析到 `172.28.154.34`（集群子网内），TCP 2049 **通** |
| 旧挂载点 `-yfj0` → `10.67.35.44` 对照 | TCP 2049 **不通** |
| 尝试 `patch storageclass alicloud-nas-subpath` 改 server | **失败**：`parameters` 字段不可变 |
| 尝试 patch PV 的 `spec.csi.volumeAttributes.server` | **失败**：`spec.persistentvolumesource is immutable after creation` |
| 新建 StorageClass `alicloud-nas-subpath-vpc`（除 server 外参数完全复制旧 SC） | 创建成功 |
| 旧 SC 摘除 `is-default-class`，新 SC 设为默认 | 成功 |
| `sts/apisix-etcd` 缩容 0 → 删除 3 个旧 PVC/PV → 扩容回 3 | 成功，新 PVC 全部由新 SC 供给 |
| 备份 | 管理机 `/root/apisix-nas-fix-backup-20261106-001701/`（SC/STS/PVC/PV 原始 YAML） |

### 结果验证

```
NAME                                         READY   STATUS    RESTARTS
apisix-5db9fd7c89-2g78s                      1/1     Running   0
apisix-dashboard-cb5865ffd-h2fj6             1/1     Running   0
apisix-etcd-0                                1/1     Running   0
apisix-etcd-1                                1/1     Running   0
apisix-etcd-2                                1/1     Running   0
apisix-ingress-controller-5fb7f4fcbd-77p9b   1/1     Running   0
```

- etcd 三端点 `endpoint health` 全部 healthy，proposal 提交 ~1.9ms
- `member list` 三个成员均 `started`
- 网关 LB `http://47.99.229.241/` 返回 **HTTP 404 / 2ms**（APISIX 正常响应，无路由即 404）
- 新 PV 的 `server` 已全部指向 `-ltt47`

### 遗留风险与建议

1. **旧 SC `alicloud-nas-subpath` 仍在**（指向不可达的 `-yfj0`，已不是默认）。若有人显式指定该 SC 建 PVC，仍会卡住。建议到 ACK 控制台把 `csi-nas` 组件的 NAS 挂载点改成 `-ltt47`，让 addon 自己修正；之后再决定是否把默认标记还给它。
2. **ACK 存储组件可能覆盖 SC**：若后续在控制台升级/重装了 `csi-nas` 组件，需复查 `alicloud-nas-subpath-vpc` 的 server 是否被改回。
3. **etcd 跑在 NFS 上**仍是隐患：NFSv3 的 fsync 延迟高，etcd 写密集时可能选主抖动。当前 4 节点同在 `cn-hangzhou-b`，建议后续把 etcd 换成 `alicloud-disk-essd`（StatefulSet 的 `volumeClaimTemplates` 不可变，需删 STS 重建或经 Helm values 指定）。
4. 旧 NAS 子目录 `/k8s/nas-d792ce6e-*`、`/k8s/nas-be668dd8-*`、`/k8s/nas-e2447855-*`、`/k8s/nas-87b2a87d-*` 等为空的遗留目录，可择机清理。

---

## 七、修复后的验证（原始验收标准）

```bash
kubectl -n ingress-apisix get pods -w
# etcd 3 个 Pod 应依次 Running 1/1

kubectl -n ingress-apisix exec apisix-etcd-0 -- \
  etcdctl --endpoints=http://127.0.0.1:2379 endpoint health

kubectl -n ingress-apisix get endpoints apisix-etcd   # 应有 3 个地址
```

判定标准：`apisix-etcd-{0,1,2}` 全部 `Running 1/1` 且 endpoints 有 3 条，随后 `apisix`（Init→Running）、`ingress-controller`、`dashboard` 会自动恢复，无需手工干预。

---

## 七、附带发现（非本次根因）

1. `cattle-system/helm-operation-f28bb` 处于 `Init:ImagePullBackOff`（22 分钟）——Rancher 拉取镜像失败（docker.io 网络问题），与 APISIX 无关，但会让 Rancher UI 里的应用操作显示异常。
2. `apisix-gateway` Service 已分配公网 LB `47.99.229.241`，但目前无后端 Pod，80/443 不可用。
3. 当前 `kubectl` 为 v1.28.2（`/usr/bin/kubectl`），服务端 v1.37.1，`kubectl version` 提示超出 ±1 版本偏差；日常查询可用，如需对齐可另装 v1.37 到 `/usr/local/bin`。