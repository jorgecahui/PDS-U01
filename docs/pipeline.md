# Pipeline CI/CD de BiblioTech

## 1. Diagrama del pipeline

```mermaid
flowchart LR
    A[Commit en feature/*] --> B[Pull Request a develop]
    B --> C[GitHub Actions · CI]
    C --> C1[Backend<br/>mvn verify<br/>JUnit + Mockito + IT]
    C --> C2[Frontend<br/>ng test + build]
    C1 --> D[Quality gate<br/>JaCoCo >= 80 %<br/>Vitest >= 80 %]
    C2 --> D
    D --> E[SonarCloud<br/>quality gate]
    D --> F[Docker build<br/>multi-stage]
    E --> G[Merge a develop]
    F --> G
    G --> H[Release v1.0.0]
    H --> I[CD · GitHub Actions]
    I --> J[Publicar imágenes<br/>GHCR: v1.0.0, 1.0, latest, sha]
    J --> K[Render<br/>HTTPS automático]
    J --> L[VPS + Caddy<br/>blue-green]
    K --> M[URL pública]
    L --> M
    M --> N[Smoke test<br/>/actuator/health y /api/libros]
```

## 2. Disparadores y jobs

| Workflow | Disparador | Jobs | Resultado |
|---|---|---|---|
| `ci.yml` | push a `main`, `develop`, `feature/**`; PR a `main`/`develop` | `backend`, `frontend`, `quality`, `sonar` (opcional), `docker` | Compila, prueba, mide cobertura, analiza y valida imágenes |
| `cd.yml` | push a `main`, tag `v*.*.*`, manual | `ci`, `publish`, `deploy-render` o `deploy-vps`, `summary` | Publica imágenes y despliega |
| `security.yml` | lunes 06:00 UTC, manual, cambios en dependencias/Dockerfile | `dependencies`, `images` | OSV, npm audit, OWASP Dependency-Check y Trivy |
| `e2e.yml` | lunes 07:00 UTC, manual | `cypress` | Levanta Compose y ejecuta los 5 flujos Cypress |

### Jobs de `ci.yml`

| Job | Herramienta | Qué valida | Caché |
|---|---|---|---|
| `backend` | Maven Wrapper + JUnit 5 + JaCoCo | 49 pruebas de la Unidad 1, cobertura ≥ 80 % | `~/.m2` por hash de `pom.xml` |
| `frontend` | Node 22 + Angular 22 + Vitest | 23 pruebas, build de producción | `~/.npm` por `package-lock.json` |
| `quality` | `scripts/check-coverage.mjs` | Parsea `jacoco.xml` y `clover.xml`; falla si < 80 % | — |
| `sonar` | SonarCloud | Análisis estático y quality gate (si `SONAR_ENABLED=true`) | `~/.m2` |
| `docker` | Buildx | Construye ambos Dockerfile multi-stage y valida Compose | `type=gha` por scope |

### Jobs de `cd.yml`

1. **`ci`**: reutiliza el workflow de CI (`workflow_call`) para no desplegar código no probado.
2. **`publish`**: login en GHCR, etiquetas SemVer + SHA, buildx `linux/amd64`, SBOM y provenance.
3. **`deploy-render`** (por defecto): dispara los deploy hooks y espera las URL públicas con HTTPS.
4. **`deploy-vps`** (si `DEPLOY_TARGET=vps`): SSH al servidor, `scripts/deploy.sh` y blue-green con rollback automático.

## 3. Caché y tiempos

| Caché | Clave | Efecto |
|---|---|---|
| Maven | `hashFiles('bibliotech_v2/pom.xml')` | Evita descargar el repositorio Maven en cada corrida |
| npm | `hashFiles('bibliotech-v2fe/package-lock.json')` | Reutiliza `~/.npm` |
| Docker buildx | `scope=backend` / `scope=frontend` en GitHub Actions | Reutiliza capas de compilación |
| Dockerfile Maven | `--mount=type=cache,target=/root/.m2` | Acelera builds locales y de CI |

## 4. Quality gates

| Gate | Umbral | Dónde falla |
|---|---|---|
| Cobertura backend (líneas) | ≥ 80 % | `jacoco:check` en `mvn verify` y job `quality` |
| Cobertura frontend (líneas) | ≥ 80 % | job `quality` sobre `clover.xml` |
| SonarCloud | Quality gate del proyecto | job `sonar` con `sonar.qualitygate.wait=true` |
| Imágenes | Build exitoso + Compose válido | job `docker` |
| Despliegue | `/actuator/health` UP y proxy `/api` | jobs `deploy-*` |

Resultados locales de la última ejecución:

- Backend: **156/180 líneas, 86.67 %** (mínimo 80 %).
- Frontend: **164/175 líneas, 93.71 %** (mínimo 80 %).
- Evidencia: `docs/evidencias/` y `bibliotech_v2/target/site/jacoco/index.html`.

## 5. Evidencia de una ejecución fallida y su corrección

Se agregó temporalmente `FalloControladoTest` con una expectativa incorrecta (`NO DISPONIBLE` para un libro con 2 ejemplares). El pipeline falló en el job `backend`, como se esperaba:

```text
[ERROR] FalloControladoTest.unLibroConEjemplaresDebeEstarNoDisponible:17
expected: <NO DISPONIBLE> but was: <DISPONIBLE>
[INFO] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
[ERROR] BUILD FAILURE
```

- **Causa**: la prueba contradecía la regla implementada en `Libro.getEstado()` (con ejemplares > 0 el estado es `DISPONIBLE`).
- **Corrección**: se eliminó la prueba incorrecta y se ejecutó de nuevo la suite; el job volvió a verde.
- **Evidencia**: `docs/evidencias/fallo-controlado.txt` (rojo) y `docs/evidencias/correccion-verde.txt` (verde).

En GitHub Actions, las capturas de la ejecución roja y verde se toman de la pestaña **Actions → CI**. Los logs locales permiten reproducir exactamente el mismo resultado.

## 6. Cómo reproducir el pipeline en local

```powershell
# Backend (equivale al job backend + quality)
cd bibliotech_v2
.\mvnw.cmd verify

# Frontend (equivale al job frontend + quality)
cd ..\bibliotech-v2fe
npm ci
npm run test:coverage
npm run build -- --configuration production

# Gate de cobertura
cd ..
node scripts/check-coverage.mjs backend bibliotech_v2/target/site/jacoco/jacoco.xml 80
node scripts/check-coverage.mjs frontend bibliotech-v2fe/coverage/bibliotech-v2fe/clover.xml 80

# Contenedores (equivale al job docker)
docker compose config --quiet
docker compose up -d --build
docker compose ps
```
