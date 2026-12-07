# 环境与安装清单（换一台电脑照着做即可）

> 这份清单只描述「让 attack/ 在新机器上跑起来」需要什么。改代码前先过第 6 节的三步验证。

## 1. 支持平台

| 平台 | 角色 | 说明 |
|---|---|---|
| Linux x86_64 | controller + agent（推荐） | 有 `/proc`，FD/内存看护完整；`syn` 模式需要 root |
| Windows 10/11 | controller + agent | 无 `/proc`，资源看护降级为「只报不动」；`syn` 不可用 |
| macOS | controller + agent | 同 Linux 大部分能力，`sysctl` 项跳过 |

controller 与 agent 可以是同一台机器（`kind: local`），也可以分在多台（`kind: ssh`）。

## 2. Python

- **最低 3.7**（代码用了 `subprocess.run(capture_output=)`、`asyncio.StreamWriter.wait_closed()`）
- 推荐 **3.8 – 3.12**
- 验证：`python3 -V`

Windows 上如果 `python` 指向应用商店占位符，用完整路径或 conda 环境里的解释器。

## 3. Python 依赖

单一来源：[`requirements.txt`](requirements.txt)。`bootstrap.py --install` 会读它，缺什么装什么。

| 包 | 版本 | 用途 | 不装会怎样 |
|---|---|---|---|
| `paramiko` | >=2.7,<5 | 多机：controller 通过 SSH 拉起远端 agent | 只能单机跑（`kind: local`），多机报缺包 |
| `h2` | >=4,<5 | `mode=http2`（含 HPACK） | 该模式启动即报错；其它模式不受影响 |
| `psutil` | >=5.6 | bootstrap 读内存 | 内存检查显示「无法读取」，不影响运行 |

手动安装（国内源）：

```bash
python3 -m pip install -r requirements.txt \
  -i https://mirrors.aliyun.com/pypi/simple --trusted-host mirrors.aliyun.com
```

## 4. 系统权限与内核参数（仅 Linux 执行机）

| 项 | 建议值 | 不调会怎样 |
|---|---|---|
| `ulimit -n` | ≥ 65535 | 几千连接就 `Too many open files` |
| `net.core.somaxconn` | 32768 | 高并发下 accept 队列溢出 |
| `net.ipv4.tcp_max_syn_backlog` | 32768 | SYN 堆积 |
| `net.ipv4.ip_local_port_range` | 10240 65535 | 端口耗尽更快 |
| `fs.file-max` | 2097152 | 同上 |
| root | 只有 `syn` 模式需要 | 其它模式普通用户即可 |

一条命令搞定（会先备份再改）：

```bash
sudo python3 bootstrap.py --apply-sysctl --set-ulimit
```

## 5. 网络要求

- **多机**：controller 到各执行机的 SSH 可达（22 端口），凭据走 `REMOTE_PASS` 或 `SSH_KEY` 环境变量，**不写进配置文件**。
- **目标**：TCP 可达；`http2` 模式要求目标是 HTTPS 且 ALPN 协商出 `h2`。
- **装包**：能到国内镜像（aliyun/tsinghua/ustc/腾讯云），bootstrap 会依次回退。
- 出向端口：默认走系统临时端口区间，Linux 上建议按第 4 节调大。

## 6. 三步验证（新机器必做）

```bash
cd attack

# 1) 环境自检（只读，不发包）
python3 bootstrap.py --init conf/init.json
#   期望：== 汇总 == 阻塞项=0 需要root=False 缺包=无

# 2) 缺什么装什么（国内源，自动回退）
python3 bootstrap.py --install

# 3) 端到端冒烟：全程 mock，不碰任何真实 IP/域名
python3 bootstrap.py --verify
#   期望：[PASS] verify-smoke  N 请求通过 mock 栈

# 4) 计划自检（不发包）
python3 runner.py --init conf/init.json --profile smoke --i-own-target --dry-run
```

## 7. 必须存在的文件

`bootstrap.py` 会检查这些文件是否齐全（缺了直接报出来）：

```
agent.py  controller.py  runner.py  bootstrap.py  analyze.py  start.py
conf/init.json
lib/engine.py  lib/plan.py  lib/safety.py  lib/transport.py
scenarios/  plugins/modes/  plugins/judges/  plugins/reports/
tests/run_all.py
```

## 8. 常见问题

| 现象 | 原因 / 处理 |
|---|---|
| `python: can't open file` | 当前目录不对，先 `cd attack` |
| `REFUSE: 缺少确认参数 --i-own-target` | 这是设计：必须显式声明目标是自己资产 |
| `REFUSE: 目标不在白名单` | 把 host 写进 `conf/init.json` 的 `allow_targets` |
| `http2 模式需要 h2 库` | `python3 -m pip install -i <国内源> h2` |
| 资源看护显示 `has_proc=False` | Windows/受限环境正常现象，只是不采集 FD/RSS |
| `pip` 超时 | 换镜像：`-i https://pypi.tuna.tsinghua.edu.cn/simple` |

## 8.1 代码里不留机器特征

- agent 的 `hello` 只发 `agent_id`（默认 `local-agent`）、`cpu`、`has_proc`，**不发主机名/PID/平台**。
- 审计操作者默认 `anonymous`；要追溯就设 `ATTACK_AUDIT_OPERATOR=<工号>`。
- `conf/init.json` 默认目标是 `mock-target.invalid:8443`（永不解析），白名单也只有它。
  打自己的目标时手动改，别把真实地址留在仓库。
- 攻击流量走原始 socket，**不读 `HTTP(S)_PROXY`**：本机代理不会被带进链路。
- `py.cmd` 不再硬编码解释器路径：自动找 `python`/`py`，或 `set PY_EXE=<path>`。
- 守门测试：`python3 tests/mock/test_no_fingerprint.py`

## 9. 另一台机器上的最小闭环

```bash
# 只跑单机 HTTP/1.1（零第三方依赖）
python3 bootstrap.py                       # 自检
python3 runner.py --init conf/init.json --profile smoke --i-own-target --dry-run
python3 tests/run_all.py --only-unit       # 见 tests/run_all.py --help

# 要多机
python3 -m pip install -i https://mirrors.aliyun.com/pypi/simple paramiko
export REMOTE_HOSTS=h1,h2,h3 REMOTE_USER=root REMOTE_PASS=***
# conf/init.json 的 agents 里写同样的主机，kind=ssh
./run-attack.sh start --profile smoke

# 要 http2
python3 -m pip install -i https://mirrors.aliyun.com/pypi/simple h2
python3 runner.py --init conf/init.json --profile h2 --i-own-target --dry-run
```