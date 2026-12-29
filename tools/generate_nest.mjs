// Genera la plantilla NBT del Nido de la Hilandera (T2) para Minecraft 1.21.1.
// Uso: node tools/generate_nest.mjs
// Salida: src/main/resources/data/dubaichocolate_craft/structure/nido_hilandera/start.nbt
//
// El diseño es contenido propio. Es una cueva subterránea: entrada al sur
// (z = 0), sala de capullos, cámara de huevos y arena colgante al norte.
// El suelo está en y = 0.

import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';

const SX = 31;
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
// 1. Capa de roca: cubo macizo de pizarra profunda.
// ---------------------------------------------------------------------------
for (let z = 0; z < SZ; z++) {
  for (let x = 0; x < SX; x++) {
    for (let y = 0; y <= 8; y++) {
      set(x, y, z, y === 0 ? FLOOR_MAT : y === 8 ? 'minecraft:deepslate' : WALL_MAT);
    }
  }
}

// ---------------------------------------------------------------------------
// 2. Entrada y sala inicial.
// ---------------------------------------------------------------------------
carve(12, 1, 1, 18, 6, 8);
carve(13, 1, 0, 17, 5, 1); // boca de entrada
placeCore(15, 1, 4, 'nido_hilandera');
set(12, 3, 2, SOUL_LANTERN);
set(18, 3, 2, SOUL_LANTERN);

// ---------------------------------------------------------------------------
// 3. Pasillo a la sala de capullos.
// ---------------------------------------------------------------------------
carve(14, 1, 9, 16, 4, 13);
set(14, 3, 11, COBWEB);
set(16, 3, 11, COBWEB);

// ---------------------------------------------------------------------------
// 4. Sala de capullos, con pilares y telas.
// ---------------------------------------------------------------------------
carve(6, 1, 14, 24, 6, 22);
for (const [px, pz] of [[9, 16], [21, 16], [9, 20], [21, 20]]) {
  fill(px, 1, pz, px, 6, pz, 'minecraft:deepslate_bricks');
  set(px, 4, pz, COBWEB);
}
// Capullos decorativos (lana gris y huesos).
for (const [cx, cz] of [[7, 15], [23, 15], [7, 21], [23, 21], [12, 18], [18, 18]]) {
  set(cx, 1, cz, 'minecraft:gray_wool');
  set(cx, 2, cz, 'minecraft:bone_block');
  set(cx, 3, cz, 'minecraft:gray_wool');
}
placeChest(7, 1, 20, 'east', 'dubaichocolate_craft:chests/nest_t2');
set(15, 5, 17, SOUL_LANTERN);
set(15, 5, 20, SOUL_LANTERN);

// ---------------------------------------------------------------------------
// 5. Pasillo a la cámara de huevos.
// ---------------------------------------------------------------------------
carve(14, 1, 23, 16, 4, 26);

// ---------------------------------------------------------------------------
// 6. Cámara de huevos.
// ---------------------------------------------------------------------------
carve(9, 1, 27, 21, 6, 33);
for (const [ex, ez] of [[11, 29], [19, 29], [11, 32], [19, 32], [15, 30]]) {
  set(ex, 1, ez, 'minecraft:white_wool');
  set(ex, 2, ez, 'minecraft:gray_wool');
}
set(15, 5, 28, SOUL_LANTERN);

// ---------------------------------------------------------------------------
// 7. Muro con puerta de sello y arena colgante del jefe.
// ---------------------------------------------------------------------------
carve(4, 1, 35, 26, 6, 39);
fill(14, 1, 34, 16, 2, 34, sealDoor);
// Pilares de la arena.
for (const [px, pz] of [[7, 36], [23, 36], [7, 38], [23, 38]]) {
  fill(px, 1, pz, px, 6, pz, 'minecraft:deepslate_bricks');
  set(px, 5, pz, COBWEB);
}
placeChest(15, 1, 38, 'north', 'dubaichocolate_craft:chests/nest_boss');
set(5, 5, 37, SOUL_LANTERN);
set(25, 5, 37, SOUL_LANTERN);

// Telas y huecos decorativos en el techo.
for (const [wx, wz] of [[10, 15], [20, 15], [10, 21], [20, 21], [12, 28], [18, 28], [10, 36], [20, 36]]) {
  set(wx, 6, wz, COBWEB);
}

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

// Comprobar que la entrada llega a las salas y a la arena.
function passable(x, z) {
  const floor = get(x, 0, z);
  if (floor === AIR || floor === VOID) return false;
  const door = get(x, 1, z).startsWith('dubaichocolate_craft:seal_door') || get(x, 1, z) === AIR;
  return door && (get(x, 2, z) === AIR || get(x, 2, z).startsWith('dubaichocolate_craft:seal_door'));
}
function reachable(start, goals) {
  const seen = new Set([`${start[0]},${start[1]}`]);
  const queue = [start];
  while (queue.length) {
    const [x, z] = queue.shift();
    for (const [dx, dz] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) {
      const nx = x + dx;
      const nz = z + dz;
      const key = `${nx},${nz}`;
      if (seen.has(key) || nx < 0 || nx >= SX || nz < 0 || nz >= SZ) continue;
      if (!passable(nx, nz)) continue;
      seen.add(key);
      queue.push([nx, nz]);
    }
  }
  return goals.filter((g) => !seen.has(`${g.pos[0]},${g.pos[1]}`)).map((g) => g.name);
}
const goals = [
  { name: 'capullos', pos: [15, 18] },
  { name: 'huevos', pos: [15, 31] },
  { name: 'arena', pos: [15, 37] },
];
const missing = reachable([15, 2], goals);
if (missing.length) {
  throw new Error(`Recorrido incompleto: faltan ${missing.join(', ')}`);
}

const outPath = path.resolve('src/main/resources/data/dubaichocolate_craft/structure/nido_hilandera/start.nbt');
fs.mkdirSync(path.dirname(outPath), { recursive: true });
fs.writeFileSync(outPath, zlib.gzipSync(nbt, { level: 9 }));
console.log(`Plantilla del Nido escrita en ${outPath}`);
console.log(`Tamaño: ${SX}x${SY}x${SZ}; bloques: ${blocks.length}; paleta: ${palette.length}; bytes: ${nbt.length}`);
console.log(`Cofres con botín: ${chestLoot.size}. Recorrido comprobado: entrada → capullos, huevos y arena.`);
