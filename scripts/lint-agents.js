#!/usr/bin/env node
/**
 * Lint for the `.agents/` documents — Hot/Cold pattern of the Agents Context Framework
 * (`AGENTS.md` §0.1 `[R-DOC]`). Adapted from
 * https://github.com/Kal9941/agents-context-framework/blob/main/templates/lint-agents.js
 *
 * Fails (exit 1) when:
 *  - a file that requires the marker lacks `<!-- fim-quente -->` alone on a line (or has it twice);
 *  - the hot part (above the marker) exceeds that file's KB ceiling;
 *  - any line exceeds the character ceiling (the agent's read tool works line by line);
 *  - AGENTS.md or PROJECT_CONTEXT.md lack "## Reading map" in the hot part.
 *
 * Usage: `node scripts/lint-agents.js` (called by the `pre-commit` skill and by CI). Tune the ceilings here, never bypass at commit time.
 */
const fs = require('fs');
const path = require('path');

const DIR = path.join(__dirname, '..', '.agents');
const MARKER = '<!-- fim-quente -->'; // ACF protocol token: kept verbatim so the shared skills keep working
const MAX_LINE = 5000; // characters per line, in any .agents/ file
const HOT_CEILING_KB = { 'AGENTS.md': 60, 'ROADMAP.md': 40, 'PROJECT_CONTEXT.md': 30 };
const WITHOUT_MARKER = ['LOGS.md'];
const REQUIRES_MAP = ['AGENTS.md', 'PROJECT_CONTEXT.md'];

const errors = [];
const files = fs.readdirSync(DIR).filter((f) => f.endsWith('.md')).sort();

for (const f of files) {
  const text = fs.readFileSync(path.join(DIR, f), 'utf8').replace(/\r\n/g, '\n');
  const lines = text.split('\n');
  const longest = Math.max(...lines.map((l) => l.length));

  lines.forEach((l, i) => {
    if (l.length > MAX_LINE) errors.push(`${f}:${i + 1} — line with ${l.length} characters (max ${MAX_LINE}); split it or move it to LOGS.md`);
  });

  let hotKb = null;
  if (!WITHOUT_MARKER.includes(f)) {
    const idx = lines.indexOf(MARKER);
    if (idx < 0) errors.push(`${f} — marker ${MARKER} missing (it must be alone on a line)`);
    else {
      if (lines.indexOf(MARKER, idx + 1) >= 0) errors.push(`${f} — marker ${MARKER} duplicated`);
      const hot = lines.slice(0, idx).join('\n');
      hotKb = Buffer.byteLength(hot) / 1024;
      const ceiling = HOT_CEILING_KB[f];
      if (ceiling && hotKb > ceiling) errors.push(`${f} — hot part has ${hotKb.toFixed(0)} KB (ceiling ${ceiling} KB); move a section below the marker and point to it in the map`);
      if (REQUIRES_MAP.includes(f) && !/^## Reading map/m.test(hot)) errors.push(`${f} — no "## Reading map" in the hot part`);
    }
  }

  console.log(
    `${f.padEnd(20)} total ${String((text.length / 1024).toFixed(0)).padStart(4)} KB · hot ${hotKb === null ? '  —  ' : String(hotKb.toFixed(0)).padStart(3) + ' KB'} · ${lines.length} lines · longest line ${longest}`,
  );
}

if (errors.length) {
  console.error(`\n❌ docs:lint — ${errors.length} problem(s):`);
  for (const e of errors) console.error(' - ' + e);
  process.exit(1);
}
console.log('\n✅ docs:lint OK');
