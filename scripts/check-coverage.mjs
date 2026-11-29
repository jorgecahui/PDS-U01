#!/usr/bin/env node
/**
 * Quality gate local y de CI.
 *
 * Uso:
 *   node scripts/check-coverage.mjs backend  bibliotech_v2/target/site/jacoco/jacoco.xml 80
 *   node scripts/check-coverage.mjs frontend bibliotech-v2fe/coverage/bibliotech-v2fe/clover.xml 80
 */
import { readFileSync } from "node:fs";

const [mode, file, rawThreshold = "80"] = process.argv.slice(2);
const threshold = Number(rawThreshold);

if (!mode || !file || Number.isNaN(threshold)) {
  console.error("Uso: node check-coverage.mjs <backend|frontend> <archivo> [umbral]");
  process.exit(2);
}

let stats;

if (mode === "backend") {
  const xml = readFileSync(file, "utf8");
  // JaCoCo escribe varios <counter>; el último es el total del bundle.
  const counters = [...xml.matchAll(/<counter\s+type="LINE"\s+missed="(\d+)"\s+covered="(\d+)"\s*\/>/g)];
  if (counters.length === 0) {
    console.error(`No se encontró el contador LINE en ${file}`);
    process.exit(2);
  }
  const [, missed, covered] = counters[counters.length - 1];
  stats = { covered: Number(covered), total: Number(covered) + Number(missed) };
} else if (mode === "frontend") {
  const contents = readFileSync(file, "utf8");
  if (file.endsWith(".xml")) {
    // Clover que genera Vitest: el primer <metrics> es el total del proyecto.
    const root = contents.match(
      /<metrics\s+statements="(\d+)"\s+coveredstatements="(\d+)"/,
    );
    if (!root) {
      console.error(`No se encontraron métricas Clover en ${file}`);
      process.exit(2);
    }
    stats = { total: Number(root[1]), covered: Number(root[2]) };
  } else {
    // Soporte para LCOV (por si se habilita el reporter lcov en el futuro).
    let covered = 0;
    let total = 0;
    for (const match of contents.matchAll(/^LF:(\d+)$/gm)) total += Number(match[1]);
    for (const match of contents.matchAll(/^LH:(\d+)$/gm)) covered += Number(match[1]);
    stats = { covered, total };
  }
} else {
  console.error(`Modo desconocido: ${mode}`);
  process.exit(2);
}

const percent = stats.total === 0 ? 0 : (stats.covered / stats.total) * 100;
const line = `Cobertura ${mode}: ${percent.toFixed(2)} % (${stats.covered}/${stats.total} líneas), mínimo ${threshold} %`;

if (percent + 1e-9 < threshold) {
  console.error(`❌ ${line}`);
  process.exit(1);
}

console.log(`✅ ${line}`);
