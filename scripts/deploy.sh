#!/usr/bin/env bash
# Despliegue blue-green en un VPS con Docker Compose + Caddy.
#
# Uso:
#   ./scripts/deploy.sh v1.0.0
#
# Requisitos en el servidor:
#   - docker compose v2
#   - .env.prod con las variables de .env.prod.example
#   - docker login ghcr.io con un token de solo lectura (read:packages)
set -euo pipefail

TAG="${1:-${IMAGE_TAG:-latest}}"
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if [[ ! -f .env.prod ]]; then
  echo "ERROR: falta .env.prod (copiar desde .env.prod.example)." >&2
  exit 1
fi

set -a
# shellcheck disable=SC1091
source .env.prod
set +a
export IMAGE_TAG="$TAG"

COMPOSE=(docker compose --env-file .env.prod -f docker-compose.prod.yml)
STATE_DIR="deploy/caddy"
ACTIVE="$(tr -d '[:space:]' < "$STATE_DIR/active-color" 2>/dev/null || true)"
ACTIVE="${ACTIVE:-blue}"
if [[ "$ACTIVE" == "blue" ]]; then INACTIVE="green"; else INACTIVE="blue"; fi

echo "==> Despliegue $TAG: activo=$ACTIVE, nuevo=$INACTIVE"

echo "==> Descargando imágenes"
"${COMPOSE[@]}" --profile "$INACTIVE" pull "backend-$INACTIVE" frontend

echo "==> Levantando backend-$INACTIVE con la versión $TAG"
"${COMPOSE[@]}" --profile "$INACTIVE" up -d --no-deps "backend-$INACTIVE"

echo "==> Esperando healthcheck de backend-$INACTIVE"
HEALTHY=0
for _ in $(seq 1 60); do
  STATUS="$(docker inspect --format '{{if .State.Health}}{{.State.Health.Status}}{{else}}starting{{end}}' "bibliotech-backend-$INACTIVE" 2>/dev/null || echo starting)"
  if [[ "$STATUS" == "healthy" ]]; then HEALTHY=1; break; fi
  if [[ "$STATUS" == "unhealthy" ]]; then break; fi
  sleep 5
done

if [[ "$HEALTHY" -ne 1 ]]; then
  echo "ERROR: backend-$INACTIVE no quedó healthy; se conserva $ACTIVE." >&2
  "${COMPOSE[@]}" --profile "$INACTIVE" logs --tail=80 "backend-$INACTIVE" >&2 || true
  "${COMPOSE[@]}" --profile "$INACTIVE" stop "backend-$INACTIVE" || true
  exit 1
fi

echo "==> Cambiando tráfico a backend-$INACTIVE"
printf 'reverse_proxy backend-%s:8080\n' "$INACTIVE" > "$STATE_DIR/upstream.caddy"
"${COMPOSE[@]}" exec -T caddy caddy reload --config /etc/caddy/Caddyfile --adapter caddyfile

echo "==> Actualizando frontend"
"${COMPOSE[@]}" up -d --no-deps frontend

echo "==> Verificando URL pública https://$DOMAIN"
VERIFIED=0
for _ in $(seq 1 30); do
  if curl -fsS --max-time 15 "https://$DOMAIN/actuator/health" | grep -q '"status":"UP"'; then
    VERIFIED=1; break
  fi
  sleep 5
done

if [[ "$VERIFIED" -ne 1 ]]; then
  echo "ERROR: la verificación pública falló; rollback a $ACTIVE." >&2
  printf 'reverse_proxy backend-%s:8080\n' "$ACTIVE" > "$STATE_DIR/upstream.caddy"
  "${COMPOSE[@]}" exec -T caddy caddy reload --config /etc/caddy/Caddyfile --adapter caddyfile || true
  "${COMPOSE[@]}" --profile "$INACTIVE" stop "backend-$INACTIVE" || true
  exit 1
fi

printf '%s\n' "$INACTIVE" > "$STATE_DIR/active-color"
printf '%s\n' "$ACTIVE" > "$STATE_DIR/previous-color"

echo "==> OK: $INACTIVE ($TAG) atiende https://$DOMAIN"
echo "    Rollback manual: ./scripts/rollback.sh"
