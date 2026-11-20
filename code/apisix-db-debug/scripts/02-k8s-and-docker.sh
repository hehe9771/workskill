#!/bin/bash
echo '=== kubectl 版本 ==='
/usr/bin/kubectl version --client 2>&1 | head -5
ls -la /usr/bin/kubectl
file /usr/bin/kubectl 2>/dev/null | head -2
echo
echo '=== kubeconfig context ==='
grep -E '^\s*(server|name|current-context|cluster|user):' ~/.kube/config | head -30
echo
echo '=== kubectl get nodes ==='
timeout 20 /usr/bin/kubectl get nodes -o wide 2>&1 | head -20
echo
echo '=== docker ps ==='
docker ps --format 'table {{.ID}}\t{{.Names}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}' 2>&1 | head -30
echo
echo '=== docker compose ls ==='
docker compose ls 2>&1 | head -20
echo
echo '=== 全容器（含停止） ==='
docker ps -a --format '{{.Names}}\t{{.Image}}\t{{.Status}}' 2>&1 | head -40