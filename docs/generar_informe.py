#!/usr/bin/env python3
"""Genera docs/informeU02.pdf a partir de docs/informe.md (máximo 8 páginas)."""
from pathlib import Path
import re

import markdown
from xhtml2pdf import pisa

ROOT = Path(__file__).resolve().parent
SOURCE = ROOT / "informe.md"
TARGET = ROOT / "informeU02.pdf"

text = SOURCE.read_text(encoding="utf-8")
body = markdown.markdown(
    text,
    extensions=["tables", "fenced_code", "sane_lists", "toc"],
)
headings = re.findall(r"^# (.+)$", text, flags=re.MULTILINE)
toc = "".join(f"<li>{h}</li>" for h in headings)

# xhtml2pdf no resuelve rutas relativas con base_url; se convierten a file:///.
images_uri = (ROOT / "evidencias").as_uri()
body = body.replace('src="evidencias/', f'src="{images_uri}/')

html = f"""<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="utf-8">
<style>
@page {{
    size: A4;
    margin: 1.45cm 1.35cm 1.35cm 1.35cm;
}}
body {{
    font-family: Helvetica, Arial, sans-serif;
    font-size: 9.1pt;
    line-height: 1.32;
    color: #202124;
}}
.cover {{
    text-align: center;
    padding-top: 1.2cm;
}}
.cover .uni {{ font-size: 12pt; font-weight: bold; letter-spacing: .5px; }}
.cover .fac {{ font-size: 10pt; color: #5f6368; margin-top: 3px; }}
.cover .rule {{ border-top: 2px solid #1a73e8; width: 55%; margin: 18px auto; }}
.cover h1 {{ font-size: 23pt; color: #1a73e8; border: none; margin: 10px 0 4px 0; }}
.cover h2 {{ font-size: 13.5pt; color: #202124; border: none; margin: 2px 0 16px 0; }}
.cover .meta {{ font-size: 9.5pt; color: #3c4043; margin-top: 10px; }}
.cover .meta b {{ color: #202124; }}
.toc {{ margin-top: 12px; list-style: none; margin-left: 0; }}
.toc li {{ margin: 2px 0; }}
h1 {{
    font-size: 13.5pt;
    color: #1a73e8;
    border-bottom: 1.2px solid #d2e3fc;
    padding-bottom: 2px;
    margin: 12px 0 6px 0;
}}
h2 {{ font-size: 10.8pt; color: #202124; margin: 9px 0 4px 0; }}
h3 {{ font-size: 9.8pt; margin: 7px 0 3px 0; }}
p {{ margin: 4px 0; text-align: justify; }}
ul, ol {{ margin: 3px 0 4px 16px; padding: 0; }}
li {{ margin: 1px 0; }}
table {{
    width: 100%;
    border-collapse: collapse;
    margin: 5px 0 7px 0;
    font-size: 7.9pt;
}}
th {{
    background: #e8f0fe;
    color: #174ea6;
    border: 0.7px solid #9aa0a6;
    padding: 3px 3px;
    text-align: left;
}}
td {{ border: 0.7px solid #bdc1c6; padding: 2.6px 3px; vertical-align: top; }}
tr:nth-child(even) td {{ background: #f8f9fa; }}
img {{ width: 17cm; margin: 4px auto 6px auto; }}
code {{ font-family: Courier, monospace; font-size: 7.8pt; background: #f1f3f4; }}
pre {{ font-family: Courier, monospace; font-size: 7.4pt; background: #f1f3f4; padding: 5px; }}
blockquote {{ border-left: 3px solid #34a853; margin: 5px 0; padding-left: 6px; color: #3c4043; }}
.pagebreak {{ page-break-before: always; }}
.small {{ font-size: 8pt; color: #5f6368; }}
</style>
</head>
<body>
<div class="cover">
    <div class="uni">UNIVERSIDAD PERUANA UNIÓN</div>
    <div class="fac">Facultad de Ingeniería y Arquitectura · E.P. Ingeniería de Sistemas</div>
    <div class="rule"></div>
    <h1>BiblioTech</h1>
    <h2>Pipeline CI/CD y despliegue con contenedores</h2>
    <p><b>Producto académico — Unidad 2</b></p>
    <p><b>Curso:</b> Pruebas y Despliegue del Software</p>
    <p><b>Repositorio:</b> https://github.com/jorgecahui/PDS-U01</p>
    <p><b>Fecha:</b> 28 de noviembre de 2026</p>
    <div class="rule"></div>
    <p class="small">Informe técnico del pipeline, contenedores, entrega, rendimiento y seguridad.</p>
</div>
<div class="pagebreak"></div>
<h1>Contenido</h1>
<ul class="toc">{toc}</ul>
<div class="pagebreak"></div>
{body}
</body>
</html>
"""

with TARGET.open("wb") as pdf:
    status = pisa.CreatePDF(html, dest=pdf, encoding="utf-8")

if status.err:
    raise SystemExit(f"Errores al generar el PDF: {status.err}")

print(f"PDF generado: {TARGET}")
