# Documentación — Unidad 2

| Documento | Para qué sirve |
|---|---|
| [`pipeline.md`](pipeline.md) | Diagrama, jobs, caché, gates y evidencia rojo-verde |
| [`politica-ramas.md`](politica-ramas.md) | Git Flow, protección de `main` y checklist de revisión |
| [`entrega.md`](entrega.md) | SemVer, GHCR, secretos, perfiles, Render/VPS y rollback |
| [`rendimiento.md`](rendimiento.md) | Plan JMeter, resultados y recomendaciones |
| [`seguridad.md`](seguridad.md) | Hallazgos OSV/npm, acciones y controles |
| [`informe.md`](informe.md) | Informe completo (fuente Markdown) |
| [`informeU02.pdf`](informeU02.pdf) | Informe final en PDF (5 páginas) |
| [`evidencias/`](evidencias/) | Logs, capturas, diagramas y reportes |
| [`../performance/bibliotech.jmx`](../performance/bibliotech.jmx) | Plan de JMeter |

## Regenerar el informe

```powershell
python docs/generar_figuras.py
python docs/generar_informe.py
```

Requiere `matplotlib`, `markdown`, `xhtml2pdf` y `pypdf` (solo para verificar páginas).
