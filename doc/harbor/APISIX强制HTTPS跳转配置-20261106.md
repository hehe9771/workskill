# APISIX 强制 HTTPS 跳转配置与排查手册

> 日期：2026-11-06
> 范围：`qladminsuper` / `supplier` / `wx.juqinglan.com`（snowy-cloud 三个应用入口）
> 结果：**强制 HTTPS 已生效**（http 301/308 → https，https 业务零影响），Location 干净无端口
> 配套文档：`私有镜像库处理手册-20261106.md`、`containerd接入Harbor配置记录-prod01-04-20261106.md`

---

## 1. 最终架构（生效状态）

```
公网用户（DNS 切流后）
  ↓ DNS: *.juqinglan.com → 47.99.229.241
SLB lb-bp1mjx0teu5yhqppfc7a3（CCM 自动管理，force-override=true）
  80  TCP → nodeport 30444 → APISIX 9080（HTTP）
  443 TCP → nodeport 32484 → APISIX 9443（TLS 由 APISIX 终结，证书在 APISIX）
APISIX 3.3.0（ingress-apisix ns，1 副本，etcd 3 节点）
  4 条业务路由（apisix-ingress-controller 1.6.0 管理，源头 = snowy-cloud 的 3 个 Ingress）
+ 2 条跳转路由（本方案手工建，无 controller 标签）← 强制 HTTPS 的落点
```

**关键事实**：SLB 是 TCP 直通，TLS 由 APISIX 终结 → APISIX 内 `scheme` 可区分 http/https →
跳转路由用 `vars: [["scheme","==","http"]]` 精准只拦 http，**无死循环**。

## 2. 生效的最终配置（两条路由完整 JSON）

### R1：页面域名（301）
```json
{
  "name": "force-https-page-domains",
  "hosts": ["qladminsuper.juqinglan.com", "supplier.juqinglan.com"],
  "uris": ["/", "/*"],
  "vars": [["scheme", "==", "http"]],
  "priority": 1000,
  "plugins": {
    "redirect": {"http_to_https": true, "ret_code": 301},
    "response-rewrite": {"headers": {"set": {"Location": "https://$host$request_uri"}}}
  }
}
```

### R2：wx（308 保 POST 方法）
```json
{
  "name": "force-https-wx",
  "host": "wx.juqinglan.com",
  "uris": ["/", "/*", "/api"],
  "vars": [["scheme", "==", "http"]],
  "priority": 1000,
  "plugins": {
    "redirect": {"http_to_https": true, "ret_code": 308},
    "response-rewrite": {"headers": {"set": {"Location": "https://$host$request_uri"}}}
  }
}
```

**配置要点（每个字段都有血泪原因）**：
- `uris: ["/", "/*"]` **必须双写**——APISIX radixtree 下 `/*` **不匹配根路径 `/`**（实测：只写 /* 时根路径 200 不跳、子路径正常 301）；controller 生成的业务路由也是这个双写格式，同因
- R2 的 uris 额外含 **`"/api"`**——radixtree **更长 URI 节点优先于 priority**（实测：业务路由的精确 `/api` 节点（p=0）抢先于跳转路由的 `/*`（p=1000），POST /api 直达网关不跳转；把 `/api` 显式加入 uris 与业务路由同节点竞争，priority 1000 > 0 才赢回）
- `response-rewrite` 重写 Location——**redirect 插件的 `http_to_https` 用 APISIX 自己的监听端口拼 URL**（Location 会带 `:9443`，SLB 对外是 443，浏览器跳到打不开的端口）；response-rewrite 的 header 值支持 nginx 变量，覆盖为 `https://$host$request_uri`
- `regex_uri` 替代方案**不可用**：其 replacement 只支持捕获组引用（$1），不支持 $host 等 nginx 变量（schema 校验直接拒绝无捕获组的 pattern）
- `ret_code: 308`（wx）——301 会让客户端把 POST 降级成 GET 丢 body；308（RFC 7538）保留方法
- `priority: 1000`——高于业务路由的 0；不带 `labels.managed-by` → **controller 不会覆盖/删除它**
- admin API 路径：**`/apisix/admin/routes`，证书是 `/apisix/admin/ssls`（复数！）**——写单数 `/ssl` 返回 `not found`（曾因此误判"APISIX 无证书"）

## 3. 验证矩阵（SLB 直连 = 公网用户视角，2026-11-06 实测）

```bash
SLB=47.99.229.241
curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' --resolve "qladminsuper.juqinglan.com:80:$SLB"  http://qladminsuper.juqinglan.com/
# => 301 loc=https://qladminsuper.juqinglan.com/
curl ... --resolve "qladminsuper.juqinglan.com:443:$SLB" https://qladminsuper.juqinglan.com/   # => 200
curl ... --resolve "supplier.juqinglan.com:80:$SLB"  http://supplier.juqinglan.com/            # => 301
curl ... --resolve "supplier.juqinglan.com:443:$SLB" https://supplier.juqinglan.com/           # => 200
curl ... --resolve "wx.juqinglan.com:80:$SLB"  http://wx.juqinglan.com/                        # => 301
curl -X POST ... --resolve "wx.juqinglan.com:80:$SLB"  http://wx.juqinglan.com/api             # => 308 loc=https://wx.juqinglan.com/api
curl -X POST ... --resolve "wx.juqinglan.com:443:$SLB" https://wx.juqinglan.com/api            # => 200（业务正常）
```

集群内等价验证（不经 SLB）：`curl -H 'Host: <域名>' http://<任一节点IP>:30444/` 与
`curl --resolve '<域名>:32484:<节点IP>' https://<域名>:32484/`。

## 4. 排查手册（出问题按此顺序定位）

**通用入口**（任一 prod 节点执行；kubeconfig 获取见 §7）：
```bash
K="kubectl --kubeconfig /tmp/rancher-kc.yaml"
APISIX_POD=$($K get pods -n ingress-apisix -o name | grep -E 'apisix-[0-9a-z]{5,}' | grep -vE 'etcd|dashboard|controller' | head -1)
KEY='edd1c9f034335f136f87ad84b625c8fa'
# 数据面视角看路由（复数！）
$K exec $APISIX_POD -n ingress-apisix -- curl -s http://127.0.0.1:9180/apisix/admin/routes -H "X-API-KEY: $KEY"
# pod 内直测数据面（绕过 SLB/nodeport/DNS 全部环节）
$K exec $APISIX_POD -n ingress-apisix -- curl -s -o /dev/null -w '%{http_code} loc=%{redirect_url}\n' -H 'Host: <域名>' http://127.0.0.1:9080/
```

| 症状 | 定位顺序 |
|---|---|
| http 不跳转 | ① pod 内 9080 直测：仍 200 → 路由丢失，看 §2 JSON 重建；② pod 内 301 但公网不跳 → DNS 未指向 SLB（`nslookup <域名>`，见 §6）；③ loc 带 :9443 → response-rewrite 插件配置丢失 |
| POST /api 不跳 | R2 的 uris 是否含 `/api`（radixtree 长节点优先于 priority） |
| https 打不开(000) | 先 `curl -v` 细分：`self-signed certificate` = DNS 命中 A 机 443（Rancher 自签），`Trying 47.110.x` = 旧机器 → DNS 问题，不是 APISIX |
| 404 on https | DNS 命中旧机器（如 47.110.250.242 挂着 wx 证书但服务已迁走）→ DNS 问题 |
| https 握手证书错 | 证书在 etcd 是否在：`etcdctl get /apisix/ssls --prefix --keys-only`（3 个对象）；APISIX 9443 直连：`curl -v --resolve '<域名>:9443:<apisix pod IP>' https://<域名>:9443/` |
| 全部路由消失 | controller 是否重建（业务路由会自动恢复）；手工跳转路由需按 §2 重建（1 分钟） |

## 5. 过程记录与教训（2026-11-06 当天实证）

1. **误判"APISIX 无证书"**：admin API 用了 `/apisix/admin/ssl`（单数）返回 not found → 由此推断出"SLB 手动 HTTPS 监听"的错误架构。**正确路径 `/ssls` 复数**。教训：下结论前用 etcd 直读 + 9443 直连握手交叉验证。
2. **plugins 注解炸 https**：给 Ingress 加 `k8s.apisix.apache.org/plugins` 注解后 https 全 000（1.6.0 注解实现 bug），已回滚。**结论：controller 1.6.0 下不要用 plugins 注解**。
3. **`/*` 不匹配根路径**：跳转路由只写 `/*` 时，http 根路径 200 不跳、子路径 301——用临时 debug 路由（`/debug-t1` → 301、`/` → 200）对照定位。
4. **radixtree 长节点优先于 priority**：`/api`（业务路由精确节点）抢先 `/*`（跳转路由通配节点）——priority 只在同节点内决胜。
5. **redirect 插件 Location 带自身端口**：`https://域名:9443/`——用 response-rewrite set Location 修正。
6. **mock 插件不存在**：APISIX 3.3.0 未启用 mock 插件（`unknown plugin [mock]`），调试用临时路由时注意。
7. **ipvs 模式 nodeport 不监听 127.0.0.1**：nodeport 验证要用节点物理 IP。
8. **DNS 多值轮询的历史坑**：三个域名都解析到"旧机器 + A 机"，https 时好时坏（旧机器=旧服务/404，A 机=Rancher 自签证书错误）。**切流前公网用户走的是旧链路**，本次跳转在切流后对公网生效。

## 6. 遗留事项

1. **DNS 切流（用户操作，阿里云解析控制台）**：qladminsuper/supplier/wx 三个 A 记录只保留 `47.99.229.241`（TTL 先调 600 秒）。切完公网用户的 http 自动 301/308 到 https。
2. **证书无 K8s 源**：3 张证书手工建在 etcd（dashboard 建的），APISIX/etcd 重装会丢。长期建议导出到 Secret + Ingress tls 段（注意当时会与手工 ssl 对象同 SNI，需先删手工对象）。
3. **controller 1.6.0 升级**：plugins 注解 bug 在新版本已修，升级后可考虑把跳转迁移到 Ingress 注解/CRD 声明式管理（当前版本不要动）。

## 7. kubeconfig 获取（控制面入口）

集群为 ACK 托管版（节点无 admin.conf）。控制面入口 = A 机(121.41.221.253) 上的 Rancher（容器 `inspiring_sammet`，rancher/rancher:2.12，443）：

```bash
# A 上：登录拿 token → 生成 prod 集群(c-cldj6) kubeconfig → 用完删除
TOKEN=$(curl -sk -X POST 'https://127.0.0.1:443/v3-public/localProviders/local?action=login' \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"<rancher密码>","description":"tmp"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
curl -sk -X POST 'https://127.0.0.1:443/v3/clusters/c-cldj6?action=generateKubeconfig' \
  -H "Authorization: Bearer $TOKEN"   # 提取 .config 字段写文件，scp 到任意 prod 节点用自带 kubectl
# kubeconfig 是 admin 级凭证，用完必须删除
```

## 8. 回滚（30 秒）

```bash
$K exec $APISIX_POD -n ingress-apisix -- curl -s -X DELETE \
  http://127.0.0.1:9180/apisix/admin/routes/force-https-page-domains -H "X-API-KEY: $KEY"
$K exec $APISIX_POD -n ingress-apisix -- curl -s -X DELETE \
  http://127.0.0.1:9180/apisix/admin/routes/force-https-wx -H "X-API-KEY: $KEY"
```

执行脚本存档：`D:\mydoc\workskill\code\containerd-harbor\`（apply_https_redirect.py → final_fix2_verify.py 为本次完整过程链）
