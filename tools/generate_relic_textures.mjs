// Genera las texturas propias de las reliquias: iconos de objeto (16x16) y
// capas de armadura (64x32).
// Uso: node tools/generate_relic_textures.mjs
// Salida: assets/dubaichocolate_craft/textures/item/{expedition_hook,mist_boots,heavy_armor,elemental_blade,threshold_amulet}.png
//         assets/dubaichocolate_craft/textures/models/armor/{mist,heavy}_layer_{1,2}.png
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

// Armadura Pesada: peto de obsidiana con vetas de brasa.
function buildHeavyArmor() {
  const c = makeCanvas(16, 16);
  const dark = hex('#2E2738');
  const mid = hex('#463C52');
  const light = hex('#5E526E');
  const ember = hex('#FF7A2A');
  const emberLight = hex('#FFB347');
  // Hombros.
  for (let x = 2; x <= 5; x++) {
    for (let y = 3; y <= 5; y++) c.pixel(x, y, y === 3 ? light : mid);
  }
  for (let x = 10; x <= 13; x++) {
    for (let y = 3; y <= 5; y++) c.pixel(x, y, y === 3 ? light : mid);
  }
  // Cuello.
  for (let x = 6; x <= 9; x++) c.pixel(x, 3, dark);
  // Cuerpo.
  for (let y = 4; y <= 12; y++) {
    for (let x = 5; x <= 10; x++) {
      if (y === 4 && (x === 5 || x === 10)) continue;
      let color = x === 5 || x === 10 ? dark : mid;
      if (x === 7 || x === 8) color = y % 4 === 0 ? light : mid;
      c.pixel(x, y, color);
    }
  }
  // Vetas de brasa.
  c.pixel(7, 6, ember);
  c.pixel(8, 7, ember);
  c.pixel(7, 8, emberLight);
  c.pixel(8, 9, ember);
  c.pixel(7, 10, ember);
  return c.buf;
}

// Hoja Elemental: espada de fuego con hoja naranja y empuñadura oscura.
function buildElementalBlade() {
  const c = makeCanvas(16, 16);
  const blade = hex('#F2A03D');
  const bladeLight = hex('#FFD98A');
  const bladeDark = hex('#C25B1E');
  const guard = hex('#3E3348');
  const grip = hex('#6E4525');
  // Empuñadura de abajo-izquierda a arriba-derecha.
  c.pixel(2, 13, grip);
  c.pixel(3, 12, grip);
  c.pixel(4, 11, grip);
  // Guarda.
  c.pixel(3, 10, guard);
  c.pixel(4, 10, guard);
  c.pixel(5, 11, guard);
  c.pixel(5, 9, guard);
  // Hoja.
  for (let i = 0; i < 8; i++) {
    const x = 5 + i;
    const y = 9 - i;
    c.pixel(x, y, i % 3 === 0 ? bladeLight : blade);
    if (x + 1 < 16) c.pixel(x + 1, y, blade);
    if (y + 1 < 16) c.pixel(x, y + 1, bladeDark);
  }
  c.pixel(13, 1, bladeLight);
  return c.buf;
}

// Amuleto del Umbral: cadena oscura con gema violeta.
function buildThresholdAmulet() {
  const c = makeCanvas(16, 16);
  const chain = hex('#8A7CA0');
  const chainLight = hex('#B9AECB');
  const gem = hex('#7B4BA8');
  const gemLight = hex('#C79BE8');
  const gemDark = hex('#4B2C6B');
  const gold = hex('#D9A441');
  const arc = [[4, 3], [5, 2], [6, 2], [7, 2], [8, 2], [9, 2], [10, 2], [11, 3], [3, 4], [12, 4], [3, 5], [12, 5], [4, 6], [11, 6]];
  for (const [x, y] of arc) c.pixel(x, y, (x + y) % 2 === 0 ? chainLight : chain);
  // Enganche.
  c.pixel(7, 7, gold);
  c.pixel(8, 7, gold);
  c.pixel(7, 8, gold);
  c.pixel(8, 8, gold);
  // Gema.
  for (let y = 9; y <= 13; y++) {
    const half = y === 9 || y === 13 ? 1 : 2;
    for (let x = 8 - half; x <= 7 + half; x++) {
      c.pixel(x, y, x === 8 - half && y > 9 && y < 13 ? gemDark : gem);
    }
  }
  c.pixel(7, 10, gemLight);
  c.pixel(7, 11, gemLight);
  c.pixel(8, 12, gemDark);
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

// Capa de armadura (64x32) para el material "heavy": obsidiana con vetas de brasa.
function buildHeavyArmorLayer(inner) {
  const c = makeCanvas(64, 32);
  const base = hex(inner ? '#2E2738' : '#463C52');
  const shade = hex(inner ? '#231D2B' : '#342C3E');
  const light = hex(inner ? '#463C52' : '#5E526E');
  const ember = hex(inner ? '#C25B1E' : '#FF7A2A');
  for (let y = 0; y < 32; y++) {
    for (let x = 0; x < 64; x++) {
      let color = base;
      if (y % 8 === 6) color = shade;
      if (y % 8 === 0) color = light;
      if ((x + y) % 23 === 0) color = ember;
      c.pixel(x, y, color);
    }
  }
  return c.buf;
}

mkdirSync(itemDir, { recursive: true });
mkdirSync(armorDir, { recursive: true });
writeFileSync(join(itemDir, 'expedition_hook.png'), encodePng(buildExpeditionHook(), 16, 16));
writeFileSync(join(itemDir, 'mist_boots.png'), encodePng(buildMistBoots(), 16, 16));
writeFileSync(join(itemDir, 'heavy_armor.png'), encodePng(buildHeavyArmor(), 16, 16));
writeFileSync(join(itemDir, 'elemental_blade.png'), encodePng(buildElementalBlade(), 16, 16));
writeFileSync(join(itemDir, 'threshold_amulet.png'), encodePng(buildThresholdAmulet(), 16, 16));
writeFileSync(join(armorDir, 'mist_layer_1.png'), encodePng(buildArmorLayer(false), 64, 32));
writeFileSync(join(armorDir, 'mist_layer_2.png'), encodePng(buildArmorLayer(true), 64, 32));
writeFileSync(join(armorDir, 'heavy_layer_1.png'), encodePng(buildHeavyArmorLayer(false), 64, 32));
writeFileSync(join(armorDir, 'heavy_layer_2.png'), encodePng(buildHeavyArmorLayer(true), 64, 32));
console.log('Texturas de reliquias generadas en', itemDir, 'y', armorDir);
