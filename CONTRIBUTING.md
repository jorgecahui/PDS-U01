# Guía rápida de contribución

1. Leer [`docs/politica-ramas.md`](docs/politica-ramas.md).
2. Crear la rama desde `develop`: `git switch -c feature/mi-tema`.
3. Ejecutar las pruebas locales antes de subir:

   ```powershell
   cd bibliotech_v2; .\mvnw.cmd verify
   cd ..\bibliotech-v2fe; npm run test:coverage; npm run build
   ```

4. Verificar el stack completo:

   ```powershell
   Copy-Item .env.example .env
   docker compose up -d --build
   docker compose ps
   ```

5. Abrir el Pull Request hacia `develop`, completar la plantilla y solicitar revisión a otro integrante.
6. No hacer merge sin: CI en verde, quality gate aprobado y al menos una aprobación.

## Convenciones

- Commits: `feat:`, `fix:`, `ci:`, `docs:`, `test:`, `chore:`.
- No subir `.env`, `.env.prod`, tokens ni contraseñas.
- Toda variable nueva debe documentarse en `.env.example` y en `docs/entrega.md`.
- Toda imagen o contenedor nuevo debe pasar `docker compose config` y el job `Docker · imágenes multi-stage`.
