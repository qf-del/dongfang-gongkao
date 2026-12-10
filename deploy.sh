#!/usr/bin/env bash
# 东方公考 · 一键部署脚本（Ubuntu 20.04/22.04，root 执行）
set -e
export DEBIAN_FRONTEND=noninteractive

echo "==> 1/5 安装基础环境"
apt-get update -y
apt-get install -y curl git ca-certificates >/dev/null
if ! command -v node >/dev/null 2>&1; then
  echo "==> 2/5 安装 Node 20"
  curl -fsSL https://deb.nodesource.com/setup_20.x | bash - >/dev/null
  apt-get install -y nodejs >/dev/null
fi
echo "Node 版本: $(node -v)"

echo "==> 3/5 拉取代码"
rm -rf /opt/gongkao
git clone --depth 1 https://gitee.com/qian-fei888/dongfang-gongkao.git /opt/gongkao
cd /opt/gongkao
npm install --omit=dev >/dev/null 2>&1 || true

echo "==> 4/5 配置常驻进程（开机自启）"
npm i -g pm2 >/dev/null 2>&1
pm2 delete gongkao >/dev/null 2>&1 || true
PORT=8080 pm2 start npm --name gongkao -- start
pm2 save >/dev/null
env PATH=$PATH:/usr/bin pm2 startup systemd -u root --hp /root >/dev/null 2>&1 || true

echo "==> 5/5 本机放行 8080"
iptables -I INPUT -p tcp --dport 8080 -j ACCEPT 2>/dev/null || true

IP=$(curl -s --max-time 6 https://ifconfig.me || echo "你的公网IP")
echo ""
echo "================ 部署完成 ================"
echo "访问地址: http://$IP:8080"
echo "后台地址: http://$IP:8080/#/admin   口令: 12345678"
echo ""
echo "最后一步：在腾讯云控制台 -> 防火墙 -> 添加规则 -> TCP 8080"
echo "=========================================="
