// Genera la plantilla NBT del Fortaleza de Expedición para Minecraft 1.21.1.
// Uso: node tools/generate_camp.mjs
// Salida: src/main/resources/data/dubaichocolate_craft/structure/campamento/start.nbt
//
// El diseño es contenido propio. Es un campamento pequeño de superficie con
// tienda, hoguera, barriles y Mesa de Planos. El suelo está en y = 0.

import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';

const SX = 25;
const SY = 14;
const SZ = 37;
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

// Muro y suelo de hielo y piedra.
for (let z = 0; z < SZ; z++) {
  for (let x = 0; x < SX; x++) {
    for (let y = 0; y <= 11; y++) {
      const h = hash(x, y, z) % 100;
      let mat = 'minecraft:stone_bricks';
      if (y === 0) mat = h < 30 ? 'minecraft:packed_ice' : h < 45 ? 'minecraft:blue_ice' : 'minecraft:stone_bricks';
      else if (h < 12) mat = 'minecraft:deepslate_bricks';
      else if (h < 20) mat = 'minecraft:cracked_stone_bricks';
      set(x, y, z, mat);
    }
  }
}
// Entrada (z = 0..5) y salón (z = 6..17).
carve(11, 1, 0, 13, 4, 5);
carve(5, 1, 6, 19, 7, 17);
// Pasillo y muro con puerta de sello (z = 20).
carve(11, 1, 18, 13, 4, 19);
fill(5, 1, 20, 19, 7, 20, 'minecraft:stone_bricks');
fill(11, 1, 20, 13, 2, 20, sealDoor);
// Arena (z = 21..35).
carve(3, 1, 21, 21, 8, 35);
placeCore(12, 1, 3, 'fortaleza_escarcha');
placeChest(6, 1, 8, 'east', 'dubaichocolate_craft:chests/frost_t3');
placeChest(12, 1, 34, 'north', 'dubaichocolate_craft:chests/frost_boss');
// Braseros de alma en el salón y en la arena.
const BRAZIER = st('minecraft:soul_campfire', { facing: 'south', lit: 'true', signal_fire: 'false', waterlogged: 'false' });
set(7, 1, 9, BRAZIER); set(17, 1, 9, BRAZIER);
for (const [bx, bz] of [[5, 23], [19, 23], [5, 33], [19, 33]]) set(bx, 1, bz, BRAZIER);
// Pilares de hielo en la arena.
for (const [px, pz] of [[7, 25], [17, 25], [7, 31], [17, 31]]) {
  fill(px, 1, pz, px, 8, pz, 'minecraft:packed_ice');
  set(px, 4, pz, 'minecraft:blue_ice');
}
set(12, 7, 12, SOUL_LANTERN);
set(12, 7, 28, SOUL_LANTERN);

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
    case 6: {
      const b = Buffer.alloc(8);
      b.writeDoubleBE(value);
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
  dbl: (v) => ({ type: 6, value: v }),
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

const entities = [
  {
    pos: T.list(6, [10.5, 1.0, 14.5]),
    blockPos: T.list(3, [10, 1, 14]),
    nbt: T.compound({ id: T.str('dubaichocolate_craft:camp_merchant') }),
  },
];
const root = {
  size: T.list(3, [SX, SY, SZ]),
  entities: T.list(10, entities),
  blocks: T.list(10, blocks),
  palette: T.list(10, palette),
  DataVersion: T.int(DATA_VERSION),
};

const nbt = Buffer.concat([
  Buffer.from([10]),
  Buffer.from([0, 0]),
  encodeTag(T.compound(root)),
]);

const outPath = path.resolve('src/main/resources/data/dubaichocolate_craft/structure/fortaleza_escarcha/start.nbt');
fs.mkdirSync(path.dirname(outPath), { recursive: true });
fs.writeFileSync(outPath, zlib.gzipSync(nbt, { level: 9 }));
console.log(`Plantilla de la Fortaleza escrita en ${outPath}`);
console.log(`Tamaño: ${SX}x${SY}x${SZ}; bloques: ${blocks.length}; paleta: ${palette.length}.`);
