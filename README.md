# BiblioTech — Pipeline CI/CD y despliegue con contenedores (Unidad 2)

Repositorio: <https://github.com/jorgecahui/PDS-U01>

Producto académico de **Pruebas y Despliegue del Software**. Continúa el BiblioTech de la Unidad 1 (backend Spring Boot, frontend Angular, PostgreSQL y suite de pruebas) y agrega el camino automático de GitHub a producción: integración continua, análisis estático, contenedores, imágenes versionadas, despliegue con HTTPS, pruebas de rendimiento y escaneo de dependencias.

## Novedades de la Unidad 2

| Componente | Implementación |
|---|---|
| Flujo Git | `main` protegida, `develop`, `feature/*`, PR con revisión y plantilla |
| Integración continua | `.github/workflows/ci.yml`: Maven, Angular, cobertura, caché, SonarCloud opcional y Docker |
| Análisis estático | `sonar-project.properties` + quality gate |
| Contenedores | Dockerfile multi-stage de backend y frontend, usuario no root, healthchecks |
| Docker Compose | `docker-compose.yml` levanta backend, frontend y PostgreSQL |
| Imágenes | `cd.yml` publica en GHCR con `v1.0.0`, `1.0`, `latest` y `sha-*` |
| Despliegue | Render con HTTPS automático (principal) o VPS con Caddy blue-green (alternativa) |
| Secretos y perfiles | GitHub Secrets, `.env.example`, perfiles `dev` y `prod` |
| Rendimiento | Plan JMeter `performance/bibliotech.jmx` y resultados reales |
| Seguridad | OSV-Scanner, npm audit, OWASP Dependency-Check, Trivy y Dependabot |

## Estructura

```text
PDS-U01/
├── .github/
│   ├── workflows/
│   │   ├── ci.yml                 # compilar, probar, cobertura, Sonar, Docker
│   │   ├── cd.yml                 # publicar imágenes y desplegar
│   │   ├── security.yml           # OSV, npm audit, OWASP y Trivy
│   │   └── e2e.yml                # Cypress sobre Docker Compose
│   ├── PULL_REQUEST_TEMPLATE.md
│   └── dependabot.yml
├── bibliotech_v2/                 # Backend Spring Boot (Unidad 1)
│   ├── Dockerfile                 # multi-stage Maven -> JRE Alpine
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   ├── application-dev.properties
│   │   └── application-prod.properties
│   ├── docs/                      # Informe y evidencias de la Unidad 1
│   └── pom.xml                    # JaCoCo check + perfil OWASP
├── bibliotech-v2fe/               # Frontend Angular (Unidad 1)
│   ├── Dockerfile                 # multi-stage Node -> Nginx unprivileged
│   ├── deploy/nginx/default.conf.template
│   ├── src/environments/          # API local vs /api relativo
│   └── cypress/                   # E2E de la Unidad 1
├── performance/                   # Plan JMeter, JTL y resumen
├── deploy/                        # Caddyfile y estado blue-green
├── scripts/                       # deploy.sh, rollback.sh, smoke-test.sh
├── docs/                          # Pipeline, ramas, entrega, rendimiento, seguridad
├── docker-compose.yml             # Backend + frontend + PostgreSQL
├── docker-compose.prod.yml        # Blue-green + Caddy para VPS
├── render.yaml                    # Blueprint de Render
├── sonar-project.properties
├── .env.example
└── README.md
```

## Requisitos

- Java 21 y Maven Wrapper (`bibliotech_v2/mvnw.cmd`).
- Node.js 22+ y npm 11+.
- Docker Desktop con Docker Compose v2.
- PostgreSQL 17 solo si se ejecuta sin contenedores.

## Ejecución local con Docker Compose

```powershell
Copy-Item .env.example .env
docker compose up -d --build
docker compose ps
```

Servicios:

| Servicio | URL local | Healthcheck |
|---|---|---|
| Frontend | <http://localhost:4200> | `/healthz` |
| Backend | <http://localhost:8080> | `/actuator/health` |
| PostgreSQL | `db:5432` (solo red interna) | `pg_isready` |

El frontend de producción usa `environment.prod.ts` con `apiUrl: '/api'`; Nginx reenvía `/api/*` al backend, por lo que no hay CORS en el flujo normal.

Detener y limpiar:

```powershell
docker compose down
docker compose down -v   # elimina también el volumen de PostgreSQL
```

## Ejecución sin contenedores

```powershell
# Backend -> http://localhost:8080
cd bibliotech_v2
.\mvnw.cmd spring-boot:run

# Frontend -> http://localhost:4200 (otra terminal)
cd bibliotech-v2fe
npm install
npx ng serve
```

La base se configura con `DB_URL`, `DB_USER` y `DB_PASSWORD`; en desarrollo los valores por defecto están en `application-dev.properties`.

## Integración continua

`ci.yml` se ejecuta en cada push y PR:

| Job | Comando | Resultado |
|---|---|---|
| `Backend · Maven verify` | `./mvnw -B verify` | 49 pruebas, JaCoCo ≥ 80 % |
| `Frontend · Angular test + build` | `npm ci`, `npm run test:coverage`, `npm run build` | 23 pruebas, cobertura ≥ 80 % |
| `Quality gate` | `scripts/check-coverage.mjs` | Falla si la cobertura baja del 80 % |
| `SonarCloud` | `sonarqube-scan-action` | Activo con `SONAR_ENABLED=true` |
| `Docker` | Buildx + `docker compose config` | Valida ambos Dockerfile |

Caché: Maven (`~/.m2`), npm (`~/.npm`) y Docker Buildx (`type=gha`).

## Entrega continua

`cd.yml` se ejecuta al integrar en `main` o al publicar un tag `v*.*.*`:

1. Ejecuta la CI completa (reusable workflow).
2. Publica `ghcr.io/jorgecahui/pds-u01-backend` y `...-frontend` con etiquetas SemVer/SHA y SBOM.
3. Despliega:
   - **Render** (por defecto): dispara los deploy hooks y verifica HTTPS.
   - **VPS** (`DEPLOY_TARGET=vps`): SSH + `scripts/deploy.sh` con blue-green y rollback automático.

Ver [`docs/entrega.md`](docs/entrega.md) para la configuración de secretos, perfiles y rollback.

## Resultados actuales

| Nivel | Cantidad | Resultado |
|---|---:|---|
| Backend (JUnit, camino básico, Mockito, controlador, integración) | 49 | En verde |
| Angular (Vitest) | 23 | En verde |
| Cypress E2E sobre Docker Compose | 5 | En verde |
| Cobertura backend (JaCoCo) | 86.67 % líneas | ≥ 80 % |
| Cobertura frontend (Vitest/Clover) | 93.71 % líneas | ≥ 80 % |
| JMeter | 3663 muestras, 20 usuarios, 60 s | 0 errores, p95 24 ms |
| OSV / npm audit | 35 hallazgos -> 0 | Corregidos |
| Trivy | Configurado en CI | Reporte SARIF |

## Pruebas

```powershell
# Backend
cd bibliotech_v2
.\mvnw.cmd verify

# Frontend
cd ..\bibliotech-v2fe
npm run test:coverage
npm run build -- --configuration production

# E2E (requiere el stack levantado)
npx cypress run

# API (Newman, backend local)
cd ..\bibliotech_v2
npx newman run postman/coleccion.json

# Rendimiento
cd ..
jmeter -n -t performance/bibliotech.jmx -l performance/resultados.jtl `
  -e -o performance/reporte -Jusers=20 -Jramp=10 -Jduration=60 -Jstudents=100
python performance/resumir.py
```

## Documentación

| Documento | Contenido |
|---|---|
| [`docs/pipeline.md`](docs/pipeline.md) | Diagrama, jobs, caché, quality gates y evidencia rojo->verde |
| [`docs/politica-ramas.md`](docs/politica-ramas.md) | Git Flow, protección de ramas, PR y criterios de revisión |
| [`docs/entrega.md`](docs/entrega.md) | Versionado, imágenes, secretos, perfiles, Render/VPS y rollback |
| [`docs/rendimiento.md`](docs/rendimiento.md) | Plan JMeter, resultados y recomendaciones |
| [`docs/seguridad.md`](docs/seguridad.md) | Hallazgos OSV/npm, acciones y controles de secretos |
| [`docs/informe.md`](docs/informe.md) | Informe del producto (versión Markdown) |
| [`docs/informeU02.pdf`](docs/informeU02.pdf) | Informe final en PDF (máximo 8 páginas) |
| [`performance/bibliotech.jmx`](performance/bibliotech.jmx) | Plan de JMeter |
| [`bibliotech_v2/docs/informeU01.pdf`](bibliotech_v2/docs/informeU01.pdf) | Producto de la Unidad 1 |

## Hallazgos principales de la Unidad 2

1. **`npm ci` falló tras actualizar Angular**: el lockfile quedó inconsistente (`chokidar@6` faltante). Se regeneró limpiamente y se validó con `npm ci --dry-run`; CI y Docker volvieron a construir.
2. **35 vulnerabilidades npm**: se actualizó Angular 22.2.0 -> 22.3.0, Vite 8.3.3 y dependencias transitivas; quedaron **0** hallazgos sin romper las 23 pruebas.
3. **JMeter devolución con variable vacía**: el PreProcessor global borraba `prestamoId` antes del PUT. Se movió al scope de `GET /api/libros` y se usó un JSON Extractor; la corrida final quedó con **0 errores**.
4. **Render free duerme el servicio**: se documenta el cold start y se recomienda plan pago o keep-alive para producción real.
5. **Condición de carrera del último ejemplar**: riesgo abierto de la Unidad 1; se recomienda `@Version` como trabajo futuro.

## Notas de compatibilidad

- Angular 22 usa Vitest; la cobertura se pide con `npm run test:coverage` (no `--code-coverage`).
- Cypress 16 usa `expose` para configuración pública; `env` queda para secretos con `cy.env()`.
- Las pruebas de integración usan H2 (`src/test/resources/application.properties`) y no tocan PostgreSQL.
- `render.yaml` construye la misma imagen multi-stage; las imágenes de GHCR son el artefacto versionado para auditoría y para el despliegue VPS.
- SonarCloud: ajustar `sonar.organization` y `sonar.projectKey` en `sonar-project.properties` si la organización real difiere de `jorgecahui`.
