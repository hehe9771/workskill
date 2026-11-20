# 镜像迁移：Harbor → 阿里云 ACR 个人版（hubdocker）

- 日期：2026-11-05
- 性质：命令交付物，**全程由用户在前置机上手动执行**，Claude 零执行
- 源：Harbor `192.168.100.209:8001/hubdocker/`（20 个镜像，19 个仓库）
- 目标：阿里云个人版 ACR `registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker`（私有，已存在）
- 仓库信息来源：`D:\mydoc\qianzhiji\docs\集群信息\个人镜像仓库信息.md`

## 1. 关键事实

1. 前置机到 Harbor 连通性已验证：2026-11-03 磁盘诊断输出（`docs/disk_diag_data_output2.txt:57`）显示前置机 docker 已有 `192.168.100.209:8001/hubdocker/fluent/fluentd-kubernetes-daemonset:v1.14.6-debian-elasticsearch7-1.1` 等镜像，insecure-registries 已就绪。
2. 阿里云个人版 ACR 硬约束：仓库地址只有 `域名/命名空间/仓库` 两级，仓库路径和 tag 不允许 `/`，tag 不允许 `:` → 必须**扁平化**命名：`rancher/fleet-agent:v0.4.1` → `hubdocker:rancher-fleet-agent-v0.4.1`。
3. ACR 登录：用户名 `hnfhzb`，固定密码见《个人镜像仓库信息.md》（含 `@`，命令必须单引号 + `--password-stdin`）。
4. Harbor 凭证未记录在 docs；若拉取报 401 需先 `docker login 192.168.100.209:8001`（第 2 步，默认跳过）。

## 2. 命令（在前置机执行）

```bash
# ===== 第 1 步：登录阿里云 ACR（密码含 @，必须单引号 + stdin）=====
echo '10246211@Abc' | docker login --username=hnfhzb --password-stdin registry.cn-beijing.aliyuncs.com

# ===== 第 2 步：仅当拉取报 401 时才需要登录 Harbor =====
# docker login 192.168.100.209:8001

# ===== 第 3 步：拉取 → 打标 → 推送（20 个，幂等可重跑）=====
SRC=192.168.100.209:8001/hubdocker
DST=registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker

IMAGES=(
"rancher/fleet-agent:v0.4.1|rancher-fleet-agent-v0.4.1"
"rancher/mirrored-prometheus-alertmanager:v0.22.2|rancher-mirrored-prometheus-alertmanager-v0.22.2"
"rancher/mirrored-prometheus-prometheus:v2.28.1|rancher-mirrored-prometheus-prometheus-v2.28.1"
"rancher/mirrored-kiwigrid-k8s-sidecar:1.12.3|rancher-mirrored-kiwigrid-k8s-sidecar-1.12.3"
"rancher/mirrored-kube-state-metrics-kube-state-metrics:v2.2.0|rancher-mirrored-kube-state-metrics-kube-state-metrics-v2.2.0"
"rancher/mirrored-prometheus-operator-prometheus-operator:v0.50.0|rancher-mirrored-prometheus-operator-prometheus-operator-v0.50.0"
"rancher/mirrored-prometheus-adapter-prometheus-adapter:v0.9.0|rancher-mirrored-prometheus-adapter-prometheus-adapter-v0.9.0"
"rancher/mirrored-prometheus-node-exporter:v1.2.2|rancher-mirrored-prometheus-node-exporter-v1.2.2"
"rancher/rancher-agent:v2.6.3|rancher-rancher-agent-v2.6.3"
"apache/apisix:3.3.0-debian|apache-apisix-3.3.0-debian"
"apache/apisix-dashboard:3.0.0-alpine|apache-apisix-dashboard-3.0.0-alpine"
"bitnami/etcd:3.5.7-debian-11-r14|bitnami-etcd-3.5.7-debian-11-r14"
"apache/apisix-ingress-controller:1.6.0|apache-apisix-ingress-controller-1.6.0"
"fluent/fluentd-kubernetes-daemonset:v1.14.6-debian-elasticsearch7-1.1|fluent-fluentd-kubernetes-daemonset-v1.14.6-debian-elasticsearch7-1.1"
"gooccoo/oo-ce-docker:6.3.1.32|gooccoo-oo-ce-docker-6.3.1.32"
"rancher/shell:v0.1.18|rancher-shell-v0.1.18"
"rancher/shell:v0.1.14|rancher-shell-v0.1.14"
"rancher/mirrored-ingress-nginx-kube-webhook-certgen:v1.0|rancher-mirrored-ingress-nginx-kube-webhook-certgen-v1.0"
"rancher/kubectl:v1.20.2|rancher-kubectl-v1.20.2"
"rancher/mirrored-grafana-grafana:7.5.11|rancher-mirrored-grafana-grafana-7.5.11"
)

for e in "${IMAGES[@]}"; do
  name="${e%%|*}"; tag="${e##*|}"
  echo "==== $name -> $DST:$tag ===="
  docker pull "$SRC/$name" && docker tag "$SRC/$name" "$DST:$tag" && docker push "$DST:$tag" \
    || echo "FAILED: $name"
done
```

单镜像补跑示例（个别 FAILED 时单独重跑）：

```bash
docker pull 192.168.100.209:8001/hubdocker/rancher/kubectl:v1.20.2
docker tag  192.168.100.209:8001/hubdocker/rancher/kubectl:v1.20.2 registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker:rancher-kubectl-v1.20.2
docker push registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker:rancher-kubectl-v1.20.2
```

## 3. 映射表（20 条）

| # | Harbor 源 | ACR 目标 tag |
|---|---|---|
| 1 | hubdocker/rancher/fleet-agent:v0.4.1 | rancher-fleet-agent-v0.4.1 |
| 2 | hubdocker/rancher/mirrored-prometheus-alertmanager:v0.22.2 | rancher-mirrored-prometheus-alertmanager-v0.22.2 |
| 3 | hubdocker/rancher/mirrored-prometheus-prometheus:v2.28.1 | rancher-mirrored-prometheus-prometheus-v2.28.1 |
| 4 | hubdocker/rancher/mirrored-kiwigrid-k8s-sidecar:1.12.3 | rancher-mirrored-kiwigrid-k8s-sidecar-1.12.3 |
| 5 | hubdocker/rancher/mirrored-kube-state-metrics-kube-state-metrics:v2.2.0 | rancher-mirrored-kube-state-metrics-kube-state-metrics-v2.2.0 |
| 6 | hubdocker/rancher/mirrored-prometheus-operator-prometheus-operator:v0.50.0 | rancher-mirrored-prometheus-operator-prometheus-operator-v0.50.0 |
| 7 | hubdocker/rancher/mirrored-prometheus-adapter-prometheus-adapter:v0.9.0 | rancher-mirrored-prometheus-adapter-prometheus-adapter-v0.9.0 |
| 8 | hubdocker/rancher/mirrored-prometheus-node-exporter:v1.2.2 | rancher-mirrored-prometheus-node-exporter-v1.2.2 |
| 9 | hubdocker/rancher/rancher-agent:v2.6.3 | rancher-rancher-agent-v2.6.3 |
| 10 | hubdocker/apache/apisix:3.3.0-debian | apache-apisix-3.3.0-debian |
| 11 | hubdocker/apache/apisix-dashboard:3.0.0-alpine | apache-apisix-dashboard-3.0.0-alpine |
| 12 | hubdocker/bitnami/etcd:3.5.7-debian-11-r14 | bitnami-etcd-3.5.7-debian-11-r14 |
| 13 | hubdocker/apache/apisix-ingress-controller:1.6.0 | apache-apisix-ingress-controller-1.6.0 |
| 14 | hubdocker/fluent/fluentd-kubernetes-daemonset:v1.14.6-debian-elasticsearch7-1.1 | fluent-fluentd-kubernetes-daemonset-v1.14.6-debian-elasticsearch7-1.1 |
| 15 | hubdocker/gooccoo/oo-ce-docker:6.3.1.32 | gooccoo-oo-ce-docker-6.3.1.32 |
| 16 | hubdocker/rancher/shell:v0.1.18 | rancher-shell-v0.1.18 |
| 17 | hubdocker/rancher/shell:v0.1.14 | rancher-shell-v0.1.14 |
| 18 | hubdocker/rancher/mirrored-ingress-nginx-kube-webhook-certgen:v1.0 | rancher-mirrored-ingress-nginx-kube-webhook-certgen-v1.0 |
| 19 | hubdocker/rancher/kubectl:v1.20.2 | rancher-kubectl-v1.20.2 |
| 20 | hubdocker/rancher/mirrored-grafana-grafana:7.5.11 | rancher-mirrored-grafana-grafana-7.5.11 |

> 目标完整地址均为 `registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker:<目标 tag>`。

## 4. 推送后验证

1. ACR 控制台 → 仓库 `fhzb-hubdocker/hubdocker` → 镜像版本 tab：核对 tag 总数 **20 个**，与上表逐一对得上。
2. 回拉抽查（任选 1 个，在任意机器）：
   ```bash
   docker pull registry.cn-beijing.aliyuncs.com/fhzb-hubdocker/hubdocker:rancher-kubectl-v1.20.2
   ```
3. 脚本输出里 grep `FAILED:` 应为空。

## 5. 风险与注意事项

| 风险 | 等级 | 缓解 |
|---|---|---|
| 个人版 ACR 不允许 `/` 进仓库路径/tag，无法保留原始多级路径 | 中 | 已按扁平化设计；如需保留原 tag 见 §6 方案 B |
| Harbor hubdocker 项目若为私有，拉取报 401 | 低 | 启用第 2 步登录 |
| 拉取在前置机写入约 3~6GB 镜像层（/data 余 688G，无压力） | 低 | 脚本幂等可重跑 |
| 公网域名推送耗流量耗时 | 低 | 同账号北京 VPC ECS 可整体替换为 `registry-vpc.cn-beijing.aliyuncs.com` 提速免流量 |
| `rancher/shell` 两个版本易漏 | 低 | 已含在清单（#16、#17） |

## 6. 备选方案 B（保留原始 tag，未采用）

利用命名空间"自动创建仓库=开启"，每个镜像推成独立仓库：`fhzb-hubdocker/rancher-fleet-agent:v0.4.1`（tag 与原版一致，后续只替换前缀）。

**启用前提**：先到 ACR 控制台确认命名空间 `fhzb-hubdocker` 自动创建仓库的默认可见性为**私有**，否则 20 个新仓库可能意外公开。

改法：脚本中 `DST:$tag` 改为 `fhzb-hubdocker/${name//\//-}`（并把 `DST` 去掉 `/hubdocker` 后缀）。

## 7. 执行记录（2026-11-05，已完结）

- **第一批 20 个**：15 个直接成功；5 个 Harbor 缺失（`rancher-agent:v2.6.3`、`bitnami/etcd:3.5.7-debian-11-r14`、`fluentd:v1.14.6…`、`rancher/shell` 两版本）。其中 4 个经本地缓存/DockerHub 补拉成功；etcd 于 10:28 经独立来源补入。
- **第二批 16 个**（节点离线导入清单扩展，源为 Harbor）：13 个成功；3 个 Harbor 缺失——`chengshiwen/influxdb:1.8.11-c1.2.0-meta`、`nginx:1.24.0`、`openclaw-sandbox:bookworm-slim`，**经确认放弃，不再补**。
- **最终 ACR 仓库 `fhzb-hubdocker/hubdocker` = 44 个 tag**（基础 33 + 前置机运行中镜像补充 11：nexus3、Rancher 服务端 2.12、Harbor 自身 9 组件）。注意：ACR 控制台镜像版本列表每页 30 条，核对总数时须翻页。
- 节点侧 ctr 导入命令（含校验脚本）见《[节点镜像导入ctr命令-ACR-20261105.md](节点镜像导入ctr命令-ACR-20261105.md)》。
