// Genera las texturas propias de objetos (16x16).
// Uso: node tools/generate_item_textures.mjs
// Salida: src/main/resources/assets/dubaichocolate_craft/textures/item/ash_plate.png
import { deflateSync } from 'node:zlib';
import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const outDir = join(root, 'src/main/resources/assets/dubaichocolate_craft/textures/item');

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
  return { buf, pixel: put };
}

// Sello de Cacao: disco de cacao oscuro con aro dorado y espiral clara.
function buildCacaoSeal() {
  const c = makeCanvas();
  const clear = [0, 0, 0, 0];
  const dark = hex('#3A2118');
  const base = hex('#5E3524');
  const light = hex('#8A5433');
  const gold = hex('#E0B24A');
  const cream = hex('#F2DDB3');

  for (let y = 0; y < SIZE; y++) {
    for (let x = 0; x < SIZE; x++) c.pixel(x, y, clear);
  }
  for (let y = 2; y <= 13; y++) {
    for (let x = 2; x <= 13; x++) {
      const dx = x - 7.5, dy = y - 7.5;
      const d = Math.sqrt(dx * dx + dy * dy);
      if (d > 6.2) continue;
      if (d > 5.0) c.pixel(x, y, gold);
      else if (d > 4.2) c.pixel(x, y, dark);
      else c.pixel(x, y, base);
    }
  }
  // Espiral clara del centro.
  c.pixel(8, 8, cream);
  c.pixel(7, 8, cream);
  c.pixel(7, 7, cream);
  c.pixel(8, 7, light);
  c.pixel(9, 7, cream);
  c.pixel(9, 8, light);
  c.pixel(9, 9, cream);
  c.pixel(8, 9, light);
  c.pixel(7, 9, light);
  c.pixel(6, 9, cream);
  c.pixel(5, 8, light);
  return c.buf;
}

// Cuaderno de Expedición: libro marrón con lomo dorado y símbolo de cacao.
function buildExpeditionBook() {
  const c = makeCanvas();
  const clear = [0, 0, 0, 0];
  const cover = hex('#5A3620');
  const dark = hex('#3A2114');
  const page = hex('#E9DCC0');
  const gold = hex('#D9A441');
  const cream = hex('#F2DDB3');

  for (let y = 0; y < SIZE; y++) {
    for (let x = 0; x < SIZE; x++) c.pixel(x, y, clear);
  }
  for (let y = 2; y <= 13; y++) {
    for (let x = 3; x <= 12; x++) c.pixel(x, y, cover);
  }
  for (let y = 2; y <= 13; y++) c.pixel(3, y, dark);
  for (let y = 3; y <= 12; y++) c.pixel(4, y, gold);
  for (let y = 3; y <= 12; y++) c.pixel(12, y, page);
  for (let x = 5; x <= 11; x++) {
    c.pixel(x, 2, gold);
    c.pixel(x, 13, dark);
  }
  c.pixel(8, 6, cream);
  c.pixel(7, 7, cream);
  c.pixel(8, 7, gold);
  c.pixel(9, 7, cream);
  c.pixel(8, 8, cream);
  c.pixel(8, 9, gold);
  c.pixel(7, 9, cream);
  c.pixel(9, 9, cream);
  c.pixel(8, 10, cream);
  return c.buf;
}

// Llave de Sello: llave dorada con mango de cacao.
function buildSealKey() {
  const c = makeCanvas();
  const clear = [0, 0, 0, 0];
  const gold = hex('#D9A441');
  const dark = hex('#8A6420');
  const cocoa = hex('#5E3524');
  const cream = hex('#F2DDB3');
  for (let y = 0; y < SIZE; y++) {
    for (let x = 0; x < SIZE; x++) c.pixel(x, y, clear);
  }
  for (let i = 2; i <= 10; i++) c.pixel(i + 2, i, gold);
  for (let i = 3; i <= 9; i++) c.pixel(i + 3, i - 1, dark);
  c.pixel(4, 5, gold); c.pixel(5, 4, gold);
  c.pixel(6, 4, gold); c.pixel(4, 6, gold);
  c.pixel(12, 11, gold); c.pixel(13, 11, gold);
  c.pixel(12, 12, gold); c.pixel(13, 12, cream);
  c.pixel(11, 13, gold); c.pixel(10, 13, gold);
  c.pixel(2, 2, cocoa); c.pixel(3, 2, cocoa); c.pixel(2, 3, cocoa); c.pixel(3, 3, gold);
  return c.buf;
}

// Seda Reforzada: ovillo de hilo claro con hebras brillantes.
function buildSilkReinforced() {
  const c = makeCanvas();
  const clear = [0, 0, 0, 0];
  const pale = hex('#E6DFF0');
  const mid = hex('#BFB3D2');
  const dark = hex('#8C7FA3');
  const gold = hex('#D9A441');
  for (let y = 0; y < SIZE; y++) {
    for (let x = 0; x < SIZE; x++) c.pixel(x, y, clear);
  }
  for (let y = 3; y <= 12; y++) {
    for (let x = 3; x <= 12; x++) {
      const dx = x - 7.5, dy = y - 7.5;
      const d = Math.sqrt(dx * dx + dy * dy);
      if (d > 5.5) continue;
      c.pixel(x, y, (x + y) % 3 === 0 ? mid : pale);
    }
  }
  for (let i = 4; i <= 11; i++) { c.pixel(i, 7 + ((i % 2) ? 1 : -1), dark); }
  c.pixel(7, 5, gold); c.pixel(9, 6, gold); c.pixel(8, 10, gold);
  return c.buf;
}

// Tela de Vela Encantada: tela azul con brillo dorado.
function buildEnchantedSailcloth() {
  const c = makeCanvas();
  const clear = [0, 0, 0, 0];
  const blue = hex('#2F4E7A');
  const dark = hex('#1E3352');
  const light = hex('#4E76AD');
  const gold = hex('#E0B24A');
  for (let y = 0; y < SIZE; y++) {
    for (let x = 0; x < SIZE; x++) c.pixel(x, y, clear);
  }
  for (let y = 3; y <= 12; y++) {
    for (let x = 4; x <= 11; x++) {
      let col = blue;
      if ((x + y) % 4 === 0) col = light;
      if (x === 4 || y === 3) col = dark;
      if (x === 11 || y === 12) col = dark;
      c.pixel(x, y, col);
    }
  }
  c.pixel(7, 5, gold); c.pixel(8, 5, gold); c.pixel(7, 6, gold); c.pixel(8, 6, gold);
  c.pixel(6, 8, gold); c.pixel(9, 8, gold); c.pixel(7, 9, gold); c.pixel(8, 9, gold);
  c.pixel(7, 10, gold); c.pixel(8, 10, gold);
  return c.buf;
}

// Núcleo de Escarcha: cristal azul claro con brillo blanco.
function buildFrostCore() {
  const c = makeCanvas();
  const clear = [0, 0, 0, 0];
  const ice = hex('#7FC4E8');
  const deep = hex('#2E6C9E');
  const glow = hex('#E6FBFF');
  for (let y = 0; y < SIZE; y++) for (let x = 0; x < SIZE; x++) c.pixel(x, y, clear);
  for (let y = 2; y <= 13; y++) {
    const half = Math.max(0, 5 - Math.abs(7.5 - y) * 0.6);
    for (let x = Math.round(7.5 - half); x <= Math.round(7.5 + half); x++) c.pixel(x, y, (x + y) % 4 === 0 ? glow : ice);
  }
  c.pixel(8, 5, glow); c.pixel(8, 6, glow); c.pixel(7, 8, deep); c.pixel(9, 9, deep); c.pixel(8, 11, glow);
  return c.buf;
}

// Núcleo Olvidado: engranaje de cobre con centro oscuro.
function buildForgottenCore() {
  const c = makeCanvas();
  const clear = [0, 0, 0, 0];
  const copper = hex('#C48A4A');
  const dark = hex('#2B3630');
  const glow = hex('#FFE9A8');
  for (let y = 0; y < SIZE; y++) for (let x = 0; x < SIZE; x++) c.pixel(x, y, clear);
  for (let y = 1; y <= 14; y++) for (let x = 1; x <= 14; x++) {
    const d = Math.hypot(x - 7.5, y - 7.5);
    if (d <= 6.2 && d >= 2.2) c.pixel(x, y, ((x + y) % 3 === 0) ? glow : copper);
    else if (d < 2.2) c.pixel(x, y, dark);
  }
  c.pixel(7, 7, glow); c.pixel(8, 8, glow);
  return c.buf;
}

// Placa de Ceniza: placa de metal oscuro con borde dorado y brasa central.
function buildAshPlate() {
  const c = makeCanvas();
  const clear = [0, 0, 0, 0];
  const dark = hex('#2A2624');
  const base = hex('#4A423E');
  const light = hex('#6B5F57');
  const gold = hex('#D9A441');
  const ember = hex('#F07A2A');

  for (let y = 0; y < SIZE; y++) {
    for (let x = 0; x < SIZE; x++) c.pixel(x, y, clear);
  }
  // Contorno redondeado 4..11 x 3..12.
  for (let y = 4; y <= 11; y++) {
    for (let x = 4; x <= 11; x++) {
      const corner = (x === 4 || x === 11) && (y === 4 || y === 11);
      if (corner) continue;
      c.pixel(x, y, base);
    }
  }
  // Borde.
  for (let x = 4; x <= 11; x++) {
    c.pixel(x, 4, gold);
    c.pixel(x, 11, dark);
  }
  c.pixel(4, 5, gold);
  c.pixel(11, 5, dark);
  c.pixel(4, 10, gold);
  c.pixel(11, 10, dark);
  // Detalles y brasa central.
  c.pixel(5, 4, light);
  c.pixel(6, 4, light);
  c.pixel(5, 5, light);
  c.pixel(7, 6, ember);
  c.pixel(8, 7, ember);
  c.pixel(7, 8, ember);
  c.pixel(8, 6, ember);
  c.pixel(6, 7, ember);
  c.pixel(9, 7, ember);
  c.pixel(7, 9, ember);
  c.pixel(8, 8, ember);
  c.pixel(9, 8, ember);
  c.pixel(6, 8, ember);
  c.pixel(10, 9, dark);
  return c.buf;
}

mkdirSync(outDir, { recursive: true });
writeFileSync(join(outDir, 'ash_plate.png'), encodePng(buildAshPlate(), SIZE, SIZE));
writeFileSync(join(outDir, 'cacao_seal.png'), encodePng(buildCacaoSeal(), SIZE, SIZE));
writeFileSync(join(outDir, 'expedition_book.png'), encodePng(buildExpeditionBook(), SIZE, SIZE));
writeFileSync(join(outDir, 'seal_key.png'), encodePng(buildSealKey(), SIZE, SIZE));
writeFileSync(join(outDir, 'silk_reinforced.png'), encodePng(buildSilkReinforced(), SIZE, SIZE));
writeFileSync(join(outDir, 'enchanted_sailcloth.png'), encodePng(buildEnchantedSailcloth(), SIZE, SIZE));
writeFileSync(join(outDir, 'frost_core.png'), encodePng(buildFrostCore(), SIZE, SIZE));
writeFileSync(join(outDir, 'forgotten_core.png'), encodePng(buildForgottenCore(), SIZE, SIZE));
console.log('Texturas de objetos generadas en', outDir);
