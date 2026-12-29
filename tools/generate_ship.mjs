// Genera la plantilla NBT de La Presa Dorada (T2) para Minecraft 1.21.1.
// Uso: node tools/generate_ship.mjs
// Salida: src/main/resources/data/dubaichocolate_craft/structure/presa_dorada/start.nbt
//
// El diseño es contenido propio. Es un barco pirata: proa al sur (z = 0),
// cubierta principal, bodega con escalera, puerta de sello y arena en popa.
// El suelo del casco está en y = 0.

import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';

const SX = 19;
const SY = 12;
const SZ = 41;
const DATA_VERSION = 3955; // Minecraft 1.21.1

const VOID = 'minecraft:structure_void';
const AIR = 'minecraft:air';

function st(name, props = null) {
  if (!props) return name;
  const keys = Object.keys(props).sort();
  return `${name}{${keys.map((k) => `${k}=${props[k]}`).join(',')}}`;
}

const grid = new Array(SX * SY * SZ).fill(VOID);
const index = (x, y, z) => (y * SZ + z) * SX + x;

function set(x, y, z, state) {
  if (x < 0 || x >= SX || y < 0 || y >= SY || z < 0 || z >= SZ) {
    throw new Error(`Bloque fuera de límites: ${x},${y},${z}`);
  }
  grid[index(x, y, z)] = typeof state === 'function' ? state(x, y, z) : state;
}

function get(x, y, z) {
  return grid[index(x, y, z)];
}

function fill(x1, y1, z1, x2, y2, z2, state) {
  for (let y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
    for (let z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
      for (let x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
        set(x, y, z, state);
      }
    }
  }
}

function carve(x1, y1, z1, x2, y2, z2) {
  fill(x1, y1, z1, x2, y2, z2, AIR);
}

function hash(x, y, z) {
  let h = (x * 374761393) ^ (y * 668265263) ^ (z * 1274126177);
  h = Math.imul(h ^ (h >>> 13), 1274126177);
  return (h ^ (h >>> 16)) >>> 0;
}

const FLOOR_MAT = (x, y, z) => {
  const h = hash(x, y, z) % 100;
  if (h < 14) return 'minecraft:cracked_deepslate_tiles';
  if (h < 26) return 'minecraft:deepslate_tiles';
  if (h < 34) return 'minecraft:gray_wool';
  return 'minecraft:deepslate_bricks';
};
const WALL_MAT = (x, y, z) => {
  const h = hash(x, y, z) % 100;
  if (h < 10) return 'minecraft:cobbled_deepslate';
  if (h < 18) return 'minecraft:deepslate_bricks';
  return 'minecraft:deepslate';
};

const COBWEB = st('minecraft:cobweb');
const SOUL_LANTERN = st('minecraft:soul_lantern', { hanging: 'true', waterlogged: 'false' });
const chest = (facing) => st('minecraft:chest', { facing, type: 'single', waterlogged: 'false' });
const sealDoor = st('dubaichocolate_craft:seal_door', { open: 'false' });

const chestLoot = new Map();
function placeChest(x, y, z, facing, lootTable) {
  set(x, y, z, chest(facing));
  chestLoot.set(`${x},${y},${z}`, lootTable);
}

const coreFamily = new Map();
function placeCore(x, y, z, family) {
  set(x, y, z, 'dubaichocolate_craft:expedition_core');
  coreFamily.set(`${x},${y},${z}`, family);
}

// ---------------------------------------------------------------------------
// 1. Casco y cubierta
// ---------------------------------------------------------------------------
const HULL = (x, y, z) => (hash(x, y, z) % 100 < 14 ? 'minecraft:dark_oak_planks' : 'minecraft:spruce_planks');
const ladder = (facing) => st('minecraft:ladder', { facing, waterlogged: 'false' });
// Fondo del casco.
fill(1, 0, 0, 17, 0, 40, 'minecraft:dark_oak_planks');
// Laterales y extremos (y = 1..6).
fill(1, 1, 0, 1, 6, 40, HULL);
fill(17, 1, 0, 17, 6, 40, HULL);
fill(1, 1, 0, 17, 6, 0, HULL);
fill(1, 1, 40, 17, 6, 40, HULL);
// Cubierta principal en y = 4.
fill(1, 4, 0, 17, 4, 40, 'minecraft:spruce_planks');
// Aire sobre la cubierta (y = 5..9) dentro de los laterales.
carve(2, 5, 1, 16, 9, 39);
// Proa y popa altas: parapetos y arena.
fill(1, 5, 0, 1, 8, 0, HULL);
fill(17, 5, 0, 17, 8, 0, HULL);
fill(1, 5, 0, 17, 8, 0, HULL);
carve(2, 5, 1, 16, 8, 1);

// ---------------------------------------------------------------------------
// 2. Bodega y escalera
// ---------------------------------------------------------------------------
carve(2, 1, 10, 16, 3, 24);
// Escalera de 1x1 en (9, 1..4, 10) pegada al muro de z = 9.
fill(9, 1, 10, 9, 4, 10, ladder('south'));
set(9, 4, 11, 'minecraft:spruce_planks');
// Cajas y barriles en la bodega.
placeChest(3, 1, 14, 'east', 'dubaichocolate_craft:chests/galley_t2');
for (const [bx, bz] of [[13, 12], [14, 20], [4, 22]]) {
  set(bx, 1, bz, st('minecraft:barrel', { facing: 'up', open: 'false' }));
}

// ---------------------------------------------------------------------------
// 3. Cubierta principal
// ---------------------------------------------------------------------------
placeCore(9, 5, 3, 'presa_dorada');
for (const [bx, bz] of [[4, 12], [14, 12]]) {
  set(bx, 5, bz, st('minecraft:barrel', { facing: 'up', open: 'false' }));
}
set(5, 5, 5, st('minecraft:spruce_fence', { waterlogged: 'false' }));
set(13, 5, 5, st('minecraft:spruce_fence', { waterlogged: 'false' }));
set(1, 8, 20, SOUL_LANTERN);
set(17, 8, 20, SOUL_LANTERN);

// ---------------------------------------------------------------------------
// 4. Muro con puerta de sello y arena de popa
// ---------------------------------------------------------------------------
fill(2, 5, 26, 16, 9, 26, HULL);
fill(9, 5, 26, 10, 6, 26, sealDoor);
// Parapetos de la arena.
fill(1, 7, 26, 1, 9, 40, HULL);
fill(17, 7, 26, 17, 9, 40, HULL);
fill(1, 7, 40, 17, 9, 40, HULL);
for (const [px, pz] of [[5, 30], [13, 30], [5, 36], [13, 36]]) {
  fill(px, 5, pz, px, 9, pz, 'minecraft:dark_oak_log');
}
placeChest(9, 5, 38, 'north', 'dubaichocolate_craft:chests/galley_boss');
set(2, 8, 37, SOUL_LANTERN);
set(16, 8, 37, SOUL_LANTERN);

// ---------------------------------------------------------------------------
// 8. Exportar NBT
// ---------------------------------------------------------------------------
function encodeTag(tag) {
  const { type, value } = tag;
  switch (type) {
    case 1:
      return Buffer.from([value & 0xff]);
    case 2: {
      const b = Buffer.alloc(2);
      b.writeInt16BE(value);
      return b;
    }
    case 3: {
      const b = Buffer.alloc(4);
      b.writeInt32BE(value);
      return b;
    }
    case 4: {
      const b = Buffer.alloc(8);
      b.writeBigInt64BE(BigInt(value));
      return b;
    }
    case 8: {
      const s = Buffer.from(value, 'utf8');
      const len = Buffer.alloc(2);
      len.writeUInt16BE(s.length);
      return Buffer.concat([len, s]);
    }
    case 9: {
      const { elemType, items } = value;
      const len = Buffer.alloc(4);
      len.writeInt32BE(items.length);
      const parts = [Buffer.from([elemType]), len];
      for (const item of items) {
        parts.push(encodeTag({ type: elemType, value: item }));
      }
      return Buffer.concat(parts);
    }
    case 10: {
      const parts = [];
      for (const [key, child] of Object.entries(value)) {
        const keyBuf = Buffer.from(key, 'utf8');
        const keyLen = Buffer.alloc(2);
        keyLen.writeUInt16BE(keyBuf.length);
        parts.push(Buffer.from([child.type]), keyLen, keyBuf, encodeTag(child));
      }
      parts.push(Buffer.from([0]));
      return Buffer.concat(parts);
    }
    default:
      throw new Error(`Tipo NBT no soportado: ${type}`);
  }
}

const T = {
  int: (v) => ({ type: 3, value: v }),
  str: (v) => ({ type: 8, value: v }),
  compound: (v) => ({ type: 10, value: v }),
  long: (v) => ({ type: 4, value: v }),
  list: (elemType, items) => ({ type: 9, value: { elemType, items } }),
};

const palette = [];
const paletteIndex = new Map();
const blocks = [];

function paletteId(state) {
  if (paletteIndex.has(state)) return paletteIndex.get(state);
  const open = state.indexOf('{');
  let entry;
  if (open === -1) {
    entry = { Name: T.str(state) };
  } else {
    const name = state.slice(0, open);
    const raw = state.slice(open + 1, -1);
    const props = {};
    for (const pair of raw.split(',')) {
      const [k, v] = pair.split('=');
      props[k] = T.str(v);
    }
    entry = { Name: T.str(name), Properties: T.compound(props) };
  }
  const id = palette.length;
  palette.push(entry);
  paletteIndex.set(state, id);
  return id;
}

for (let z = 0; z < SZ; z++) {
  for (let y = 0; y < SY; y++) {
    for (let x = 0; x < SX; x++) {
      const state = grid[index(x, y, z)];
      if (state === VOID) continue;
      const entry = {
        pos: T.list(3, [x, y, z]),
        state: T.int(paletteId(state)),
      };
      const loot = chestLoot.get(`${x},${y},${z}`);
      if (loot) {
        entry.nbt = T.compound({
          id: T.str('minecraft:chest'),
          components: T.compound({
            'minecraft:container_loot': T.compound({
              loot_table: T.str(loot),
              seed: T.long(0),
            }),
          }),
        });
      }
      const core = coreFamily.get(`${x},${y},${z}`);
      if (core) {
        entry.nbt = T.compound({
          id: T.str('dubaichocolate_craft:expedition_core'),
          family: T.str(core),
        });
      }
      blocks.push(entry);
    }
  }
}

const root = {
  size: T.list(3, [SX, SY, SZ]),
  entities: T.list(10, []),
  blocks: T.list(10, blocks),
  palette: T.list(10, palette),
  DataVersion: T.int(DATA_VERSION),
};

const nbt = Buffer.concat([
  Buffer.from([10]),
  Buffer.from([0, 0]),
  encodeTag(T.compound(root)),
]);

const outPath = path.resolve('src/main/resources/data/dubaichocolate_craft/structure/presa_dorada/start.nbt');
fs.mkdirSync(path.dirname(outPath), { recursive: true });
fs.writeFileSync(outPath, zlib.gzipSync(nbt, { level: 9 }));
console.log(`Plantilla de La Presa Dorada escrita en ${outPath}`);
console.log(`Tamaño: ${SX}x${SY}x${SZ}; bloques: ${blocks.length}; paleta: ${palette.length}; bytes: ${nbt.length}`);
console.log(`Cofres con botín: ${chestLoot.size}.`);
