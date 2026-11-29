## Resumen

<!-- Qué cambia y por qué. Una o dos frases. -->

## Tipo de cambio

- [ ] `feat` Nueva funcionalidad
- [ ] `fix` Corrección
- [ ] `ci` Pipeline / automatización
- [ ] `docs` Documentación
- [ ] `test` Pruebas
- [ ] `chore` Mantenimiento

## Checklist del autor

- [ ] La rama sale de `develop` y el PR apunta a `develop`.
- [ ] `.\mvnw.cmd verify` en verde (backend).
- [ ] `npm run test:coverage` y `npm run build` en verde (frontend).
- [ ] Cobertura ≥ 80 % (backend y frontend).
- [ ] `docker compose config` válido y, si aplica, `docker compose up -d --build` probado.
- [ ] No se agregaron secretos, `.env` ni credenciales.
- [ ] README/docs actualizados.
- [ ] Se adjunta evidencia (captura o log) del cambio.

## Checklist del revisor

- [ ] Entendí el cambio y su impacto en las reglas RN-01 a RN-04.
- [ ] Las pruebas cubren el camino feliz y los errores.
- [ ] No hay secretos ni URLs privadas en el diff.
- [ ] Los Dockerfile siguen siendo multi-stage y sin root.
- [ ] El pipeline de CI y el quality gate están en verde.
- [ ] Los comentarios fueron resueltos.

## Evidencia

<!-- Enlaces a la ejecución de Actions, capturas, logs, URL de Render/VPS. -->
