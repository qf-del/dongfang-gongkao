FROM node:20-slim

WORKDIR /app

COPY . .

# 允许非 root 用户写入 data 目录（报名数据落盘）
RUN chmod -R 777 /app

# Hugging Face Spaces 默认要求应用监听 7860
ENV PORT=7860
EXPOSE 7860

CMD ["npm", "start"]
