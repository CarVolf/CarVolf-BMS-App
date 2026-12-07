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
