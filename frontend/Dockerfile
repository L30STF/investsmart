# ---------- Stage 1: build ----------
FROM node:24-alpine AS build
WORKDIR /app

# Install dependencies first (cached until package files change)
COPY package.json package-lock.json ./
RUN npm ci

# Then copy the source and build
COPY . .
RUN npm run build

# ---------- Stage 2: serve ----------
FROM nginxinc/nginx-unprivileged:stable-alpine

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 8080