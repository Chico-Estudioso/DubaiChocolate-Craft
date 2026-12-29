// Genera las texturas propias de los enemigos del Nido de la Hilandera (64x64).
// Uso: node tools/generate_silk_textures.mjs
import { deflateSync } from 'node:zlib';
import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const outDir = join(root, 'src/main/resources/assets/dubaichocolate_craft/textures/entity');
const SIZE = 64;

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

function buildSilkStalker() {
  const c = makeCanvas();
  const base = hex('#2B2530');
  const dark = hex('#1A1620');
  const web = hex('#C9C2D6');
  const eye = hex('#E7B5FF');
  for (const k of HEAD) c.rect(UV[k], dark);
  c.hline(UV.headFront, 10, web);
  c.put(10, 11, eye); c.put(13, 11, eye);
  for (const k of BODY) c.rect(UV[k], base);
  c.hline(UV.bodyFront, 22, web);
  c.hline(UV.bodyFront, 23, web);
  c.rect(UV.bodyFront, hex('#332B3A'));
  c.hline(UV.bodyFront, 22, web);
  for (const k of ARM) c.rect(UV[k], base);
  c.hline(UV.armFront, 28, web);
  for (const k of LEG) c.rect(UV[k], dark);
  c.hline(UV.legFront, 28, base);
  return c.buf;
}
function buildSilkWeaver() {
  const c = makeCanvas();
  const base = hex('#3A3142');
  const dark = hex('#241D2B');
  const web = hex('#E6DFF0');
  const eye = hex('#9FE0FF');
  for (const k of HEAD) c.rect(UV[k], dark);
  c.hline(UV.headFront, 9, web);
  c.put(10, 11, eye); c.put(13, 11, eye);
  for (const k of BODY) c.rect(UV[k], base);
  c.hline(UV.bodyFront, 21, web);
  c.hline(UV.bodyFront, 25, web);
  c.hline(UV.bodyBack, 23, web);
  for (const k of ARM) c.rect(UV[k], hex('#4A3F54'));
  c.hline(UV.armFront, 27, web);
  for (const k of LEG) c.rect(UV[k], dark);
  c.hline(UV.legFront, 27, base);
  return c.buf;
}
function buildLoomMother() {
  const c = makeCanvas();
  const base = hex('#241B2C');
  const dark = hex('#140F1A');
  const purple = hex('#7B4CA8');
  const web = hex('#F2ECFA');
  const eye = hex('#FF6BD6');
  for (const k of HEAD) c.rect(UV[k], dark);
  c.hline(UV.headFront, 8, purple);
  c.put(9, 11, eye); c.put(10, 11, eye); c.put(13, 11, eye); c.put(14, 11, eye);
  c.put(11, 9, web); c.put(12, 9, web);
  for (const k of BODY) c.rect(UV[k], base);
  c.rect(UV.bodyFront, purple);
  c.hline(UV.bodyFront, 21, web);
  c.hline(UV.bodyFront, 29, dark);
  c.put(24, 24, eye); c.put(24, 25, eye); c.put(24, 26, eye);
  c.hline(UV.bodyBack, 21, web);
  for (const k of ARM) c.rect(UV[k], purple);
  c.hline(UV.armFront, 22, web);
  for (const k of LEG) c.rect(UV[k], dark);
  c.hline(UV.legFront, 22, web);
  c.hline(UV.legBack, 22, web);
  return c.buf;
}

mkdirSync(outDir, { recursive: true });
writeFileSync(join(outDir, 'silk_stalker.png'), encodePng(buildSilkStalker(), SIZE, SIZE));
writeFileSync(join(outDir, 'silk_weaver.png'), encodePng(buildSilkWeaver(), SIZE, SIZE));
writeFileSync(join(outDir, 'loom_mother.png'), encodePng(buildLoomMother(), SIZE, SIZE));
console.log('Texturas de seda generadas en', outDir);
