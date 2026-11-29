FROM node:20-alpine AS build
WORKDIR /app

# 国内 npm 源 + 重试参数（alpine 下官方源易触发 npm 崩溃）
RUN npm config set registry https://registry.npmmirror.com \
 && npm config set fetch-retries 5 \
 && npm config set fetch-retry-maxtimeout 120000 \
 && npm config set fund false \
 && npm config set audit false

COPY package*.json ./

# lock 文件里的 registry 地址同步替换，再安装；失败时退回 npm install
RUN sed -i 's|https://registry.npmjs.org|https://registry.npmmirror.com|g' package-lock.json \
 && (npm ci --no-audit --no-fund || npm install --no-audit --no-fund)

COPY . .
RUN npm run build

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
