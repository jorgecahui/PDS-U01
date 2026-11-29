# Entrega, versionado y despliegue

## 1. Versionado semántico

BiblioTech usa **SemVer** `MAJOR.MINOR.PATCH`:

| Versión | Significado | Ejemplo |
|---|---|---|
| `MAJOR` | Cambios incompatibles de API o modelo | `v2.0.0` |
| `MINOR` | Nueva funcionalidad compatible | `v1.1.0` |
| `PATCH` | Corrección compatible | `v1.0.1` |

El tag `v1.0.0` de este producto corresponde al pipeline completo de la Unidad 2.

### Etiquetas de imagen

`docker/metadata-action` genera, por cada publicación:

| Etiqueta | Cuándo | Ejemplo |
|---|---|---|
| `v1.0.0` | Push de tag `v1.0.0` | `ghcr.io/jorgecahui/pds-u01-backend:v1.0.0` |
| `1.0` | Push de tag `v1.0.0` | `ghcr.io/jorgecahui/pds-u01-backend:1.0` |
| `latest` | Push a `main` | `ghcr.io/jorgecahui/pds-u01-backend:latest` |
| `sha-<commit>` | Cada push | `ghcr.io/jorgecahui/pds-u01-backend:sha-5cc133f` |

Imágenes publicadas:

```text
ghcr.io/jorgecahui/pds-u01-backend
ghcr.io/jorgecahui/pds-u01-frontend
```

Verificación:

```bash
docker pull ghcr.io/jorgecahui/pds-u01-backend:v1.0.0
docker pull ghcr.io/jorgecahui/pds-u01-frontend:v1.0.0
docker image inspect ghcr.io/jorgecahui/pds-u01-backend:v1.0.0 --format '{{.RepoDigests}}'
```

## 2. Secretos y variables

Ningún secreto vive en el repositorio. `.env` y `.env.prod` están en `.gitignore`; solo se versionan `.env.example` y `.env.prod.example` con placeholders.

### GitHub Secrets

| Secreto | Uso | Obligatorio |
|---|---|---|
| `SONAR_TOKEN` | SonarCloud | Solo si `SONAR_ENABLED=true` |
| `RENDER_DEPLOY_HOOK_BACKEND` | Deploy hook del backend en Render | Para Render |
| `RENDER_DEPLOY_HOOK_FRONTEND` | Deploy hook del frontend en Render | Para Render |
| `VPS_HOST` / `VPS_USER` / `VPS_SSH_KEY` / `VPS_PORT` | Acceso SSH al VPS | Para VPS |
| `NVD_API_KEY` | OWASP Dependency-Check | Opcional (recomendado) |

`GITHUB_TOKEN` lo provee Actions automáticamente y se usa para publicar en GHCR.

### GitHub Variables

| Variable | Valores | Uso |
|---|---|---|
| `SONAR_ENABLED` | `true` / `false` | Activa el job de SonarCloud |
| `DEPLOY_TARGET` | `render` (por defecto) / `vps` | Elige la estrategia de despliegue |
| `PUBLIC_BACKEND_URL` | `https://bibliotech-api.onrender.com` | Verificación del backend |
| `PUBLIC_FRONTEND_URL` | `https://bibliotech-web.onrender.com` | Verificación del frontend y URL del environment |

### Secretos en el servidor

- `.env.prod` con permisos `600`, propietario del usuario de despliegue.
- `docker login ghcr.io` con un token de solo lectura (`read:packages`).
- Nunca se ejecuta `docker compose config` con secretos en logs; el workflow no imprime `.env.prod`.

## 3. Perfiles de Spring Boot

| Propiedad | `dev` | `prod` |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` | `prod` |
| `spring.jpa.show-sql` | `true` | `false` |
| `ddl-auto` | `update` | `update` (para el alcance del curso) |
| `DB_URL` | `jdbc:postgresql://localhost:5432/bibliotech_db` por defecto | Obligatoria por variable |
| CORS | `http://localhost:4200` | `https://<dominio>` |
| Actuator | `health` con detalles | `health` sin detalles |
| `server.forward-headers-strategy` | — | `framework` (proxy HTTPS) |

El perfil `prod` no contiene contraseñas: todas llegan de Render o de `.env.prod`.

Para migraciones formales se recomienda Flyway; en este producto Hibernate mantiene el esquema con `ddl-auto=update`.

## 4. Estrategia de entrega elegida

### Opción principal: rolling en Render

Render reemplaza la instancia por una nueva y solo enruta tráfico cuando el health check `/actuator/health` responde `UP`. Es una estrategia **rolling gestionada por la plataforma**, adecuada porque:

- BiblioTech es una aplicación pequeña con una sola instancia por servicio.
- No hay necesidad de mantener dos versiones simultáneas ni de enrutamiento por porcentaje.
- Render provee HTTPS y dominio `*.onrender.com` sin operar certificados.
- El frontend y el backend se despliegan como servicios separados; el frontend usa `http://bibliotech-api:8080` en la red privada.

**Rollback**: en Render, **Deploys -> Rollback** permite volver a un deploy anterior. El workflow `cd.yml` también puede relanzarse desde un tag anterior (`workflow_dispatch` con `image_tag`), y las imágenes `v1.0.0`, `1.0`, `sha-*` quedan en GHCR para reconstruir el entorno.

### Alternativa: blue-green en VPS

Para un servidor propio se implementó `docker-compose.prod.yml` + Caddy:

- Dos colores de backend: `backend-blue` y `backend-green`.
- Caddy enruta `/api/*` y `/actuator/*` al color activo.
- `scripts/deploy.sh` levanta el color inactivo con la nueva etiqueta, espera el health check, cambia el upstream y recarga Caddy sin cortar conexiones.
- Si la verificación pública falla, vuelve el upstream anterior y detiene el color nuevo.
- `scripts/rollback.sh` devuelve el tráfico al color anterior en segundos.
- Caddy obtiene y renueva el certificado de Let's Encrypt para `DOMAIN`.

**Por qué no canary**: no hay volumen de tráfico ni service mesh que justifiquen un reparto porcentual; el costo operativo sería mayor que el beneficio para este producto.

## 5. Despliegue en Render (paso a paso)

1. En Render: **New -> Blueprint** y seleccionar el repositorio. Render lee `render.yaml`.
2. Crear los servicios `bibliotech-api`, `bibliotech-web` y la base `bibliotech-db`.
3. Copiar las URL públicas (`https://bibliotech-api.onrender.com` y `https://bibliotech-web.onrender.com`).
4. En GitHub: **Settings -> Secrets and variables -> Actions**:
   - Secret `RENDER_DEPLOY_HOOK_BACKEND`: Render -> servicio API -> **Settings -> Deploy Hook**.
   - Secret `RENDER_DEPLOY_HOOK_FRONTEND`: ídem en el servicio web.
   - Variable `PUBLIC_BACKEND_URL` y `PUBLIC_FRONTEND_URL`.
   - Variable `DEPLOY_TARGET=render` (o dejarla vacía).
5. Hacer push a `main` o ejecutar **Actions -> CD -> Run workflow**.
6. Verificar:

   ```bash
   curl -fsS https://bibliotech-api.onrender.com/actuator/health
   curl -fsS https://bibliotech-web.onrender.com/healthz
   curl -fsS https://bibliotech-web.onrender.com/api/libros
   ```

7. Si el frontend cambia de nombre, ajustar `APP_CORS_ALLOWED_ORIGINS` en `render.yaml` o en el panel de Render. El proxy `/api` del frontend evita CORS en el flujo normal.

> Render construye la imagen multi-stage desde el mismo `Dockerfile` que CI valida. Las imágenes de GHCR son el artefacto versionado e inmutable para auditoría y para la opción VPS.

## 6. Despliegue en VPS (paso a paso)

Requisitos: VPS Linux, Docker + Compose, dominio con DNS `A` apuntando al servidor, puertos 80/443 abiertos.

```bash
# 1. Clonar
sudo mkdir -p /opt/bibliotech && sudo chown "$USER" /opt/bibliotech
git clone https://github.com/jorgecahui/PDS-U01.git /opt/bibliotech
cd /opt/bibliotech

# 2. Configurar secretos
cp .env.prod.example .env.prod
chmod 600 .env.prod
# editar POSTGRES_PASSWORD, DOMAIN, ACME_EMAIL, GHCR_OWNER

# 3. Autenticarse en GHCR (token read:packages)
echo "$GHCR_TOKEN" | docker login ghcr.io -u jorgecahui --password-stdin

# 4. Primer despliegue (blue)
./scripts/deploy.sh v1.0.0

# 5. Verificar
curl -fsS "https://$DOMAIN/actuator/health"
curl -fsS "https://$DOMAIN/api/libros"

# 6. Rollback si hace falta
./scripts/rollback.sh
```

En GitHub, configurar `DEPLOY_TARGET=vps` y los secretos `VPS_*`. El job `deploy-vps` hace `git pull`, ejecuta `scripts/deploy.sh` y falla si el health check público no queda `UP`.

## 7. Matriz de rollback

| Escenario | Acción | Tiempo estimado |
|---|---|---|
| Render: nueva versión falla | Panel Render -> Deploys -> Rollback | < 2 min |
| Render: rollback desde CLI | Re-ejecutar CD con la etiqueta anterior | 5–10 min |
| VPS: health check falla | `scripts/deploy.sh` revierte solo | < 1 min |
| VPS: error detectado después | `scripts/rollback.sh` | < 30 s |
| Imagen corrupta | `docker pull` de la etiqueta `sha-*` anterior | 1–2 min |
| Base de datos | `pg_dump`/restauración (trabajo futuro: backups automáticos) | Depende del tamaño |

## 8. URL pública y HTTPS

- **Render**: HTTPS automático en `*.onrender.com`; el frontend consume `/api` por su Nginx interno y la red privada de Render.
- **VPS**: Caddy obtiene el certificado de Let's Encrypt para `DOMAIN` y redirige HTTP a HTTPS. Cabeceras HSTS, CSP, `X-Content-Type-Options`, `X-Frame-Options` y `Referrer-Policy`.
- El backend usa `server.forward-headers-strategy=framework` para respetar `X-Forwarded-Proto` detrás del proxy.

Completar aquí la URL real una vez desplegado:

```text
Frontend: https://________________________
Backend:  https://________________________
```
