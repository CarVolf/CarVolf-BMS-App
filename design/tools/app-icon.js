// Writes the Android launcher icon (foreground and monochrome) from design/app-icon.svg.
// Usage, from the repository root: node design/tools/app-icon.js
const fs = require('fs');
const RES = 'androidApp/src/main/res/';
const svg = fs.readFileSync('design/app-icon.svg', 'utf8');
const [circle, ...paths] = [...svg.matchAll(/<path d="([^"]+)"([^>]*)>/g)].map(m => ({
  d: m[1], fill: /fill="#([0-9A-Fa-f]{6})"/.exec(m[2])[1].toUpperCase(), evenOdd: /fill-rule="evenodd"/.test(m[2]),
}));
if (!/viewBox="0 0 1600 1600"/.test(svg)) throw new Error('Expected a 1600x1600 icon');
// The first path is the background circle: the launcher draws that itself, in launcher_background.
const background = /name="launcher_background">#([0-9A-Fa-f]{6})</.exec(fs.readFileSync(RES + 'values/colors.xml', 'utf8'))[1].toUpperCase();
if (circle.fill !== background) throw new Error(`The icon's circle is #${circle.fill}: set launcher_background in colors.xml to it`);
const write = (name, what, colour) => fs.writeFileSync(`${RES}drawable/${name}.xml`, `<?xml version="1.0" encoding="utf-8"?>
<!-- ${what}, generated from design/app-icon.svg by design/tools/app-icon.js: regenerate, never hand-edit.
     The SVG's 1600 circle maps to the 72dp the launcher shows (a 2400 viewport, offset 400), so the whole badge
     stays inside every mask. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="2400" android:viewportHeight="2400">
    <group android:translateX="400" android:translateY="400">
${paths.map(p => `        <path android:fillColor="#${colour ?? p.fill}"${p.evenOdd ? ' android:fillType="evenOdd"' : ''} android:pathData="${p.d}" />`).join('\n')}
    </group>
</vector>
`);
write('ic_launcher_foreground', 'Launcher icon foreground, on the launcher_background colour');
write('ic_launcher_monochrome', 'Launcher icon in one colour, for themed icons', 'FFFFFF');
