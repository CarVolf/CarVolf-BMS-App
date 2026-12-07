// Minimal .fig (fig-kiwi) decoder: dumps node tree to JSON
const fs = require('fs'), zlib = require('zlib');
const buf = fs.readFileSync(process.argv[2]);
let o = 12; const chunks = [];
while (o < buf.length) { const l = buf.readUInt32LE(o); chunks.push(buf.subarray(o + 4, o + 4 + l)); o += 4 + l; }
const dec = c => (c.readUInt32BE(0) === 0x28b52ffd ? zlib.zstdDecompressSync(c) : zlib.inflateRawSync(c));
const schemaBuf = dec(chunks[0]), dataBuf = dec(chunks[1]);

class BB {
  constructor(b) { this.b = b; this.i = 0; this.dv = new DataView(b.buffer, b.byteOffset, b.byteLength); }
  byte() { return this.b[this.i++]; }
  bool() { return this.byte() !== 0; }
  vu() { let v = 0, s = 0, c; do { c = this.byte(); v |= (c & 127) << s; s += 7; } while (c & 128 && s < 35); return v >>> 0; }
  vi() { const v = this.vu(); return v & 1 ? ~(v >>> 1) : v >>> 1; }
  vf() { const f = this.b[this.i]; if (f === 0) { this.i++; return 0; }
    let bits = this.b[this.i] | (this.b[this.i + 1] << 8) | (this.b[this.i + 2] << 16) | (this.b[this.i + 3] << 24); this.i += 4;
    bits = (bits << 23) | (bits >>> 9); this.dv.setInt32(0, 0); const t = new DataView(new ArrayBuffer(4)); t.setInt32(0, bits); return t.getFloat32(0); }
  str() { const s = this.i; while (this.b[this.i] !== 0) this.i++; const r = this.b.toString('utf8', s, this.i); this.i++; return r; }
  bytes() { const n = this.vu(); const r = this.b.subarray(this.i, this.i + n); this.i += n; return r; }
  vu64() { let v = 0n, s = 0n, c; do { c = this.byte(); v |= BigInt(c & 127) << s; s += 7n; } while (c & 128); return v; }
}
// decode schema
const sb = new BB(schemaBuf); const defs = []; const nd = sb.vu();
for (let i = 0; i < nd; i++) { const name = sb.str(), kind = sb.byte(), nf = sb.vu(), fields = [];
  for (let j = 0; j < nf; j++) fields.push({ name: sb.str(), type: sb.vi(), arr: !!(sb.byte() & 1), value: sb.vu() });
  defs.push({ name, kind, fields }); }
const prim = ['bool', 'byte', 'int', 'uint', 'float', 'string', 'int64', 'uint64'];
function readType(bb, t) {
  if (t < 0) { const p = prim[~t];
    switch (p) { case 'bool': return bb.bool(); case 'byte': return bb.byte(); case 'int': return bb.vi(); case 'uint': return bb.vu();
      case 'float': return bb.vf(); case 'string': return bb.str(); case 'int64': { const v = bb.vu64(); return Number(v & 1n ? ~(v >> 1n) : v >> 1n); } case 'uint64': return Number(bb.vu64()); } }
  const d = defs[t];
  if (d.kind === 0) { const v = bb.vu(); const f = d.fields.find(f => f.value === v); return f ? f.name : v; }
  if (d.kind === 1) { const r = {}; for (const f of d.fields) r[f.name] = readField(bb, f); return r; }
  const r = {}; for (;;) { const id = bb.vu(); if (id === 0) return r; const f = d.fields.find(f => f.value === id); if (!f) throw new Error('bad field ' + id + ' in ' + d.name); r[f.name] = readField(bb, f); }
}
function readField(bb, f) { if (f.arr) { if (f.type === ~1) return bb.bytes(); const n = bb.vu(), a = []; for (let i = 0; i < n; i++) a.push(readType(bb, f.type)); return a; } return readType(bb, f.type); }
const msg = readType(new BB(dataBuf), defs.findIndex(d => d.name === 'Message'));
const skip=new Set(['fillGeometry','strokeGeometry','vectorData','derivedTextData','derivedSymbolData','glyphs','editInfo','layoutGrids','textUserLayoutVersion']);
const nodes = msg.nodeChanges.map(n => { const r={id:`${n.guid?.sessionID}:${n.guid?.localID}`, parent: n.parentIndex ? `${n.parentIndex.guid.sessionID}:${n.parentIndex.guid.localID}` : null, pos:n.parentIndex?.position};
 for(const k in n){ if(skip.has(k)||k==='guid'||k==='parentIndex') continue; const v=n[k]; if(v instanceof Uint8Array) continue; r[k]=v; }
 if(n.textData) r.text=n.textData.characters; delete r.textData; return r; });
fs.writeFileSync(process.argv[3], JSON.stringify(nodes));
console.log('nodes', nodes.length);
