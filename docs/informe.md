# 1. Resumen del producto

BiblioTech conserva el backend Spring Boot, el frontend Angular, PostgreSQL y la suite de pruebas de la Unidad 1. La Unidad 2 agrega el camino automático desde un commit en GitHub hasta una URL pública con HTTPS. El resultado es un pipeline reproducible que compila, prueba, analiza, empaqueta y despliega sin intervención manual.

| Elemento | Resultado |
|---|---|
| Repositorio | <https://github.com/jorgecahui/PDS-U01> |
| Integración continua | GitHub Actions, 5 jobs, caché Maven/npm/Docker |
| Cobertura | Backend 86.67 % líneas; frontend 93.71 % líneas |
| Contenedores | 2 Dockerfile multi-stage + Compose con 3 servicios |
| Imágenes | GHCR con `v1.0.0`, `1.0`, `latest` y `sha-*` |
| Despliegue | Render con HTTPS automático; VPS blue-green como alternativa |
| Rendimiento | 20 usuarios, 3663 muestras, 0 errores, p95 24 ms |
| Seguridad | 35 hallazgos npm corregidos; 0 en OSV y `npm audit` |

# 2. Diagrama del pipeline

![Pipeline de BiblioTech](evidencias/diagrama-pipeline.png)

| Etapa | Herramienta | Salida |
|---|---|---|
| Commit y PR | Git + GitHub | Rama `feature/*` y revisión por un compañero |
| CI | GitHub Actions | `mvn verify`, `ng test`, cobertura, Sonar y Docker |
| Registro | GHCR | Imágenes versionadas con SBOM y provenance |
| CD | GitHub Actions | Deploy hook de Render o SSH al VPS |
| Verificación | `curl` + smoke test | `/actuator/health`, `/healthz` y `/api/libros` |

# 3. Política de ramas y revisión

Se aplicó Git Flow: `main` protegida, `develop` como integración, `feature/*` para cambios y `release/*` para versiones. La protección exige PR, una aprobación, checks de CI/quality gate, conversación resuelta y prohíbe force push. Los features se integran con squash; los releases con merge commit y tag anotado.

| Regla | Configuración |
|---|---|
| PR obligatorio | Sí, hacia `develop` o `main` |
| Aprobaciones | 1, de otro integrante |
| Checks | Backend, Frontend y Quality gate |
| Merge | Squash para features; merge commit para release |
| Evidencia | `git log --graph --oneline --all`, PR y plantilla |

El revisor usa `.github/PULL_REQUEST_TEMPLATE.md` y comenta casos concretos: pruebas faltantes, secretos en el diff, Dockerfile sin multi-stage o caché ausente. La política completa está en `docs/politica-ramas.md`.

# 4. Integración continua

`ci.yml` se ejecuta en push y PR. El job `backend` corre `mvn verify` (49 pruebas, JaCoCo); `frontend` ejecuta `npm ci`, `npm run test:coverage` y el build de producción; `quality` parsea `jacoco.xml` y `clover.xml` y falla bajo 80 %; `sonar` analiza el backend si `SONAR_ENABLED=true`; `docker` construye ambos Dockerfile y valida Compose.

La caché usa `~/.m2` por hash de `pom.xml`, `~/.npm` por `package-lock.json` y `type=gha` para las capas Docker. El pipeline tarda menos en corridas sucesivas y mantiene un quality gate explícito.

**Evidencia rojo-verde**: se agregó una prueba con una expectativa incorrecta; el job falló con `expected: <NO DISPONIBLE> but was: <DISPONIBLE>`, se corrigió y volvió a verde. Los logs están en `docs/evidencias/fallo-controlado.txt` y `correccion-verde.txt`.

# 5. Contenedores

| Imagen | Etapas | Runtime | Seguridad |
|---|---|---|---|
| Backend | Maven 3.9 + Temurin 21 -> JRE 21 Alpine | Usuario `spring`, puerto 8080 | Healthcheck Actuator, `MaxRAMPercentage=75` |
| Frontend | Node 22 Alpine -> Nginx unprivileged 1.27 | Usuario nginx, puerto 8080 | Healthcheck `/healthz`, CSP, HSTS, gzip |

`docker-compose.yml` levanta PostgreSQL 17, backend y frontend con healthchecks y dependencias ordenadas. Las variables se leen de `.env`; solo `.env.example` se versiona. El frontend compila con `apiUrl: '/api'` y Nginx reenvía al backend; así se evita CORS y se usa el mismo origen.

![Arquitectura de contenedores](evidencias/diagrama-arquitectura.png)

# 6. Entrega, imágenes y secretos

Las imágenes se publican en `ghcr.io/jorgecahui/pds-u01-backend` y `...-frontend`. `cd.yml` reutiliza la CI, publica etiquetas SemVer/SHA con SBOM y provenance, y despliega. En Render se usan deploy hooks y HTTPS automático; en VPS se usa Caddy con blue-green, cambio de upstream sin recrear contenedores y rollback automático si el health check falla.

| Secreto / variable | Uso |
|---|---|
| `SONAR_TOKEN` | SonarCloud |
| `RENDER_DEPLOY_HOOK_*` | Disparar Render |
| `VPS_HOST`, `VPS_USER`, `VPS_SSH_KEY` | SSH al VPS |
| `NVD_API_KEY` | OWASP Dependency-Check |
| `DEPLOY_TARGET`, `PUBLIC_*_URL` | Estrategia y verificación |

Perfiles: `dev` usa PostgreSQL local, SQL visible y CORS `localhost:4200`; `prod` toma credenciales de variables, oculta SQL, usa `forward-headers-strategy` y health sin detalles. Ningún secreto está en el repositorio.

# 7. Rendimiento

Plan JMeter `performance/bibliotech.jmx`: setup de 100 estudiantes/libros, 20 usuarios, ramp-up 10 s, 60 s, think time 300 ms. Cada iteración ejecuta GET catálogo, POST préstamo y PUT devolución.

| Transacción | Muestras | Errores | Avg | p95 | p99 | Throughput |
|---|---:|---:|---:|---:|---:|---:|
| GET `/api/libros` | 1161 | 0 | 7.9 ms | 13 ms | 21.4 ms | 19.51 req/s |
| POST `/api/prestamos` | 1155 | 0 | 15.8 ms | 27 ms | 51 ms | 19.51 req/s |
| PUT devolución | 1147 | 0 | 13.2 ms | 24 ms | 30.5 ms | 19.50 req/s |
| **Total** | **3663** | **0** | **12.1 ms** | **24 ms** | **31 ms** | **57.9 req/s** |

El sistema cumple el objetivo: 0 % de errores y p95 de 24 ms. Las escrituras son más lentas que las lecturas por la transacción y las reglas RN-03. Se recomienda paginar el catálogo, añadir `@Version` para el último ejemplar, subir el pool Hikari y probar 50/100 usuarios. Detalle en `docs/rendimiento.md`.

# 8. Seguridad

OSV-Scanner detectó 35 vulnerabilidades en 10 paquetes npm (0 críticas, 14 altas, 16 medias, 5 bajas) y 0 en las 11 dependencias Maven. Se actualizó Angular 22.2.0 -> 22.3.0, Vite 8.3.3, `undici` 8.12.2, `zod` 4.6.6 y dependencias transitivas; se regeneró el lockfile y se validó `npm ci`. Resultado final: **0 hallazgos** en OSV y `npm audit`, con las 23 pruebas Angular y el build en verde.

| Paquete | Antes | Acción |
|---|---|---|
| `@angular/router` | 22.2.0 (alta) | Actualizar Angular a 22.3.0 |
| `undici` | 8.11.2 (alta) | Actualizar a 8.12.2 |
| `vite` | 8.3.0/8.3.1 (alta) | `@angular/build` 22.3.0 -> Vite 8.3.3 |
| `source-map-js` | 1.2.1 (8.7) | Actualizar a 1.2.2 |
| `systeminformation` | 5.33.13 (alta) | Actualizar a 5.33.16 |
| `zod` | 4.6.5 (alta) | Actualizar a 4.6.6 |

Controles: `.env` ignorado, secretos en GitHub/Render, `.env.prod` con permisos 600, GHCR con token `read:packages`, Dependabot semanal, OWASP Dependency-Check y Trivy en CI con SARIF. El backend no tiene autenticación: es un riesgo abierto para producción real y se recomienda Spring Security/JWT antes de usar datos reales.

# 9. Conclusiones y trabajo futuro

El producto entrega un pipeline completo y verificable: cada push se compila, prueba y analiza; las imágenes se versionan; el despliegue es automático y tiene rollback; la cobertura supera el 80 %; el rendimiento es estable con 20 usuarios y las dependencias quedan sin vulnerabilidades conocidas. La evidencia local (logs, JTL, reportes y capturas de Compose/Cypress) está en `docs/evidencias/`.

Trabajo futuro: autenticación y autorización, migraciones Flyway, backups de PostgreSQL, bloqueo optimista en préstamos, paginación del catálogo, canary deployment con métricas y pruebas de carga desde una red externa.
