// Genera la plantilla NBT del Campamento de Expedición para Minecraft 1.21.1.
// Uso: node tools/generate_camp.mjs
// Salida: src/main/resources/data/dubaichocolate_craft/structure/campamento/start.nbt
//
// El diseño es contenido propio. Es un campamento pequeño de superficie con
// tienda, hoguera, barriles y Mesa de Planos. El suelo está en y = 0.

import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';

const SX = 21;
const SY = 8;
const SZ = 21;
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
// 1. Suelo del campamento
// ---------------------------------------------------------------------------
fill(2, 0, 2, 18, 0, 18, 'minecraft:dirt_path');
fill(5, 0, 5, 15, 0, 15, 'minecraft:oak_planks');

// ---------------------------------------------------------------------------
// 2. Tienda de campaña
// ---------------------------------------------------------------------------
for (const [px, pz] of [[4, 4], [4, 12], [12, 4], [12, 12]]) {
  fill(px, 1, pz, px, 4, pz, 'minecraft:dark_oak_log');
}
fill(4, 5, 4, 12, 5, 12, 'minecraft:red_wool');
// Entrada abierta al sur.
carve(7, 1, 12, 9, 3, 12);

// ---------------------------------------------------------------------------
// 3. Hoguera, barriles y Mesa de Planos
// ---------------------------------------------------------------------------
set(15, 1, 10, st('minecraft:campfire', { facing: 'south', lit: 'true', signal_fire: 'false', waterlogged: 'false' }));
set(16, 1, 6, st('minecraft:barrel', { facing: 'up', open: 'false' }));
set(16, 1, 7, st('minecraft:barrel', { facing: 'up', open: 'false' }));
set(7, 1, 11, 'dubaichocolate_craft:camp_table');
set(8, 4, 8, SOUL_LANTERN);
set(4, 5, 4, st('minecraft:lantern', { hanging: 'true', waterlogged: 'false' }));
set(12, 5, 12, st('minecraft:lantern', { hanging: 'true', waterlogged: 'false' }));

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

const outPath = path.resolve('src/main/resources/data/dubaichocolate_craft/structure/campamento/start.nbt');
fs.mkdirSync(path.dirname(outPath), { recursive: true });
fs.writeFileSync(outPath, zlib.gzipSync(nbt, { level: 9 }));
console.log(`Plantilla del Campamento escrita en ${outPath}`);
console.log(`Tamaño: ${SX}x${SY}x${SZ}; bloques: ${blocks.length}; paleta: ${palette.length}; bytes: ${nbt.length}`);
