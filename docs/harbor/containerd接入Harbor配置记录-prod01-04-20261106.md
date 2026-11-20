# prod01-04 containerd 接入私有 Harbor 拉取镜像 — 配置记录

> 日期：2026-11-06
> 范围：prod01 / prod02 / prod03 / prod04（K8s worker，阿里云 VPC `172.28.154.0/20`）
> 跳板：服务器 A（公网 121.41.221.253 = 私网 172.28.154.33，Harbor 2.4.1 所在机）
> 结果：**4 台全部拉通，全程零重启、零容器中断**

---

## 1. 目标与方式选择

目标：各节点 containerd 能从 `http://172.28.154.33:8088`（Harbor，HTTP 模式）拉取镜像。

参考文档 `D:\mydoc\Obsidian\3-架构部署与安装\容器\containerd.md` 给出两种方式：

| 文档方式 | 适用 | 本次是否采用 |
|---|---|---|
| 方式一：config.toml 内联 `registry.mirrors` | 老版本（<1.5） | 否 |
| 方式二：`config_path` + `certs.d/<host>/hosts.toml` | 新版本（≥1.5） | **是（变体，见下）** |

实测节点环境（4 台一致，探测确认）：
- containerd **v2.3.4**（独立 systemd unit，`version = 3` 配置格式，非 k3s/rke2 内嵌）
- **`config_path = "/etc/containerd/cert.d:/etc/containerd/certs.d"` 已存在且生效**（ACK 模板默认值，位于 `[plugins."io.containerd.cri.v1.images".registry]`，v2 支持冒号分隔多路径）
- 无内联 mirrors 遗留、无代理环境变量、SELinux Disabled、`KillMode=process`

**因此实际改动 = 仅写 hosts.toml 文件，config.toml 一字未动、containerd 一次未重启**
（containerd 官方 hosts.md：config_path 目录下文件变更免重启生效，实测 v2.3.4 热加载生效）。

## 2. 执行过程中发现并解决的问题

### 2.1 阻塞：云安全组拦 8088（已由用户解决）
首测 4 台 → Harbor 全部超时。对比诊断：ICMP 通、A 本机 curl 401 正常、A 防火墙全开、
**prod → A 的 22/80/443 全通、唯独 8088 不通** → 判定云安全组端口级拦截。
用户在 A 的 ECS 安全组加入方向规则：TCP 8088，源 `172.28.144.0/20`（未放公网 0.0.0.0/0）。
放行后 4 台复测：匿名 `/v2/` 401（正常要求认证）、admin 凭据 200 ✅。

### 2.2 测试镜像准备
Harbor library 项目原冒烟镜像已被清理。从 A 上现成小镜像
`registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker:rancher-mirrored-library-nginx-1.21.1-alpine`（22.8MB）
tag 后推入 Harbor：**`172.28.154.33:8088/library/pulltest:20261106`**（保留作复测靶子）。
**library 项目为 public**——匿名即可拉取，K8s 侧无需 imagePullSecret 即可拉该项目。

### 2.3 副作用：crictl rmi 连带删除同 ID tag（已修复）
清理测试镜像时，`crictl rmi` 按 image ID 删除，连带删掉了节点上原本就有的
同内容 tag：`docker.io/rancher/mirrored-library-nginx:1.21.1-alpine` 与
`registry.cn-beijing.aliyuncs.com/.../rancher-mirrored-library-nginx-1.21.1-alpine`（三者同 image ID `1318bf5f63b46`）。
已从 Harbor 重新 pull 并用 `ctr -n k8s.io images tag` 恢复两个原 tag，4 台确认 image ID 一致。
**教训：节点上 rmi 之前先 `crictl images` 查同 ID 引用；测试镜像不要用集群在用镜像的相同内容。**

## 3. 最终落地的配置（4 台一致）

文件 `/etc/containerd/certs.d/172.28.154.33:8088/hosts.toml`：

```toml
server = "http://172.28.154.33:8088"

[host."http://172.28.154.33:8088"]
  capabilities = ["pull", "resolve"]
```

- 不放凭据：凭据走 CRI 请求（imagePullSecret），与 hosts.toml 无冲突；library 目前 public 匿名可拉
- 不给 push 能力：节点只拉不推，最小权限
- `config.toml` 未改动 → **回滚 = 直接删除 hosts.toml（或删 `172.28.154.33:8088` 目录），无需重启任何服务**

## 4. 验证结果

| 节点 | crictl pull（匿名） | 运行容器数（操作前→后） | containerd/kubelet |
|---|---|---|---|
| prod01 | ✅ PULL_OK_ANON | 14 → 16 | active / active |
| prod02 | ✅ PULL_OK_ANON | 15 → 19 | active / active |
| prod03 | ✅ PULL_OK_ANON | 12 → 15 | active / active |
| prod04 | ✅ PULL_OK_ANON | 11 → 15 | active / active |

镜像 ID 4 台一致（`1318bf5f63b46`，9.93MB 解压后）。容器数不减反增 = 零中断。
审查子 agent 的三大条件级致命风险（k3s/rke2 内嵌、KillMode、mirrors 静默失效）均实测排除。

## 5. K8s 侧使用说明（集群自行配置时参考）

- 镜像引用前缀：`172.28.154.33:8088/<项目>/<仓库>:<tag>`
- library 项目：匿名可拉，Pod 无需 imagePullSecret
- 私有项目：需 imagePullSecret（dockerconfigjson，server 填 `172.28.154.33:8088`）；
  凭据由 kubelet 经 CRI `PullImageRequest.Auth` 传入，containerd hosts.toml 无需改动
- 复测靶子：`172.28.154.33:8088/library/pulltest:20261106`（已留在 Harbor，可随时在节点 `crictl pull` 验证）

## 6. 执行脚本存档

`D:\mydoc\workskill\code\containerd-harbor\`（全部 paramiko + 脚本文件经 ssh stdin 传递，无引号嵌套）：
`probe_nodes.py` 探测 / `diagnose_network.py` 网络根因 / `port_compare_test.py` 端口对比 /
`verify_connectivity.py` 放行复测 / `prep_test_image.py` 测试镜像 / `configure_pull.py` 配置+拉通 /
`final_check_cleanup.py` 稳定性+清理 / `restore_tags.py` tag 修复
