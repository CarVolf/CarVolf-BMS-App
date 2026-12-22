# Regenerating design/specs from the .fig

Needs Node 24+ (built-in zstd). From this folder:

```bash
unzip -o -p "../../../CarVolf BMS Design System.fig" canvas.fig > /tmp/canvas.fig
node --max-old-space-size=12000 fig-decode.js /tmp/canvas.fig /tmp/fig-nodes.json
node --max-old-space-size=12000 fig-specs.js /tmp/fig-nodes.json ../specs
```

`fig-decode.js` is a minimal fig-kiwi decoder (schema + node changes, geometry blobs dropped).
`fig-specs.js` walks page "CRM Reference" → sections "NN — … (Mobile)" → phone frames, expands component
instances with their overrides and component properties, and writes one outline per screen.

# Regenerating the launch intro's artwork

From the repository root, after changing `design/splash-screen.svg`:

```bash
node design/tools/splash-vector.js
```

It writes `SplashVector.kt`. If the SVG's paths change, update the parts table in the script. The motion is in
`SplashIntro.kt`. `design/splash-animated.json` is the earlier intro, with the car, and no longer matches.

# Regenerating the app icon

From the repository root, after changing `design/app-icon.svg`:

```bash
node design/tools/app-icon.js
```

It writes `ic_launcher_foreground.xml` and `ic_launcher_monochrome.xml`. The first path in the SVG is the background
circle; its colour must match `launcher_background` in `values/colors.xml`.
