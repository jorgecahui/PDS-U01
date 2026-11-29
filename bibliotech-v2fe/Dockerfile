# syntax=docker/dockerfile:1.7
# ---------- Etapa 1: compilación Angular ----------
FROM node:22-alpine AS build

WORKDIR /app

# Evita descargar el binario de Cypress dentro de la imagen.
ENV CYPRESS_INSTALL_BINARY=0 \
    NG_CLI_ANALYTICS=false

COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm \
    npm ci --no-audit --no-fund

COPY . .
RUN npm run build -- --configuration production

# ---------- Etapa 2: servidor Nginx sin privilegios ----------
FROM nginxinc/nginx-unprivileged:1.27-alpine AS runtime

ENV PORT=8080 \
    BACKEND_URL=http://backend:8080

COPY --from=build /app/dist/bibliotech-v2fe/browser /usr/share/nginx/html
COPY deploy/nginx/default.conf.template /etc/nginx/templates/default.conf.template

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=15s --retries=5 \
    CMD wget -qO- "http://127.0.0.1:${PORT}/healthz" >/dev/null 2>&1 || exit 1

# La imagen oficial ejecuta docker-entrypoint.d/20-envsubst-on-templates.sh.
CMD ["nginx", "-g", "daemon off;"]
