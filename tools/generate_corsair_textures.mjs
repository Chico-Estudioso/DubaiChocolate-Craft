// Genera las texturas propias de los enemigos de La Presa Dorada (64x64).
// Uso: node tools/generate_corsair_textures.mjs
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

function buildCorsair() {
  const c = makeCanvas();
  const base = hex('#7A2A24');
  const dark = hex('#3A1714');
  const shirt = hex('#E3DCC8');
  const gold = hex('#E3C36A');
  const eye = hex('#FFE08A');
  for (const k of HEAD) c.rect(UV[k], dark);
  c.hline(UV.headFront, 9, base);
  c.put(9, 11, eye); c.put(10, 11, eye);
  for (const k of BODY) c.rect(UV[k], base);
  c.rect(UV.bodyFront, shirt);
  c.hline(UV.bodyFront, 21, gold);
  c.hline(UV.bodyFront, 24, base);
  for (const k of ARM) c.rect(UV[k], shirt);
  c.hline(UV.armFront, 22, base);
  for (const k of LEG) c.rect(UV[k], dark);
  c.hline(UV.legFront, 28, base);
  return c.buf;
}
function buildDeckCrossbowman() {
  const c = makeCanvas();
  const base = hex('#24435E');
  const dark = hex('#122234');
  const bandana = hex('#C1443C');
  const light = hex('#E8E1C8');
  const eye = hex('#BFE6FF');
  for (const k of HEAD) c.rect(UV[k], dark);
  c.hline(UV.headFront, 8, bandana);
  c.hline(UV.headFront, 9, bandana);
  c.put(10, 11, eye); c.put(13, 11, eye);
  for (const k of BODY) c.rect(UV[k], base);
  c.hline(UV.bodyFront, 22, light);
  c.hline(UV.bodyFront, 25, light);
  c.hline(UV.bodyBack, 23, light);
  for (const k of ARM) c.rect(UV[k], base);
  c.hline(UV.armFront, 27, bandana);
  for (const k of LEG) c.rect(UV[k], dark);
  c.hline(UV.legFront, 27, base);
  return c.buf;
}
function buildTideCaptain() {
  const c = makeCanvas();
  const base = hex('#1B1B2B');
  const dark = hex('#0F0F1A');
  const coat = hex('#2E3554');
  const gold = hex('#C7A34A');
  const eye = hex('#FFD27A');
  for (const k of HEAD) c.rect(UV[k], dark);
  c.hline(UV.headFront, 8, gold);
  c.hline(UV.headFront, 9, coat);
  c.put(9, 11, eye); c.put(10, 11, eye); c.put(13, 11, eye); c.put(14, 11, eye);
  for (const k of BODY) c.rect(UV[k], base);
  c.rect(UV.bodyFront, coat);
  c.hline(UV.bodyFront, 21, gold);
  c.hline(UV.bodyFront, 29, dark);
  c.put(24, 24, gold); c.put(24, 25, gold); c.put(24, 26, gold);
  for (const k of ARM) c.rect(UV[k], coat);
  c.hline(UV.armFront, 22, gold);
  for (const k of LEG) c.rect(UV[k], dark);
  c.hline(UV.legFront, 22, coat);
  return c.buf;
}

function buildCampMerchant() {
  const c = makeCanvas();
  const base = hex('#6E4525');
  const dark = hex('#3E2412');
  const cloth = hex('#E9DCC0');
  const green = hex('#3F6E45');
  const eye = hex('#2A1A10');
  for (const k of HEAD) c.rect(UV[k], dark);
  c.hline(UV.headFront, 8, cloth);
  c.hline(UV.headFront, 9, cloth);
  c.put(9, 11, eye); c.put(10, 11, eye);
  for (const k of BODY) c.rect(UV[k], green);
  c.rect(UV.bodyFront, base);
  c.hline(UV.bodyFront, 21, cloth);
  c.hline(UV.bodyFront, 29, dark);
  for (const k of ARM) c.rect(UV[k], green);
  c.hline(UV.armFront, 22, cloth);
  for (const k of LEG) c.rect(UV[k], dark);
  c.hline(UV.legFront, 28, base);
  return c.buf;
}

mkdirSync(outDir, { recursive: true });
writeFileSync(join(outDir, 'corsair.png'), encodePng(buildCorsair(), SIZE, SIZE));
writeFileSync(join(outDir, 'deck_crossbowman.png'), encodePng(buildDeckCrossbowman(), SIZE, SIZE));
writeFileSync(join(outDir, 'tide_captain.png'), encodePng(buildTideCaptain(), SIZE, SIZE));
writeFileSync(join(outDir, 'camp_merchant.png'), encodePng(buildCampMerchant(), SIZE, SIZE));
console.log('Texturas de corsarios generadas en', outDir);
