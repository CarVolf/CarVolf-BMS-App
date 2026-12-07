// Expanded per-screen specs for CRM Reference mobile sections. Usage: node spec.js full.json outDir
const fs = require('fs'), path = require('path');
const n = JSON.parse(fs.readFileSync(process.argv[2]));
const out = process.argv[3]; fs.mkdirSync(out, { recursive: true });
const byId = {}, kids = {};
n.forEach(x => { byId[x.id] = x; (kids[x.parent] = kids[x.parent] || []).push(x); });
const cmp = (a, b) => ((a.pos || '') < (b.pos || '') ? -1 : (a.pos || '') > (b.pos || '') ? 1 : 0);
for (const k in kids) kids[k].sort(cmp);
const gid = g => g ? `${g.sessionID}:${g.localID}` : null;
const hex = c => '#' + [c.r, c.g, c.b].map(v => Math.round(v * 255).toString(16).padStart(2, '0')) .join('') + (c.a < 1 ? '@' + c.a.toFixed(2) : '');
const paint = p => !p || p.visible === false ? null : p.type === 'SOLID' ? hex(p.color) + (p.opacity != null && p.opacity < 1 ? '*' + p.opacity.toFixed(2) : '') : p.type === 'IMAGE' ? 'IMG' : p.type.replace('GRADIENT_', 'G_') + (p.stops ? '(' + p.stops.map(s => hex(s.color)).join(',') + ')' : '');
const usage = {};
function radius(x) {
  if (x.cornerRadius) return x.cornerRadius;
  const r = [x.rectangleTopLeftCornerRadius, x.rectangleTopRightCornerRadius, x.rectangleBottomRightCornerRadius, x.rectangleBottomLeftCornerRadius];
  if (r.some(v => v)) return r.every(v => v === r[0]) ? r[0] : r.join('/');
}
function line(x, d, o) {
  const t = x.transform || {}; const p = [];
  const vis = o.visible ?? x.visible;
  if (vis === false) return null;
  const size = o.size || x.size;
  p.push(x.type === 'INSTANCE' ? 'INST' : x.type, JSON.stringify(x.name), `${Math.round(t.m02 || 0)},${Math.round(t.m12 || 0)} ${Math.round(size?.x)}x${Math.round(size?.y)}`);
  const f = ((o.fillPaints || x.fillPaints) || []).map(paint).filter(Boolean); if (f.length) p.push('fill=' + f.join('+'));
  const s = ((o.strokePaints || x.strokePaints) || []).map(paint).filter(Boolean); if (s.length && x.strokeWeight) p.push('stroke=' + s.join('+') + '/' + x.strokeWeight);
  const r = radius(x); if (r) p.push('r=' + r);
  if (x.stackMode && x.stackMode !== 'NONE') p.push(`AL:${x.stackMode[0]} gap=${x.stackSpacing || 0} pad=${x.stackVerticalPadding ?? 0},${x.stackPaddingRight ?? x.stackHorizontalPadding ?? 0},${x.stackPaddingBottom ?? x.stackVerticalPadding ?? 0},${x.stackHorizontalPadding ?? 0}` + (x.stackPrimaryAlignItems ? ' main=' + x.stackPrimaryAlignItems : '') + (x.stackCounterAlignItems ? ' cross=' + x.stackCounterAlignItems : ''));
  if (x.stackChildPrimaryGrow) p.push('grow');
  if (x.stackChildAlignSelf === 'STRETCH') p.push('stretch');
  if (x.effects?.length) p.push('fx=' + x.effects.filter(e => e.visible !== false).map(e => e.type + (e.radius ? '/' + e.radius : '') + (e.offset ? `(${e.offset.x},${e.offset.y})` : '') + (e.color ? hex(e.color) : '')).join(','));
  const op = o.opacity ?? x.opacity; if (op != null && op < 1) p.push('op=' + op.toFixed(2));
  if (x.type === 'TEXT') {
    const fn = o.fontName || x.fontName;
    p.push(`font=${fn?.family}/${fn?.style}/${o.fontSize || x.fontSize}`);
    if (x.letterSpacing?.value) p.push('ls=' + x.letterSpacing.value + x.letterSpacing.units[0]);
    if (x.lineHeight && x.lineHeight.units !== 'PERCENT') p.push('lh=' + x.lineHeight.value + x.lineHeight.units[0]);
    if (x.textAlignHorizontal && x.textAlignHorizontal !== 'LEFT') p.push('align=' + x.textAlignHorizontal);
    p.push('T=' + JSON.stringify(o.text ?? x.text ?? ''));
  }
  return '  '.repeat(d) + p.join(' ');
}
// overrides: map key = guid path string (relative to instance) -> override props
function collectOv(inst, prefix, map) {
  for (const ov of inst.symbolData?.symbolOverrides || []) {
    const key = prefix.concat(ov.guidPath.guids.map(gid)).join('/');
    const m = map[key] = Object.assign({}, map[key] || {}); // outer overrides (already present) win
    if (ov.textData && m.text === undefined) m.text = ov.textData.characters;
    for (const k of ['parameterConsumptionMap', 'visible', 'fillPaints', 'strokePaints', 'opacity', 'fontSize', 'fontName', 'size']) if (ov[k] !== undefined && m[k] === undefined) m[k] = ov[k];
    if (ov.overriddenSymbolID && !m.swap) m.swap = gid(ov.overriddenSymbolID);
    if (ov.componentPropAssignments) m.props = ov.componentPropAssignments.concat(m.props || []);
  }
  return map;
}
function propVal(a) { const v = a.value || a.varValue?.value || {}; return v.textValue ? { text: v.textValue.characters } : v.boolValue !== undefined ? { visible: v.boolValue } : v.guidValue ? { swap: gid(v.guidValue) } : {}; }
function walk(x, d, ctx, lines) {
  // ctx: {path:[], ov:{}, props:{}}
  const myKey = gid(x.overrideKey) || x.id;
  const pathArr = ctx.path.concat(myKey);
  const o = Object.assign({}, ctx.ov[pathArr.join('/')] || ctx.ov[ctx.path.concat(x.id).join('/')] || {});
  // component property refs
  const refs = (x.componentPropRefs || []).concat(((o.parameterConsumptionMap || x.parameterConsumptionMap)?.entries || []).filter(e => e.variableData?.value?.propRefValue).map(e => ({ defID: e.variableData.value.propRefValue.defId, componentPropNodeField: e.variableField === 'TEXT_DATA' || e.variableField === 'TEXT' ? 'TEXT_DATA' : e.variableField })));
  for (const ref of refs) { const pv = ctx.props[gid(ref.defID)]; if (!pv) continue;
    if (ref.componentPropNodeField === 'TEXT_DATA' && pv.text !== undefined) o.text = pv.text;
    if (ref.componentPropNodeField === 'VISIBLE' && pv.visible !== undefined) o.visible = pv.visible;
    if (ref.componentPropNodeField === 'OVERRIDDEN_SYMBOL_ID' && pv.swap) o.swap = pv.swap; }
  const l = line(x, d, o); if (l == null) return;
  if (x.type === 'INSTANCE') {
    const symId = o.swap || gid(x.symbolData?.symbolID); const sym = byId[symId];
    const set = sym && byId[sym.parent]?.type === 'FRAME' && byId[sym.parent]?.isStateGroup ? byId[sym.parent].name + ' / ' : '';
    const nm = set + (sym?.name || '?'); usage[nm] = (usage[nm] || 0) + 1;
    lines.push(l + ' of=' + JSON.stringify(nm));
    if (!sym || d > 14) return;
    if (/^(Status Bar Section|Status Bar Atom|Top Bar|Bottom Nav \/|Initials & Picture|Battery|Network|Data \/|Time)/.test(nm)) { const tl = []; const sub = []; const ov2 = collectOv(x, pathArr, Object.assign({}, ctx.ov)); for (const c of kids[sym.id] || []) walk(c, d + 1, { path: pathArr, ov: ov2, props: ctx.props }, sub); sub.forEach(l => { const m = l.match(/T=(".*")$/); if (m) tl.push(JSON.parse(m[1])); const ic = l.match(/of="(JinIcon\/[^"]+)"/); if (ic) tl.push('[' + ic[1] + ']'); const it = l.match(/items=(\[.*\])$/); if (it) tl.push(...JSON.parse(it[1])); }); lines[lines.length - 1] += ' items=' + JSON.stringify(tl.filter(t => !/^(9:\d\d|5G\+|86)$/.test(t))); return; }
    if (/Lucide|icon|Icon/.test(nm) && !(kids[sym.id] || []).some(c => c.type === 'TEXT')) return; // don't expand icons
    const ov = Object.assign({}, ctx.ov); const prefix = pathArr;
    collectOv(x, prefix, ov);
    // nested overrides in my own symbolData are relative to me; also overrides from ancestors already keyed by full path
    const props = Object.assign({}, ctx.props);
    for (const a of x.componentPropAssignments || []) props[gid(a.defID)] = propVal(a);
    for (const a of (o.props || []).slice().reverse()) props[gid(a.defID)] = propVal(a);
    for (const c of kids[sym.id] || []) walk(c, d + 1, { path: prefix, ov, props }, lines);
    return;
  }
  lines.push(l);
  if (x.type === 'TEXT' || x.type === 'VECTOR' || x.type === 'BOOLEAN_OPERATION') return;
  for (const c of kids[x.id] || []) walk(c, d + 1, ctx, lines);
}
const page = n.find(x => x.type === 'CANVAS' && x.name === 'CRM Reference');
const sections = (kids[page.id] || []).filter(s => s.type === 'SECTION' && /^\d\d — .*\(Mobile\)$/.test(s.name));
const index = [];
for (const s of sections) {
  const frames = (kids[s.id] || []).filter(f => f.type === 'FRAME' && f.size.x >= 340 && f.size.x <= 440).sort((a, b) => (a.transform.m02 - b.transform.m02) || (a.transform.m12 - b.transform.m12));
  for (const f of frames) {
    const lines = []; walk(f, 0, { path: [], ov: {}, props: {} }, lines);
    const fname = (s.name.slice(0, 2) + '_' + f.name.replace(/[^\w.]+/g, '_') + '_' + f.id.replace(':', '-')).slice(0, 90) + '.txt';
    fs.writeFileSync(path.join(out, fname), `# ${s.name} / ${f.name} [${f.id}]\n` + lines.join('\n') + '\n');
    index.push(`${s.name}\t${f.name}\t${f.id}\t${Math.round(f.size.x)}x${Math.round(f.size.y)}\t${lines.length} lines\t${fname}`);
  }
}
fs.writeFileSync(path.join(out, 'INDEX.tsv'), index.join('\n') + '\n');
fs.writeFileSync(path.join(out, 'COMPONENT_USAGE.txt'), Object.entries(usage).sort((a, b) => b[1] - a[1]).map(([k, v]) => v + '\t' + k).join('\n') + '\n');
console.log(index.length, 'screens');
