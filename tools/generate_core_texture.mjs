// Genera la textura propia del Núcleo de Expedición (16x16).
// Uso: node tools/generate_core_texture.mjs
import { deflateSync } from 'node:zlib';
import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const outDir = join(root, 'src/main/resources/assets/dubaichocolate_craft/textures/block');
const SIZE = 16;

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
const hex = (v) => [parseInt(v.slice(1, 3), 16), parseInt(v.slice(3, 5), 16), parseInt(v.slice(5, 7), 16), 255];

const buf = Buffer.alloc(SIZE * SIZE * 4);
const put = (x, y, col) => {
  const i = (y * SIZE + x) * 4;
  for (let k = 0; k < 4; k++) buf[i + k] = col[k];
};
const stone = hex('#5B4A3C');
const dark = hex('#3A2E26');
const light = hex('#7A6450');
const gold = hex('#D9A441');
const cocoa = hex('#6B3A22');
const glow = hex('#F7A94B');

for (let y = 0; y < SIZE; y++) {
  for (let x = 0; x < SIZE; x++) {
    let col = stone;
    if (x === 0 || y === 0 || x === 15 || y === 15) col = dark;
    else if ((x + y) % 5 === 0) col = light;
    put(x, y, col);
  }
}
// Marco dorado interior.
for (let i = 2; i <= 13; i++) {
  put(i, 2, gold); put(i, 13, gold); put(2, i, gold); put(13, i, gold);
}
// Núcleo de cacao con brillo.
for (let y = 5; y <= 10; y++) {
  for (let x = 5; x <= 10; x++) put(x, y, cocoa);
}
put(7, 6, glow); put(8, 7, glow); put(7, 8, glow); put(8, 9, glow);
put(6, 7, glow); put(9, 8, glow); put(7, 7, glow); put(8, 8, glow);
put(8, 6, gold); put(6, 9, gold);

const door = Buffer.alloc(SIZE * SIZE * 4);
const dput = (x, y, col) => { const i = (y * SIZE + x) * 4; for (let k = 0; k < 4; k++) door[i + k] = col[k]; };
for (let y = 0; y < SIZE; y++) {
  for (let x = 0; x < SIZE; x++) {
    let col = hex('#3B2B22');
    if (x === 0 || y === 0 || x === 15 || y === 15) col = hex('#1E1612');
    else if (x % 5 === 4 || y % 5 === 4) col = hex('#553D2E');
    else if (x === 7 || x === 8) col = gold;
    dput(x, y, col);
  }
}
for (let i = 5; i <= 10; i++) { dput(i, 7, cocoa); dput(i, 8, cocoa); }
dput(7, 7, glow); dput(8, 8, glow); dput(7, 8, glow);

mkdirSync(outDir, { recursive: true });
writeFileSync(join(outDir, 'expedition_core.png'), encodePng(buf, SIZE, SIZE));
const table = Buffer.alloc(SIZE * SIZE * 4);
const tput = (x, y, col) => { const i = (y * SIZE + x) * 4; for (let k = 0; k < 4; k++) table[i + k] = col[k]; };
for (let y = 0; y < SIZE; y++) {
  for (let x = 0; x < SIZE; x++) {
    let col = hex('#8A5A32');
    if (x === 0 || y === 0 || x === 15 || y === 15) col = hex('#4A2E18');
    else if (y % 4 === 0) col = hex('#6E4525');
    tput(x, y, col);
  }
}
// Mapa dibujado en el centro y esquinas de cacao.
const paper = hex('#E9DCC0');
for (let y = 5; y <= 10; y++) for (let x = 5; x <= 10; x++) tput(x, y, paper);
tput(6, 6, gold); tput(9, 7, gold); tput(7, 9, gold); tput(8, 8, cocoa);
tput(2, 2, cocoa); tput(13, 2, cocoa); tput(2, 13, cocoa); tput(13, 13, cocoa);

mkdirSync(outDir, { recursive: true });
writeFileSync(join(outDir, 'expedition_core.png'), encodePng(buf, SIZE, SIZE));
writeFileSync(join(outDir, 'seal_door.png'), encodePng(door, SIZE, SIZE));
writeFileSync(join(outDir, 'camp_table.png'), encodePng(table, SIZE, SIZE));
console.log('Textura del Núcleo generada en', outDir);
