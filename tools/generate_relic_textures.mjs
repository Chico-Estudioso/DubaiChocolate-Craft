// Genera las texturas propias de las reliquias: iconos de objeto (16x16) y
// capas de armadura (64x32).
// Uso: node tools/generate_relic_textures.mjs
// Salida: assets/dubaichocolate_craft/textures/item/{expedition_hook,mist_boots}.png
//         assets/dubaichocolate_craft/textures/models/armor/mist_layer_{1,2}.png
import { deflateSync } from 'node:zlib';
import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const assets = join(root, 'src/main/resources/assets/dubaichocolate_craft/textures');
const itemDir = join(assets, 'item');
const armorDir = join(assets, 'models/armor');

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

function hex(value, alpha = 255) {
  return [parseInt(value.slice(1, 3), 16), parseInt(value.slice(3, 5), 16), parseInt(value.slice(5, 7), 16), alpha];
}

function makeCanvas(width, height) {
  const buf = Buffer.alloc(width * height * 4);
  const pixel = (x, y, color) => {
    if (x < 0 || y < 0 || x >= width || y >= height) return;
    const i = (y * width + x) * 4;
    buf[i] = color[0];
    buf[i + 1] = color[1];
    buf[i + 2] = color[2];
    buf[i + 3] = color[3];
  };
  return { buf, pixel };
}

// Gancho de Expedición: cabeza de gancho metálica con cuerda dorada.
function buildExpeditionHook() {
  const c = makeCanvas(16, 16);
  const steel = hex('#C9D2D8');
  const darkSteel = hex('#6E7A82');
  const rope = hex('#D9A441');
  const ropeDark = hex('#9A6E24');
  const ropeLight = hex('#F2CE7A');
  // Cuerda desde arriba a la izquierda hasta la cabeza del gancho.
  for (let i = 0; i < 6; i++) {
    c.pixel(3 + i, 2 + Math.floor(i / 2), i % 2 === 0 ? rope : ropeDark);
    c.pixel(4 + i, 2 + Math.floor(i / 2), i % 2 === 0 ? ropeLight : rope);
  }
  // Cuello del gancho.
  for (let y = 5; y <= 7; y++) {
    c.pixel(9, y, steel);
    c.pixel(10, y, darkSteel);
  }
  // Curva del gancho.
  c.pixel(11, 8, steel);
  c.pixel(12, 9, steel);
  c.pixel(12, 10, steel);
  c.pixel(11, 11, steel);
  c.pixel(10, 12, steel);
  c.pixel(9, 12, steel);
  c.pixel(8, 11, steel);
  c.pixel(8, 10, steel);
  c.pixel(9, 11, darkSteel);
  c.pixel(11, 9, darkSteel);
  c.pixel(11, 10, steel);
  // Punta.
  c.pixel(7, 10, steel);
  c.pixel(7, 11, darkSteel);
  return c.buf;
}

// Botas de Niebla: par de botas de color niebla con suela oscura.
function buildMistBoots() {
  const c = makeCanvas(16, 16);
  const mist = hex('#BFE3F2');
  const mistDark = hex('#7FB6CC');
  const mistLight = hex('#E8F6FC');
  const sole = hex('#4E6C7A');
  const boot = (ox) => {
    // Caña.
    for (let y = 3; y <= 8; y++) {
      for (let x = 0; x < 4; x++) c.pixel(ox + x, y, x === 0 ? mistDark : x === 3 ? mistLight : mist);
    }
    // Pie hacia la derecha.
    for (let x = 0; x < 6; x++) c.pixel(ox + x, 9, x === 0 ? mistDark : mist);
    for (let x = 0; x < 7; x++) c.pixel(ox + x, 10, x === 0 ? mistDark : x >= 6 ? mistLight : mist);
    for (let x = 0; x < 7; x++) c.pixel(ox + x, 11, sole);
  };
  boot(2);
  boot(8);
  return c.buf;
}

// Capa de armadura (64x32) para el material "mist": malla lisa de niebla.
function buildArmorLayer(inner) {
  const c = makeCanvas(64, 32);
  const base = hex(inner ? '#7FB6CC' : '#BFE3F2');
  const light = hex(inner ? '#A9D3E3' : '#E8F6FC');
  const shade = hex(inner ? '#5E8FA5' : '#8FBFD3');
  for (let y = 0; y < 32; y++) {
    for (let x = 0; x < 64; x++) {
      let color = base;
      if ((x + y) % 16 === 0) color = light;
      if ((x + y) % 16 === 8) color = shade;
      c.pixel(x, y, color);
    }
  }
  return c.buf;
}

mkdirSync(itemDir, { recursive: true });
mkdirSync(armorDir, { recursive: true });
writeFileSync(join(itemDir, 'expedition_hook.png'), encodePng(buildExpeditionHook(), 16, 16));
writeFileSync(join(itemDir, 'mist_boots.png'), encodePng(buildMistBoots(), 16, 16));
writeFileSync(join(armorDir, 'mist_layer_1.png'), encodePng(buildArmorLayer(false), 64, 32));
writeFileSync(join(armorDir, 'mist_layer_2.png'), encodePng(buildArmorLayer(true), 64, 32));
console.log('Texturas de reliquias generadas en', itemDir, 'y', armorDir);
