// Genera las texturas propias de los enemigos de ceniza (64x64, formato de jugador).
// Uso: node tools/generate_ash_textures.mjs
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

// Rectángulos UV del modelo humanoide 64x64.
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

function hex(value, alpha = 255) {
  return [parseInt(value.slice(1, 3), 16), parseInt(value.slice(3, 5), 16), parseInt(value.slice(5, 7), 16), alpha];
}

function makeCanvas() {
  const buf = Buffer.alloc(SIZE * SIZE * 4);
  const put = (x, y, color) => {
    if (x < 0 || y < 0 || x >= SIZE || y >= SIZE) return;
    const i = (y * SIZE + x) * 4;
    buf[i] = color[0];
    buf[i + 1] = color[1];
    buf[i + 2] = color[2];
    buf[i + 3] = color[3];
  };
  const rect = (region, color) => {
    const [x, y, w, h] = region;
    for (let dy = 0; dy < h; dy++) for (let dx = 0; dx < w; dx++) put(x + dx, y + dy, color);
  };
  const pixel = (x, y, color) => put(x, y, color);
  const hline = (region, y, color) => {
    const [x, , w] = region;
    for (let dx = 0; dx < w; dx++) put(x + dx, y, color);
  };
  return { buf, rect, pixel, hline };
}

function buildAshGuard() {
  const c = makeCanvas();
  const base = hex('#6B635D');
  const dark = hex('#3E3936');
  const plate = hex('#4E4844');
  const ember = hex('#E0702A');
  const eye = hex('#FFB347');

  for (const key of ['headTop', 'headBottom', 'headRight', 'headFront', 'headLeft', 'headBack']) c.rect(UV[key], dark);
  c.hline(UV.headFront, 11, plate);
  c.pixel(10, 11, eye);
  c.pixel(13, 11, eye);

  for (const key of ['bodyTop', 'bodyBottom', 'bodyRight', 'bodyFront', 'bodyLeft', 'bodyBack']) c.rect(UV[key], base);
  c.rect(UV.bodyFront, plate);
  c.hline(UV.bodyFront, 21, ember);
  c.pixel(24, 24, ember);
  c.pixel(24, 25, ember);
  c.pixel(24, 26, ember);
  c.hline(UV.bodyBack, 21, dark);

  for (const key of ['armTop', 'armBottom', 'armRight', 'armFront', 'armLeft', 'armBack']) c.rect(UV[key], plate);
  c.hline(UV.armFront, 28, ember);
  c.hline(UV.armBack, 28, dark);

  for (const key of ['legTop', 'legBottom', 'legRight', 'legFront', 'legLeft', 'legBack']) c.rect(UV[key], dark);
  c.hline(UV.legFront, 28, plate);
  c.hline(UV.legBack, 28, plate);

  return c.buf;
}

function buildAshCrossbowman() {
  const c = makeCanvas();
  const base = hex('#58524D');
  const dark = hex('#35312F');
  const light = hex('#7A716A');
  const ember = hex('#C75B24');
  const eye = hex('#FFC06B');

  for (const key of ['headTop', 'headBottom', 'headRight', 'headFront', 'headLeft', 'headBack']) c.rect(UV[key], dark);
  c.hline(UV.headFront, 10, light);
  c.pixel(10, 11, eye);
  c.pixel(13, 11, eye);

  for (const key of ['bodyTop', 'bodyBottom', 'bodyRight', 'bodyFront', 'bodyLeft', 'bodyBack']) c.rect(UV[key], base);
  c.hline(UV.bodyFront, 22, light);
  c.hline(UV.bodyFront, 23, light);
  c.pixel(22, 25, ember);
  c.pixel(23, 26, ember);
  c.pixel(24, 27, ember);
  c.pixel(25, 28, ember);
  c.hline(UV.bodyBack, 22, light);
  c.hline(UV.bodyBack, 23, light);

  for (const key of ['armTop', 'armBottom', 'armRight', 'armFront', 'armLeft', 'armBack']) c.rect(UV[key], base);
  c.hline(UV.armFront, 27, light);
  c.hline(UV.armBack, 27, dark);

  for (const key of ['legTop', 'legBottom', 'legRight', 'legFront', 'legLeft', 'legBack']) c.rect(UV[key], dark);
  c.hline(UV.legFront, 27, base);
  c.hline(UV.legBack, 27, base);

  return c.buf;
}

function buildAshWarden() {
  const c = makeCanvas();
  const base = hex('#4A423E');
  const dark = hex('#2A2624');
  const plate = hex('#5E534C');
  const gold = hex('#D9A441');
  const ember = hex('#F07A2A');
  const eye = hex('#FFD27A');

  for (const key of ['headTop', 'headBottom', 'headRight', 'headFront', 'headLeft', 'headBack']) c.rect(UV[key], dark);
  c.hline(UV.headFront, 8, gold);
  c.hline(UV.headBack, 8, gold);
  c.hline(UV.headFront, 11, plate);
  c.pixel(9, 11, eye);
  c.pixel(10, 11, eye);
  c.pixel(13, 11, eye);
  c.pixel(14, 11, eye);
  c.pixel(11, 9, ember);
  c.pixel(12, 9, ember);

  for (const key of ['bodyTop', 'bodyBottom', 'bodyRight', 'bodyFront', 'bodyLeft', 'bodyBack']) c.rect(UV[key], base);
  c.rect(UV.bodyFront, plate);
  c.hline(UV.bodyFront, 21, gold);
  c.hline(UV.bodyFront, 29, dark);
  for (let i = 0; i < 4; i++) {
    c.pixel(22 + i, 23 + i, ember);
    c.pixel(25 - i, 23 + i, ember);
  }
  c.hline(UV.bodyBack, 21, dark);
  c.hline(UV.bodyBack, 29, gold);

  for (const key of ['armTop', 'armBottom', 'armRight', 'armFront', 'armLeft', 'armBack']) c.rect(UV[key], plate);
  c.hline(UV.armFront, 22, gold);
  c.hline(UV.armFront, 30, ember);
  c.hline(UV.armBack, 22, dark);
  c.hline(UV.armBack, 30, dark);

  for (const key of ['legTop', 'legBottom', 'legRight', 'legFront', 'legLeft', 'legBack']) c.rect(UV[key], dark);
  c.hline(UV.legFront, 22, plate);
  c.hline(UV.legFront, 29, gold);
  c.hline(UV.legBack, 22, plate);

  return c.buf;
}

mkdirSync(outDir, { recursive: true });
writeFileSync(join(outDir, 'ash_guard.png'), encodePng(buildAshGuard(), SIZE, SIZE));
writeFileSync(join(outDir, 'ash_crossbowman.png'), encodePng(buildAshCrossbowman(), SIZE, SIZE));
writeFileSync(join(outDir, 'ash_warden.png'), encodePng(buildAshWarden(), SIZE, SIZE));
console.log('Texturas de ceniza generadas en', outDir);
