#!/usr/bin/env bash
# Rollback inmediato en el VPS: devuelve el tráfico al color anterior.
# Uso: ./scripts/rollback.sh
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if [[ ! -f .env.prod ]]; then
  echo "ERROR: falta .env.prod." >&2
  exit 1
fi

set -a
# shellcheck disable=SC1091
source .env.prod
set +a

COMPOSE=(docker compose --env-file .env.prod -f docker-compose.prod.yml)
STATE_DIR="deploy/caddy"
ACTIVE="$(tr -d '[:space:]' < "$STATE_DIR/active-color")"
PREVIOUS="$(tr -d '[:space:]' < "$STATE_DIR/previous-color")"

if [[ -z "$PREVIOUS" || "$PREVIOUS" == "$ACTIVE" ]]; then
  echo "ERROR: no hay un color anterior registrado." >&2
  exit 1
fi

if ! docker inspect "bibliotech-backend-$PREVIOUS" >/dev/null 2>&1; then
  echo "ERROR: el contenedor bibliotech-backend-$PREVIOUS no existe." >&2
  exit 1
fi

echo "==> Rollback: $ACTIVE -> $PREVIOUS"
printf 'reverse_proxy backend-%s:8080\n' "$PREVIOUS" > "$STATE_DIR/upstream.caddy"
"${COMPOSE[@]}" exec -T caddy caddy reload --config /etc/caddy/Caddyfile --adapter caddyfile

for _ in $(seq 1 20); do
  if curl -fsS --max-time 15 "https://$DOMAIN/actuator/health" | grep -q '"status":"UP"'; then
    printf '%s\n' "$PREVIOUS" > "$STATE_DIR/active-color"
    printf '%s\n' "$ACTIVE" > "$STATE_DIR/previous-color"
    echo "==> OK: rollback completado; atiende $PREVIOUS."
    exit 0
  fi
  sleep 5
done

echo "ERROR: el rollback no respondió; revisar Caddy y contenedores." >&2
exit 1
