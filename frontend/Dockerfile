# =============================================================
# 计算机知识查询软件 — 前端 Dockerfile
# React 18 + TypeScript 5 + Vite 5 + pnpm
# 安装依赖并编译输出 dist/
# 构建命令由 docker-compose 指定（pnpm build）
# =============================================================

FROM node:20-alpine
WORKDIR /app

# 全局安装 pnpm
RUN npm install -g pnpm

# 复制包管理文件并安装依赖
COPY package.json ./
RUN pnpm install

# 复制源码
COPY . .

# 构建输出到 dist/（由 docker-compose command 触发）
CMD ["pnpm", "build"]