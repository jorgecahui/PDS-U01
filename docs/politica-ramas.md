# Política de ramas, pull requests y revisión

## 1. Modelo Git Flow adaptado

| Rama | Propósito | Vida | Protegida |
|---|---|---|---|
| `main` | Código desplegado en producción | Permanente | Sí |
| `develop` | Integración continua de la siguiente versión | Permanente | Sí |
| `feature/<tema>` | Una funcionalidad o corrección pequeña | Hasta el merge | No |
| `release/vX.Y.Z` | Estabilización y documentación de una versión | Hasta el tag | Sí |
| `hotfix/<tema>` | Corrección urgente sobre `main` | Hasta el merge | No |

```text
main ───●────────────●────────────●──────────►  (tags v1.0.0)
         \          / \          /
develop   ●──●──●──●───●──●──●──●────────────►
             \    /       \    /
feature/...   ●──●         ●──●
```

### Nombres y commits

- Ramas: `feature/ci-pipeline`, `feature/contenedores`, `feature/cd-render`, `hotfix/healthcheck`.
- Commits: Conventional Commits (`feat:`, `fix:`, `ci:`, `docs:`, `test:`, `chore:`).
- Un PR debe tener una sola intención y un tamaño revisable (idealmente < 400 líneas).

## 2. Reglas de protección configuradas

En **Settings → Branches → Branch protection rules** para `main` y `develop`:

1. **Require a pull request before merging**.
2. **Require approvals: 1** (otro integrante del equipo).
3. **Dismiss stale approvals** cuando se agregan commits nuevos.
4. **Require status checks to pass**: `Backend · Maven verify`, `Frontend · Angular test + build`, `Quality gate · cobertura >= 80 %`.
5. **Require conversation resolution before merging**.
6. **Do not allow bypassing the above settings** (ni administradores).
7. **Restrict force pushes** y **prohibir eliminación** de la rama.
8. Para `main`, exigir además que el PR venga de `develop` o `release/*` (se revisa en el checklist).

### Estrategia de merge

- Features → `develop`: **Squash and merge** (historial limpio, un commit por PR).
- `release/*` → `main`: **Merge commit** (conserva el punto de release).
- `main` → `develop` después del release: merge normal para sincronizar.
- Tags anotados: `git tag -a v1.0.0 -m "BiblioTech 1.0.0"`.

## 3. Flujo de trabajo de un integrante

```bash
git switch develop
git pull --ff-only
git switch -c feature/nombre-corto
# ... cambios ...
git add <archivos>
git commit -m "feat: descripción breve"
git push -u origin feature/nombre-corto
# Abrir Pull Request hacia develop en GitHub
```

Después de la aprobación y los checks en verde:

```bash
git switch develop
git pull --ff-only
git branch -d feature/nombre-corto
```

Para una versión:

```bash
git switch -c release/v1.0.0 develop
# actualizar versión, informe y evidencias
git commit -m "chore(release): v1.0.0"
# PR release/v1.0.0 -> main, aprobación y checks
git switch main && git pull --ff-only
git tag -a v1.0.0 -m "BiblioTech 1.0.0"
git push origin v1.0.0
```

## 4. Criterios de revisión (checklist del revisor)

El PR usa `.github/PULL_REQUEST_TEMPLATE.md`. El revisor comenta, como mínimo:

- ¿El cambio respeta las reglas RN-01 a RN-04 y no rompe contratos de la API?
- ¿Se agregaron o actualizaron pruebas? ¿La cobertura se mantiene ≥ 80 %?
- ¿Hay secretos, contraseñas o URLs privadas en el diff?
- ¿Los Dockerfile mantienen multi-stage y usuario no root?
- ¿El pipeline de CI quedó en verde? ¿Se adjuntó evidencia de la ejecución?
- ¿La documentación (`README`, `docs/`) quedó actualizada?

Ejemplos de comentarios útiles:

> `PrestamoService`: el nuevo camino de error no tiene prueba. Agregar un caso en `CaminoBasicoTest` que cubra `libro no existe` antes de aprobar.

> `docker-compose.yml`: la contraseña está en texto plano. Mover a `.env` y dejar solo `${POSTGRES_PASSWORD}`; `.env.example` debe tener un placeholder.

> `ci.yml`: falta `cache: npm`; el job tarda 3 min de más. Usar `cache-dependency-path: bibliotech-v2fe/package-lock.json`.

## 5. Evidencia del flujo

El docente puede verificarlo con:

```bash
git log --graph --oneline --all --decorate
git branch -a
git tag -n
```

La salida de este repositorio se guarda en `docs/evidencias/git-flow.txt`.
