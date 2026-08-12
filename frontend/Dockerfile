# ── Etapa 1: build do Vite ────────────────────────────────────────────────────
FROM node:20-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .
# Usa as variáveis de ambiente para build Docker (VITE_API_URL vazio → nginx proxy).
RUN cp .env.docker .env && npm run build

# ── Etapa 2: nginx para servir o build estático ───────────────────────────────
FROM nginx:1.27-alpine
COPY --from=build /app/dist /usr/share/nginx/html

# Configuração do nginx: serve arquivos estáticos e faz proxy da API para o back-end.
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
