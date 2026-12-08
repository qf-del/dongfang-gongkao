FROM node:20-slim

WORKDIR /app

COPY . .

# 允许非 root 用户写入 data 目录（报名数据落盘）
RUN chmod -R 777 /app

# 容器平台默认端口（Koyeb / 通用 PaaS 常用 8000）
ENV PORT=8000
EXPOSE 8000

CMD ["npm", "start"]
