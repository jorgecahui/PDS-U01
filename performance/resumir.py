#!/usr/bin/env python3
"""Genera una tabla Markdown a partir del statistics.json del reporte HTML de JMeter."""
import json
import sys
from pathlib import Path

source = Path(sys.argv[1] if len(sys.argv) > 1 else "performance/reporte/statistics.json")
destination = Path(sys.argv[2] if len(sys.argv) > 2 else "performance/resumen-tabla.md")
data = json.loads(source.read_text(encoding="utf-8"))

order = {
    "GET /api/libros": 1,
    "POST /api/prestamos": 2,
    "PUT /api/prestamos/{id}/devolucion": 3,
    "POST /api/estudiantes": 4,
    "POST /api/libros": 5,
    "Total": 6,
}
rows = sorted(data.items(), key=lambda item: order.get(item[0], 99))

lines = [
    "| Transacción | Muestras | Errores | Avg (ms) | Mediana (ms) | p90 (ms) | p95 (ms) | p99 (ms) | Máx (ms) | Throughput (req/s) |",
    "|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|",
]
for name, row in rows:
    lines.append(
        f"| {name} | {row['sampleCount']} | {row['errorCount']} ({row['errorPct']:.2f} %) | "
        f"{row['meanResTime']:.1f} | {row['medianResTime']:.1f} | {row['pct1ResTime']:.1f} | "
        f"{row['pct2ResTime']:.1f} | {row['pct3ResTime']:.1f} | {row['maxResTime']:.0f} | "
        f"{row['throughput']:.2f} |"
    )

text = "\n".join(lines) + "\n"
destination.write_text(text, encoding="utf-8")
print(f"Escrito {destination}")
