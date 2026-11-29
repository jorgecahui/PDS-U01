# Evidencias de la Unidad 2

Todos los archivos fueron generados en la estación local (Windows 11, Docker Desktop, Java 21, Node 22) durante el desarrollo. Las capturas de GitHub Actions, Render, SonarCloud y del VPS deben agregarse después de publicar el repositorio y configurar los secretos.

## Archivos incluidos

| Archivo | Qué demuestra |
|---|---|
| `git-flow.txt` | Historial de ramas, merges y tags |
| `backend-verify-final.txt` | `mvn verify` final: 49 pruebas y JaCoCo check |
| `frontend-test-final.txt` | 23 pruebas Angular y cobertura |
| `frontend-build-final.txt` | Build de producción de Angular |
| `docker-compose-build.txt` | `docker compose up -d --build` construye backend y frontend |
| `docker-compose-rebuild.txt` | Rebuild posterior a la actualización de dependencias |
| `docker-build-final.txt` | Rebuild final del backend con versión 1.0.0 |
| `docker-compose-ps.txt` | Los tres contenedores activos y healthy |
| `smoke-local.txt` | Health del backend, health del frontend y proxy `/api` |
| `cypress-compose.txt` | 5/5 flujos Cypress contra el stack en contenedores |
| `fallo-controlado.txt` | Ejecución roja intencional del job backend |
| `correccion-verde.txt` | Ejecución verde después de retirar la prueba incorrecta |
| `osv-results.txt` | Línea base: 35 vulnerabilidades npm |
| `osv-results-after.txt` | Resultado final: sin hallazgos |
| `npm-audit.json` | Auditoría npm inicial (11 vulnerabilidades) |
| `npm-audit-after.json` | Auditoría npm final (0 vulnerabilidades) |
| `jmeter-validacion.txt` | Validación del plan con 5 usuarios y 0 errores |
| `jmeter-ejecucion.txt` | Corrida oficial: 3663 muestras, 0 errores |
| `jmeter-reporte.zip` | Reporte HTML de JMeter |
| `diagrama-pipeline.png` | Diagrama del pipeline para el informe |
| `diagrama-arquitectura.png` | Diagrama de contenedores para el informe |

## Capturas pendientes (agregar al publicar)

| Archivo sugerido | Dónde tomarla |
|---|---|
| `actions-ci-verde.png` | GitHub → Actions → CI (run exitoso) |
| `actions-ci-rojo.png` | GitHub → Actions → CI (fallo controlado) |
| `actions-cd.png` | GitHub → Actions → CD (publicación + deploy) |
| `ghcr-imagenes.png` | GitHub → Packages (backend y frontend con tags) |
| `sonar-quality-gate.png` | SonarCloud → Quality Gate |
| `render-servicios.png` | Render → Dashboard (servicios y URL HTTPS) |
| `url-publica.png` | Navegador en la URL de producción |
| `docker-compose-ps.png` | Terminal con `docker compose ps` |

## Cómo regenerar

```powershell
# Stack y smoke test
docker compose up -d --build
docker compose ps | Tee-Object docs\evidencias\docker-compose-ps.txt
curl.exe -sS http://localhost:8080/actuator/health
curl.exe -sS http://localhost:4200/healthz
curl.exe -sS http://localhost:4200/api/libros

# Cypress
cd bibliotech-v2fe
npx cypress run | Tee-Object ..\docs\evidencias\cypress-compose.txt

# Seguridad
osv-scanner scan source --recursive --format=table --output-file=docs\evidencias\osv-results-after.txt .
cd bibliotech-v2fe; npm audit --json > ..\docs\evidencias\npm-audit-after.json

# Rendimiento
jmeter -n -t performance\bibliotech.jmx -l performance\resultados.jtl -e -o performance\reporte `
  -Jusers=20 -Jramp=10 -Jduration=60 -Jstudents=100
python performance\resumir.py
```
