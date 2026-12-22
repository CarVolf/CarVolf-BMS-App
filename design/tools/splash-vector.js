// Writes SplashVector.kt (the launch intro's artwork) from design/splash-screen.svg.
// Usage, from the repository root: node design/tools/splash-vector.js
const fs = require('fs');
const OUT = 'composeApp/src/commonMain/kotlin/com/carvolf/carvolfbms/app/ghostm/tokens/SplashVector.kt';
const svg = fs.readFileSync('design/splash-screen.svg', 'utf8');
const paths = [...svg.matchAll(/<path d="([^"]+)"([^>]*)>/g)].map(m => ({
  d: m[1], fill: /fill="#([0-9A-Fa-f]{6})"/.exec(m[2])[1].toUpperCase(), evenOdd: /fill-rule="evenodd"/.test(m[2]),
}));
// The parts that move together, as path positions in the SVG. The V is a tick: its short left arm, then its right one.
const parts = {
  tickDown: [8], tickUp: [4], left: [0, 1, 2, 3], right: [5, 6, 7],
  underline: range(9, 18), credit: range(19, 32),
};
function range(first, last) { return Array.from({ length: last - first + 1 }, (_, i) => first + i); }
if (paths.length !== 33) throw new Error(`Expected 33 paths, found ${paths.length}: check the parts table`);
const line = p => `        SplashPath("${p.d}", Color(0xFF${p.fill})${p.evenOdd ? ', evenOdd = true' : ''}),\n`;
const body = Object.entries(parts).map(([name, positions]) => `    val ${name} = listOf(\n${positions.map(i => line(paths[i])).join('')}    )\n`).join('');
fs.writeFileSync(OUT, `package com.carvolf.carvolfbms.app.ghostm.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.PathParser

/*
 * The launch intro's artwork, generated from design/splash-screen.svg (432x920) by design/tools/splash-vector.js.
 * Regenerate rather than hand-edit. Colours are fixed: the splash is white in light and dark mode.
 */

/** Behind the intro. The Android system splash uses the same white (values/colors.xml, splash_background). */
val SPLASH_BACKGROUND = Color(0xFFFFFFFF)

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
