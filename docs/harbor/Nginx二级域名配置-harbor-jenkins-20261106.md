# Nginx 二级域名配置：harbor / jenkins 与 rancher 同主域

> 主机：`121.41.221.253`（内网 `172.28.154.33`）
> 主域名：`juqinglan.com`
> 日期：2026-11-06

---

## 一、域名与流量路径

| 域名 | 公网 DNS | 入口 | 后端 |
|---|---|---|---|
| `rancher.juqinglan.com` | 121.41.221.253 | 80 → 301 → 443（Rancher 直接监听） | Rancher 容器 `inspiring_sammet` |
| `harbor.juqinglan.com` | 121.41.221.253 | 80 → nginx-web | `172.28.154.33:8088`（Harbor 2.4.1） |
| `jenkins.juqinglan.com` | 121.41.221.253 | 80 → nginx-web | `172.28.154.33:8000`（jenkins.war） |

> 注：`nbmarket.cn` 系列子域名解析到 `123.56.230.69`，属于另一套环境，与本机无关。

**端口占用**：80 = nginx-web；443 = Rancher（容器直接发布）；8088 = Harbor；8000 = Jenkins。

---

## 二、配置位置

宿主机目录 `/opt/nginx-proxy/conf.d` 挂载到容器 `nginx-web` 的 `/etc/nginx/conf.d`，改完 `nginx -s reload` 即生效。

### `/opt/nginx-proxy/conf.d/harbor.conf`

```nginx
server {
    listen 80;
    server_name harbor.juqinglan.com;

    client_max_body_size 0;          # 镜像层可能很大
    chunked_transfer_encoding on;

    location / {
        proxy_pass http://172.28.154.33:8088;
        proxy_set_header Host $http_host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_buffering off;
        proxy_request_buffering off;   # 流式上传，避免大层缓冲到磁盘
        proxy_read_timeout 900;
    }
}
```

### `/opt/nginx-proxy/conf.d/jenkins.conf`

```nginx
server {
    listen 80;
    server_name jenkins.juqinglan.com;

    client_max_body_size 0;

    location / {
        proxy_pass http://172.28.154.33:8000;
        proxy_set_header Host $http_host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;      # Jenkins Agent / websocket
        proxy_set_header Connection "upgrade";
        proxy_read_timeout 300;
    }
}
```

备份：`/root/nginx-proxy-backup-20261106-014054/`

---

## 三、验证结果

### 服务器本地（Host 头）

| 检查 | 结果 |
|---|---|
| `harbor.juqinglan.com/` | HTTP 200，`<title>Harbor</title>` |
| `harbor.../api/v2.0/systeminfo` | HTTP 200 |
| `harbor.../main.8b949aee...js` | HTTP 200，923KB |
| `jenkins.juqinglan.com/login` | HTTP 200，`<title>Sign in [Jenkins]</title>` |
| `jenkins.../static/.../simple-page.css` | HTTP 200，3503B |
| `jenkins.juqinglan.com/` | HTTP 403（Jenkins 正常行为，页面内 JS 跳 `/login`） |
| `rancher.juqinglan.com/`（80） | HTTP 301 → `https://rancher.juqinglan.com/` |

### 外网（公网 IP 直连）

| 检查 | 结果 |
|---|---|
| `http://harbor.juqinglan.com/` | 200（88ms） |
| `http://jenkins.juqinglan.com/login` | 200（217ms） |
| `https://rancher.juqinglan.com/` | 200 |
| Harbor `main.js` 923KB / Jenkins `simple-page.css` 3.5KB | 均 200 |

安全组 80/443 均放行。

---

## 四、遗留事项

### 1. Docker push 走域名还不能用

Harbor 的 `EXT_ENDPOINT` 仍是 `http://172.28.154.33:8088`（`common/config/core/env`），registry 的 token realm 也指向该地址。网页登录不受影响，但 `docker login harbor.juqinglan.com` 会因无法走 HTTPS 而失败，且 token 服务名与域名不一致。

**要启用需两步**：

```yaml
# /upload/harbor/harbor.yml
external_url: http://harbor.juqinglan.com
```

```bash
cd /upload/harbor && ./prepare && docker-compose up -d
```

同时在 Docker 客户端（本机与 4 个 K8s 节点）把 `harbor.juqinglan.com` 加入 `insecure-registries`。

> 权衡：设置 `external_url` 后，registry 对外发布的 endpoint 会变成域名，原先用 `172.28.154.33:8088` 的 docker 客户端需要改用域名（或将域名解析到内网 IP）。

### 2. HTTPS 未配置

443 被 Rancher 容器独占。若 harbor/jenkins 也要 HTTPS，需要把 Rancher 也纳入 nginx 统一入口，由 nginx 做 TLS 终止（需 `*.juqinglan.com` 泛域名证书），属于架构调整。

### 3. Jenkins 数据目录（2026-11-06 已修复）

**原问题**：`mkdir /data/.jenkins` 后未设 `JENKINS_HOME`，数据实际写在 `/root/.jenkins`（93MB，40G 系统盘），数据盘空置。

**修复动作**：

1. `kill <pid>` 优雅停止旧 Jenkins（4 秒退出）
2. `rsync -a --delete /data/jenkins-old-home-20261106-014440/ /data/.jenkins/`（1440 个文件，93MB）
3. `JENKINS_HOME=/data/.jenkins setsid nohup java -jar /export/install/jenkins.war --httpPort=8000 >> /export/install/jenkins.log 2>&1 < /dev/null &`
4. 验证：`/proc/<pid>/environ` 中 `JENKINS_HOME=/data/.jenkins`；`/login` 20 秒后就绪；经 nginx 域名访问 200

**结果**：系统盘 `6.4G/40G (17%)`，数据盘 `9.5G/493G (3%)`。

**注意**：
- 旧数据留档在 `/data/jenkins-old-home-20261106-014440`（93MB），确认无误后可删除。
- 当前仍是 `nohup` 方式启动，**机器重启后不会自启**。如需开机自启，建议改用 systemd unit（`Environment=JENKINS_HOME=/data/.jenkins`）。
- 初次迁移时踩过一个坑：`pgrep -f 'jenkins.war'` 会把执行脚本的 shell 自身也匹配进去（脚本内容在 `bash -c` 的 argv 里），导致 `kill` 用了一串 PID 失败。稳妥做法是用 `ss -lntp` 读端口持有者。