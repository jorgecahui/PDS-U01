#!/usr/bin/env python3
"""Genera las figuras del informe (pipeline y arquitectura) sin dependencias externas de red."""
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import FancyBboxPatch, FancyArrowPatch

OUT = Path(__file__).resolve().parent / "evidencias"
OUT.mkdir(exist_ok=True)


def box(ax, x, y, w, h, text, color="#e8f0fe", edge="#1a73e8", fontsize=9):
    patch = FancyBboxPatch(
        (x, y), w, h,
        boxstyle="round,pad=0.02,rounding_size=0.08",
        linewidth=1.4, edgecolor=edge, facecolor=color,
    )
    ax.add_patch(patch)
    ax.text(x + w / 2, y + h / 2, text, ha="center", va="center", fontsize=fontsize, color="#202124")


def arrow(ax, x1, y1, x2, y2, color="#5f6368"):
    ax.add_patch(FancyArrowPatch((x1, y1), (x2, y2), arrowstyle="-|>", mutation_scale=12,
                                 linewidth=1.4, color=color))


def pipeline():
    fig, ax = plt.subplots(figsize=(13, 3.2))
    ax.set_xlim(0, 13)
    ax.set_ylim(0, 3)
    ax.axis("off")

    box(ax, 0.15, 1.0, 1.75, 1.0, "Commit\nfeature/*", "#fce8e6", "#d93025")
    box(ax, 2.25, 1.0, 1.75, 1.0, "Pull Request\na develop", "#fef7e0", "#f9ab00")
    box(ax, 4.35, 1.55, 2.3, 0.95, "CI\nMaven · Angular · Quality", "#e8f0fe", "#1a73e8")
    box(ax, 4.35, 0.25, 2.3, 0.95, "SonarCloud + Docker\nmulti-stage", "#e6f4ea", "#188038")
    box(ax, 7.05, 1.0, 1.9, 1.0, "GHCR\nv1.0.0 · 1.0 · sha", "#f3e8fd", "#9334e6")
    box(ax, 9.35, 1.55, 1.55, 0.95, "CD\nworkflow", "#e8f0fe", "#1a73e8")
    box(ax, 9.35, 0.25, 1.55, 0.95, "Render / VPS\nHTTPS", "#e6f4ea", "#188038")
    box(ax, 11.35, 1.0, 1.45, 1.0, "URL pública\n+ smoke test", "#fce8e6", "#d93025")

    arrow(ax, 1.9, 1.5, 2.25, 1.5)
    arrow(ax, 4.0, 1.5, 4.35, 2.0)
    arrow(ax, 4.0, 1.5, 4.35, 0.75)
    arrow(ax, 6.65, 1.5, 7.05, 1.5)
    arrow(ax, 8.95, 1.5, 9.35, 2.0)
    arrow(ax, 8.95, 1.5, 9.35, 0.75)
    arrow(ax, 10.9, 1.5, 11.35, 1.5)

    ax.text(6.5, 0.05, "Cada etapa es un job de GitHub Actions; si un gate falla, el pipeline se detiene.",
            ha="center", fontsize=8.5, color="#5f6368")
    fig.tight_layout()
    fig.savefig(OUT / "diagrama-pipeline.png", dpi=180, bbox_inches="tight", facecolor="white")
    plt.close(fig)


def architecture():
    fig, ax = plt.subplots(figsize=(11, 4.6))
    ax.set_xlim(0, 11)
    ax.set_ylim(0, 4.6)
    ax.axis("off")

    box(ax, 0.2, 1.75, 1.45, 0.9, "Navegador\nHTTPS", "#fce8e6", "#d93025")
    box(ax, 2.1, 1.75, 1.6, 0.9, "Caddy\nTLS + proxy", "#e6f4ea", "#188038")
    box(ax, 4.15, 2.85, 1.75, 0.9, "Frontend\nNginx :8080", "#e8f0fe", "#1a73e8")
    box(ax, 4.15, 1.55, 1.75, 0.9, "Backend\nSpring :8080", "#e8f0fe", "#1a73e8")
    box(ax, 4.15, 0.25, 1.75, 0.9, "Blue / Green\nbackend-*", "#f3e8fd", "#9334e6")
    box(ax, 6.45, 1.55, 1.55, 0.9, "PostgreSQL 17\nvolumen", "#fef7e0", "#f9ab00")
    box(ax, 8.45, 2.85, 2.2, 0.9, "GHCR\nbackend + frontend", "#f3e8fd", "#9334e6")
    box(ax, 8.45, 1.55, 2.2, 0.9, "GitHub Actions\nCI / CD", "#e8f0fe", "#1a73e8")
    box(ax, 8.45, 0.25, 2.2, 0.9, "Render HTTPS\n*.onrender.com", "#e6f4ea", "#188038")

    arrow(ax, 1.65, 2.2, 2.1, 2.2)
    arrow(ax, 3.7, 2.35, 4.15, 3.15)
    arrow(ax, 3.7, 2.2, 4.15, 2.0)
    arrow(ax, 3.7, 1.95, 4.15, 0.8)
    arrow(ax, 5.9, 2.0, 6.45, 2.0)
    arrow(ax, 6.0, 0.7, 6.45, 1.55)
    arrow(ax, 9.55, 2.45, 9.55, 2.85)
    arrow(ax, 8.45, 2.0, 6.45, 2.0)
    arrow(ax, 9.55, 1.55, 9.55, 1.15)

    ax.text(5.5, 4.25, "BiblioTech: del navegador al contenedor", ha="center", fontsize=13, weight="bold", color="#202124")
    fig.tight_layout()
    fig.savefig(OUT / "diagrama-arquitectura.png", dpi=180, bbox_inches="tight", facecolor="white")
    plt.close(fig)


pipeline()
architecture()
print("Figuras generadas en", OUT)
