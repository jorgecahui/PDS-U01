#!/usr/bin/env bash
# Verificación rápida de un entorno desplegado.
# Uso: ./scripts/smoke-test.sh https://mi-dominio.com
set -euo pipefail

BASE="${1:?Uso: ./scripts/smoke-test.sh https://mi-dominio.com}"
echo "==> Health backend"
curl -fsS "$BASE/actuator/health" | grep -q '"status":"UP"'
echo "OK"

echo "==> Health frontend"
curl -fsS "$BASE/healthz" | grep -q 'ok'
echo "OK"

echo "==> Proxy /api"
curl -fsS "$BASE/api/libros" > /dev/null
echo "OK"

echo "==> HTTPS y cabeceras"
curl -fsSI "$BASE" | grep -qi '^strict-transport-security'
echo "OK"
