// Genera las texturas propias de los enemigos y del objeto de la Ciudad de Obsidiana.
// Uso: node tools/generate_obsidian_textures.mjs
import { deflateSync } from 'node:zlib';
import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const entityDir = join(root, 'src/main/resources/assets/dubaichocolate_craft/textures/entity');
const itemDir = join(root, 'src/main/resources/assets/dubaichocolate_craft/textures/item');

function crc32(buf) {
  let c;
  const table = [];
  for (let n = 0; n < 256; n++) {
    c = n;
    for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
    table[n] = c >>> 0;
  }
  let crc = 0xffffffff;
  for (const b of buf) crc = table[(crc ^ b) & 0xff] ^ (crc >>> 8);
  return (crc ^ 0xffffffff) >>> 0;
}
function chunk(type, data) {
  const len = Buffer.alloc(4);
  len.writeUInt32BE(data.length, 0);
  const typeBuf = Buffer.from(type, 'ascii');
  const crcBuf = Buffer.alloc(4);
  crcBuf.writeUInt32BE(crc32(Buffer.concat([typeBuf, data])), 0);
  return Buffer.concat([len, typeBuf, data, crcBuf]);
}
function encodePng(rgba, width, height) {
  const raw = Buffer.alloc((width * 4 + 1) * height);
  for (let y = 0; y < height; y++) {
    raw[y * (width * 4 + 1)] = 0;
    rgba.copy(raw, y * (width * 4 + 1) + 1, y * width * 4, (y + 1) * width * 4);
  }
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(width, 0);
  ihdr.writeUInt32BE(height, 4);
  ihdr[8] = 8;
  ihdr[9] = 6;
  return Buffer.concat([
    Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
    chunk('IHDR', ihdr),
    chunk('IDAT', deflateSync(raw, { level: 9 })),
    chunk('IEND', Buffer.alloc(0)),
  ]);
}
const hex = (v, a = 255) => [parseInt(v.slice(1, 3), 16), parseInt(v.slice(3, 5), 16), parseInt(v.slice(5, 7), 16), a];

const SIZE = 64;
const UV = {
  headTop: [8, 0, 8, 8], headBottom: [16, 0, 8, 8], headRight: [0, 8, 8, 8],
  headFront: [8, 8, 8, 8], headLeft: [16, 8, 8, 8], headBack: [24, 8, 8, 8],
  bodyTop: [20, 16, 8, 4], bodyBottom: [28, 16, 8, 4], bodyRight: [16, 20, 4, 12],
  bodyFront: [20, 20, 8, 12], bodyLeft: [28, 20, 4, 12], bodyBack: [32, 20, 8, 12],
  armTop: [44, 16, 4, 4], armBottom: [48, 16, 4, 4], armRight: [40, 20, 4, 12],
  armFront: [44, 20, 4, 12], armLeft: [48, 20, 4, 12], armBack: [52, 20, 4, 12],
  legTop: [4, 16, 4, 4], legBottom: [8, 16, 4, 4], legRight: [0, 20, 4, 12],
  legFront: [4, 20, 4, 12], legLeft: [8, 20, 4, 12], legBack: [12, 20, 4, 12],
};
const HEAD = ['headTop', 'headBottom', 'headRight', 'headFront', 'headLeft', 'headBack'];
const BODY = ['bodyTop', 'bodyBottom', 'bodyRight', 'bodyFront', 'bodyLeft', 'bodyBack'];
const ARM = ['armTop', 'armBottom', 'armRight', 'armFront', 'armLeft', 'armBack'];
const LEG = ['legTop', 'legBottom', 'legRight', 'legFront', 'legLeft', 'legBack'];

function makeCanvas() {
  const buf = Buffer.alloc(SIZE * SIZE * 4);
  const put = (x, y, col) => {
    if (x < 0 || y < 0 || x >= SIZE || y >= SIZE) return;
    const i = (y * SIZE + x) * 4;
    for (let k = 0; k < 4; k++) buf[i + k] = col[k];
  };
  const rect = (region, col) => {
    const [x, y, w, h] = region;
    for (let dy = 0; dy < h; dy++) for (let dx = 0; dx < w; dx++) put(x + dx, y + dy, col);
  };
  const hline = (region, y, col) => {
    const [x, , w] = region;
    for (let dx = 0; dx < w; dx++) put(x + dx, y, col);
  };
  return { buf, rect, put, hline };
}

// Legionario Ígneo: armadura de basalto oscuro con vetas de brasa.
function buildEmberLegionary() {
  const c = makeCanvas();
  const base = hex('#3A3238');
  const dark = hex('#1E1A1F');
  const light = hex('#6B5A63');
  const ember = hex('#FF7A2A');
  for (const k of HEAD) c.rect(UV[k], dark);
  c.hline(UV.headFront, 9, light);
  c.put(9, 11, ember); c.put(10, 11, ember);
  for (const k of BODY) c.rect(UV[k], base);
  c.hline(UV.bodyFront, 21, ember);
  c.hline(UV.bodyFront, 27, dark);
  c.hline(UV.bodyBack, 23, light);
  for (const k of ARM) c.rect(UV[k], base);
  c.hline(UV.armFront, 24, light);
  c.rect(UV.armLeft, ember);
  for (const k of LEG) c.rect(UV[k], dark);
  c.hline(UV.legFront, 28, base);
  return c.buf;
}

// Brujo de Brasas: túnica de obsidiana violácea con ojos ardientes.
function buildCinderWarlock() {
  const c = makeCanvas();
  const base = hex('#2C1F3E');
  const dark = hex('#171022');
  const light = hex('#6D4CA3');
  const ember = hex('#FFAE3D');
  for (const k of HEAD) c.rect(UV[k], dark);
  c.hline(UV.headFront, 9, ember);
  c.put(9, 11, ember); c.put(10, 11, ember);
  for (const k of BODY) c.rect(UV[k], base);
  c.hline(UV.bodyFront, 22, light);
  c.hline(UV.bodyFront, 27, ember);
  for (const k of ARM) c.rect(UV[k], base);
  c.hline(UV.armFront, 23, ember);
  for (const k of LEG) c.rect(UV[k], dark);
  c.hline(UV.legFront, 27, light);
  return c.buf;
}

// Cónsul de Obsidiana: obsidiana negra con filo dorado y vetas ígneas.
function buildObsidianConsul() {
  const c = makeCanvas();
  const base = hex('#221C2C');
  const dark = hex('#100C18');
  const gold = hex('#D9A441');
  const ember = hex('#FF6A1F');
  for (const k of HEAD) c.rect(UV[k], dark);
  c.hline(UV.headFront, 8, gold);
  c.hline(UV.headFront, 10, gold);
  c.put(9, 11, ember); c.put(10, 11, ember);
  for (const k of BODY) c.rect(UV[k], base);
  c.hline(UV.bodyFront, 21, gold);
  c.hline(UV.bodyFront, 25, ember);
  c.hline(UV.bodyFront, 27, dark);
  c.hline(UV.bodyBack, 22, gold);
  for (const k of ARM) c.rect(UV[k], base);
  c.hline(UV.armFront, 22, gold);
  c.hline(UV.armFront, 25, ember);
  for (const k of LEG) c.rect(UV[k], dark);
  c.hline(UV.legFront, 27, base);
  c.hline(UV.legFront, 29, gold);
  return c.buf;
}

// Obsidiana Forjada: objeto de 16x16, bloque negro violáceo con vetas de fuego.
function buildForgedObsidian() {
  const S = 16;
  const buf = Buffer.alloc(S * S * 4);
  const put = (x, y, col) => {
    if (x < 0 || y < 0 || x >= S || y >= S) return;
    const i = (y * S + x) * 4;
    for (let k = 0; k < 4; k++) buf[i + k] = col[k];
  };
  const clear = [0, 0, 0, 0];
  const dark = hex('#17121F');
  const base = hex('#3B2E52');
  const light = hex('#6B4E9C');
  const ember = hex('#FF7A2A');
  const glow = hex('#FFC06A');
  for (let y = 0; y < S; y++) for (let x = 0; x < S; x++) put(x, y, clear);
  // Bloque romboidal 3..12 x 3..12.
  for (let y = 3; y <= 12; y++) {
    for (let x = 3; x <= 12; x++) {
      const edge = x === 3 || x === 12 || y === 3 || y === 12;
      put(x, y, edge ? dark : ((x + y) % 3 === 0 ? light : base));
    }
  }
  // Vetas de fuego.
  for (const [x, y] of [[6, 5], [7, 6], [8, 7], [9, 8], [7, 9], [8, 10], [5, 8], [6, 9], [10, 6]]) {
    put(x, y, ember);
  }
  put(8, 8, glow);
  put(7, 5, glow);
  put(6, 9, glow);
  return buf;
}

mkdirSync(entityDir, { recursive: true });
mkdirSync(itemDir, { recursive: true });
writeFileSync(join(entityDir, 'ember_legionary.png'), encodePng(buildEmberLegionary(), SIZE, SIZE));
writeFileSync(join(entityDir, 'cinder_warlock.png'), encodePng(buildCinderWarlock(), SIZE, SIZE));
writeFileSync(join(entityDir, 'obsidian_consul.png'), encodePng(buildObsidianConsul(), SIZE, SIZE));
writeFileSync(join(itemDir, 'forged_obsidian.png'), encodePng(buildForgedObsidian(), 16, 16));
console.log('Texturas de la Ciudad de Obsidiana generadas en', entityDir, 'y', itemDir);
