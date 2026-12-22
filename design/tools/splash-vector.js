// Writes SplashVector.kt (the launch intro's artwork) from design/splash-screen.svg.
// Usage, from the repository root: node design/tools/splash-vector.js
const fs = require('fs');
const OUT = 'composeApp/src/commonMain/kotlin/com/carvolf/carvolfbms/app/ghostm/tokens/SplashVector.kt';
const svg = fs.readFileSync('design/splash-screen.svg', 'utf8');
const paths = [...svg.matchAll(/<path d="([^"]+)"([^>]*)>/g)].map(m => ({
  d: m[1], fill: /fill="#([0-9A-Fa-f]{6})"/.exec(m[2])[1].toUpperCase(), evenOdd: /fill-rule="evenodd"/.test(m[2]),
}));
// The parts that move together, as path positions in the SVG (first, last).
const parts = {
  wolf: [0, 3], eye: [4, 4], letterC: [5, 6], letterA: [7, 7], letterR: [8, 8], vRight: [9, 9], letterO: [10, 10],
  letterL: [11, 11], letterF: [12, 12], vLeft: [13, 13], underline: [14, 23], credit: [24, 37],
};
if (paths.length !== 38) throw new Error(`Expected 38 paths, found ${paths.length}: check the parts table`);
const line = p => `        SplashPath("${p.d}", Color(0xFF${p.fill})${p.evenOdd ? ', evenOdd = true' : ''}),\n`;
const body = Object.entries(parts).map(([name, [a, b]]) => `    val ${name} = listOf(\n${paths.slice(a, b + 1).map(line).join('')}    )\n`).join('');
fs.writeFileSync(OUT, `package com.carvolf.carvolfbms.app.ghostm.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.PathParser

/*
 * The launch intro's artwork, generated from design/splash-screen.svg (1600x3523) by design/tools/splash-vector.js.
 * Regenerate rather than hand-edit. Colours are fixed: the splash is black in light and dark mode.
 */

/** Behind the intro. The Android system splash uses the same black (values/colors.xml, splash_background). */
val SPLASH_BACKGROUND = Color(0xFF000000)

/** One filled outline, in the SVG's coordinates. */
class SplashPath(d: String, val color: Color, evenOdd: Boolean = false) {
    val path: Path = PathParser().parsePathString(d).toPath().apply {
        fillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero
    }
}

/** The artwork, split into the parts that move together. Create it once and remember it: it parses every path. */
class SplashArt {
${body}}
`);
