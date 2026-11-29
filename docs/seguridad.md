# Seguridad: dependencias, secretos y escaneo

## 1. Herramientas y alcance

| Herramienta | Alcance | Dónde se ejecuta | Evidencia |
|---|---|---|---|
| OSV-Scanner 2.7.1 | `pom.xml` (11 paquetes Maven) y `package-lock.json` (608 paquetes npm) | Local y workflow `security.yml` | `docs/evidencias/osv-results*.txt` |
| `npm audit` | Dependencias npm del frontend | Local y `security.yml` | `docs/evidencias/npm-audit*.json` |
| OWASP Dependency-Check 13.0.0 | Backend Maven (perfil `security`) | `security.yml` (semanal) | `target/dependency-check-report.html` |
| Trivy | Imágenes y sistema de archivos | `security.yml` (SARIF + Code Scanning) | `trivy-results.sarif` |
| Dependabot | Maven, npm, Actions y Docker | Semanal | Pull requests automáticos |
| GitHub Secret Scanning | Repositorio | GitHub | Alertas del repositorio |

> Nota de transparencia: en la estación local, Trivy no pudo descargar la base de vulnerabilidades por un timeout de red (`mirror.gcr.io/aquasec/trivy-db`). El escaneo de imágenes queda configurado en CI, donde la descarga se reintenta en cada ejecución. Los resultados locales que se documentan provienen de OSV-Scanner y `npm audit`.

## 2. Línea base: hallazgos antes de corregir

Primera ejecución de OSV-Scanner (28/11/2026):

```text
Total 10 packages affected by 35 known vulnerabilities
(0 Critical, 14 High, 16 Medium, 5 Low, 0 Unknown) from 1 ecosystem.
35 vulnerabilities can be fixed.
```

El backend Maven (`spring-boot-starter-*`, PostgreSQL, H2) **no presentó hallazgos**. Los 35 hallazgos estaban en dependencias npm del frontend; la mayoría son de desarrollo (build/test), pero `@angular/router` es runtime.

### Tabla de hallazgos y acciones

| Paquete | Versión afectada | Severidad | IDs representativos | Acción aplicada | Estado |
|---|---|---|---|---|---|
| `@angular/router` | 22.2.0 | Alta (8.2) | GHSA-57xq-rjx2-v5xh, GHSA-62vg-58rm-qff7 | Actualizar Angular 22.2.0 -> 22.3.0 | Corregido |
| `undici` | 8.11.2 | Alta (7.4–7.5) | GHSA-2m5v-pch6-74hx, GHSA-qrxm-fqhp-jwvm, GHSA-xjj6-f33q-929c | Actualización transitiva a 8.12.2 | Corregido |
| `vite` | 8.3.0 / 8.3.1 | Alta (6.3–7.5) | GHSA-587h-7wmj-h5pm, GHSA-698v-4r3x-3vcv, GHSA-r825-w8mm-5pxw | `@angular/build` 22.3.0 -> Vite 8.3.3 | Corregido |
| `@modelcontextprotocol/server` | 2.0.0 | Alta (7.5–7.7) | GHSA-46jr-4wx8-v453, GHSA-jm63-cq47-j5jp | Actualización transitiva a 2.3.0 | Corregido |
| `source-map-js` | 1.2.1 | Alta (8.7) | GHSA-68fv-2mgg-jv7q | Actualización a 1.2.2 | Corregido |
| `systeminformation` | 5.33.13 | Alta (7.8) | GHSA-3f7j-7jwc-fxfj | Actualización a 5.33.16 | Corregido |
| `fast-uri` | 3.1.8 | Media (3.7–6.1) | GHSA-333x-w4r6-6crp, GHSA-w74x-v6f9-j3xg | Actualización a 3.1.9 | Corregido |
| `qs` | 6.16.0 | Media (6.3) | GHSA-6pq8-jhm2-2vcw | Actualización a 6.16.1 | Corregido |
| `zod` | 4.6.5 | Alta (8.2) | GHSA-mrhx-c7xc-m3w5 | Actualización a 4.6.6 | Corregido |
| Dependencias Maven | Spring Boot 4.0.8 | — | Sin hallazgos OSV | Mantener actualizaciones con Dependabot | Sin riesgo conocido |

### Corrección aplicada

```powershell
cd bibliotech-v2fe
npm audit fix
# Actualización de Angular 22.2.0 -> 22.3.0 (router y build)
npm install
# Regeneración limpia del lockfile para que npm ci funcione en CI/Docker
Remove-Item node_modules -Recurse -Force
Remove-Item package-lock.json
npm install
npm audit
```

Resultado final:

```text
found 0 vulnerabilities
```

OSV-Scanner final:

```text
No issues found
```

Evidencias:

- Antes: [`docs/evidencias/osv-results.txt`](evidencias/osv-results.txt), [`docs/evidencias/npm-audit.json`](evidencias/npm-audit.json)
- Después: [`docs/evidencias/osv-results-after.txt`](evidencias/osv-results-after.txt), [`docs/evidencias/npm-audit-after.json`](evidencias/npm-audit-after.json)

## 3. Gestión de secretos

| Control | Implementación |
|---|---|
| `.env` y `.env.prod` | En `.gitignore`; solo se versionan `.env.example` y `.env.prod.example` |
| GitHub Actions | Secretos en **Settings -> Secrets**; nunca en YAML |
| Render | Variables de entorno del servicio; la base se inyecta con `fromDatabase` |
| VPS | `.env.prod` con `chmod 600`; el workflow no imprime su contenido |
| GHCR | Token de solo lectura `read:packages` para el servidor |
| Backend | `application-prod.properties` sin credenciales; todo por `${DB_*}` |
| Repositorio | Sin contraseñas, tokens ni URLs privadas; Dependabot y Secret Scanning activos |

Variables sensibles esperadas: `POSTGRES_PASSWORD`, `DB_PASSWORD`, `SONAR_TOKEN`, `RENDER_DEPLOY_HOOK_*`, `VPS_SSH_KEY`, `NVD_API_KEY`. Ninguna se versiona.

## 4. Escaneo en el pipeline

`security.yml` se ejecuta los lunes y ante cambios en dependencias:

1. Instala OSV-Scanner y escanea el repositorio completo.
2. Ejecuta `npm audit` con salida JSON.
3. Ejecuta OWASP Dependency-Check con `NVD_API_KEY` (si está configurado).
4. Construye y escanea con Trivy; publica SARIF en **Security -> Code scanning**.
5. Publica los reportes como artefactos por 30 días.

El job no bloquea el despliegue por vulnerabilities con corrección no disponible (`ignore-unfixed`), pero los hallazgos quedan visibles y Dependabot abre PRs de actualización. Para un entorno real se recomienda:

- Convertir a bloqueante cualquier hallazgo `CRITICAL` con corrección disponible.
- Fijar imágenes base por digest (`postgres:17-alpine@sha256:...`).
- Ejecutar Trivy también sobre las imágenes publicadas en GHCR.
- Añadir revisión de licencias y SBOM (las imágenes ya se publican con SBOM y provenance).

## 5. Hallazgos residuales y acciones

| Hallazgo | Riesgo | Acción |
|---|---|---|
| Sin autenticación en la API | Alto en producción real | Fuera del alcance de la Unidad 2; agregar Spring Security/JWT antes de datos reales |
| `ddl-auto=update` | Cambios de esquema no auditables | Migrar a Flyway/Liquibase |
| Condición de carrera en el último ejemplar | Sobreventa | `@Version` + reintento (trabajo futuro de la Unidad 1) |
| Render free duerme el servicio | Disponibilidad | Plan pago o keep-alive; documentado |
| Backups de PostgreSQL | Pérdida de datos | Configurar snapshots/`pg_dump` programado |
| Trivy local sin DB por timeout | Cobertura de imágenes | Se ejecuta en CI con reintentos; verificar el SARIF de Actions |

## 6. Conclusión

La línea base inicial tenía **35 vulnerabilidades conocidas** en dependencias npm y **0 en el backend**. Tras aplicar las actualizaciones compatibles y regenerar el lockfile, el repositorio queda con **0 vulnerabilidades** en OSV y `npm audit`, sin romper las 23 pruebas Angular ni el build de producción. Los secretos están fuera del repositorio y el pipeline incorpora análisis continuo con OSV, OWASP, Trivy y Dependabot.
