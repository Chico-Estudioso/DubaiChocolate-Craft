// Genera la plantilla NBT de la Ciudad de Obsidiana (T3, Nether) para Minecraft 1.21.1.
// Uso: node tools/generate_obsidian.mjs
// Salida: src/main/resources/data/dubaichocolate_craft/structure/ciudad_obsidiana/start.nbt
//
// El diseño es contenido propio. Es una fortaleza-ciudad del Nether con entrada
// (z = 0), plaza, dos distritos opcionales, puente sobre lava, sala del consejo
// y arena del jefe (z = 60). El suelo está en y = 0.

import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';

const SX = 37;
const SY = 14;
const SZ = 61;
const DATA_VERSION = 3955; // Minecraft 1.21.1

const VOID = 'minecraft:structure_void';
const AIR = 'minecraft:air';
const LAVA = 'minecraft:lava';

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
  if (h < 14) return 'minecraft:cracked_polished_blackstone_bricks';
  if (h < 26) return 'minecraft:polished_blackstone';
  if (h < 34) return 'minecraft:chiseled_polished_blackstone';
  return 'minecraft:polished_blackstone_bricks';
};
const WALL_MAT = (x, y, z) => {
  const h = hash(x, y, z) % 100;
  if (h < 8) return 'minecraft:gilded_blackstone';
  if (h < 18) return 'minecraft:cracked_polished_blackstone_bricks';
  if (h < 30) return 'minecraft:polished_blackstone_bricks';
  if (h < 42) return 'minecraft:blackstone';
  return 'minecraft:nether_bricks';
};

const SEAL_DOOR = st('dubaichocolate_craft:seal_door', { open: 'false' });
const SHROOMLIGHT = st('minecraft:shroomlight');
const BASALT = st('minecraft:basalt', { axis: 'y' });
const SOUL_LANTERN = st('minecraft:soul_lantern', { hanging: 'true', waterlogged: 'false' });
const chest = (facing) => st('minecraft:chest', { facing, type: 'single', waterlogged: 'false' });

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
// 1. Relleno macizo del bloque de la ciudad (muros y techo de piedra del Nether)
// ---------------------------------------------------------------------------
for (let z = 0; z < SZ; z++) {
  for (let x = 0; x < SX; x++) {
    for (let y = 0; y < SY; y++) {
      set(x, y, z, y === 0 ? FLOOR_MAT(x, y, z) : WALL_MAT(x, y, z));
    }
  }
}

// ---------------------------------------------------------------------------
// 2. Entrada (z = 0..4) y plaza (z = 5..17)
// ---------------------------------------------------------------------------
carve(16, 1, 0, 20, 4, 4);
// Marco de basalto de la puerta principal.
fill(15, 1, 0, 15, 5, 0, BASALT);
fill(21, 1, 0, 21, 5, 0, BASALT);
fill(16, 5, 0, 20, 5, 0, BASALT);
set(18, 4, 0, SHROOMLIGHT);
carve(6, 1, 5, 30, 7, 17);
// Suelo de la plaza: camino central de ladrillo pulido.
for (let z = 5; z <= 17; z++) {
  for (let x = 15; x <= 21; x++) {
    set(x, 0, z, (x + z) % 2 === 0 ? 'minecraft:polished_blackstone_bricks' : 'minecraft:chiseled_polished_blackstone');
  }
}
// Columnas de basalto de la plaza.
for (const [px, pz] of [[8, 7], [28, 7], [8, 15], [28, 15]]) {
  fill(px, 1, pz, px, 7, pz, BASALT);
  set(px, 7, pz, SHROOMLIGHT);
}
for (const [lx, lz] of [[18, 9], [18, 13]]) {
  set(lx, 7, lz, SHROOMLIGHT);
}
// Brasas decorativas en las esquinas de la plaza.
set(9, 1, 8, 'minecraft:gilded_blackstone');
set(27, 1, 8, 'minecraft:gilded_blackstone');
set(9, 1, 14, 'minecraft:gilded_blackstone');
set(27, 1, 14, 'minecraft:gilded_blackstone');

// ---------------------------------------------------------------------------
// 3. Distritos opcionales (oeste y este)
// ---------------------------------------------------------------------------
// Distrito oeste: cuartel.
carve(1, 1, 6, 5, 5, 14);
carve(6, 1, 9, 6, 3, 10);
placeChest(2, 1, 8, 'east', 'dubaichocolate_craft:chests/obsidian_t3');
set(2, 5, 6, SHROOMLIGHT);
set(4, 1, 13, 'minecraft:chiseled_polished_blackstone');
// Distrito este: tesorería.
carve(31, 1, 6, 35, 5, 14);
carve(30, 1, 9, 30, 3, 10);
placeChest(34, 1, 8, 'west', 'dubaichocolate_craft:chests/obsidian_t3');
set(34, 5, 6, SHROOMLIGHT);
set(32, 1, 13, 'minecraft:gilded_blackstone');

// ---------------------------------------------------------------------------
// 4. Puente sobre lava (z = 18..26)
// ---------------------------------------------------------------------------
carve(8, 1, 18, 28, 9, 26);
// Fosa de lava a ambos lados del puente.
for (let z = 18; z <= 26; z++) {
  for (const x of [...Array(7).keys()].map((i) => i + 8).concat([...Array(7).keys()].map((i) => i + 22))) {
    set(x, 0, z, LAVA);
  }
  // Pasarela central de 7 bloques de ancho.
  for (let x = 15; x <= 21; x++) {
    set(x, 0, z, (x === 15 || x === 21)
      ? 'minecraft:chiseled_polished_blackstone'
      : ((x + z) % 2 === 0 ? 'minecraft:polished_blackstone_bricks' : 'minecraft:polished_blackstone'));
  }
}
// Barandillas de piedra pulida.
fill(14, 1, 18, 14, 2, 26, 'minecraft:polished_blackstone_bricks');
fill(22, 1, 18, 22, 2, 26, 'minecraft:polished_blackstone_bricks');
// Pilares de basalto nacidos de la lava.
for (const [px, pz] of [[9, 20], [9, 24], [27, 20], [27, 24]]) {
  fill(px, 1, pz, px, 9, pz, BASALT);
  set(px, 5, pz, SHROOMLIGHT);
}

// ---------------------------------------------------------------------------
// 5. Sala del consejo (z = 27..38)
// ---------------------------------------------------------------------------
carve(5, 1, 27, 31, 9, 38);
// Pilares de obsidiana con luz.
for (const [px, pz] of [[8, 30], [8, 35], [28, 30], [28, 35]]) {
  fill(px, 1, pz, px, 8, pz, 'minecraft:obsidian');
  set(px, 8, pz, SHROOMLIGHT);
}
for (const [lx, lz] of [[18, 30], [18, 36]]) {
  set(lx, 9, lz, SOUL_LANTERN);
}
set(18, 1, 37, 'minecraft:chiseled_polished_blackstone');
placeCore(18, 1, 3, 'ciudad_obsidiana');

// ---------------------------------------------------------------------------
// 6. Muro con puerta de sello (z = 39)
// ---------------------------------------------------------------------------
fill(5, 1, 39, 31, 9, 39, 'minecraft:nether_bricks');
fill(17, 1, 39, 19, 2, 39, SEAL_DOOR);
fill(16, 1, 39, 16, 3, 39, 'minecraft:chiseled_polished_blackstone');
fill(20, 1, 39, 20, 3, 39, 'minecraft:chiseled_polished_blackstone');
fill(17, 3, 39, 19, 3, 39, 'minecraft:chiseled_polished_blackstone');

// ---------------------------------------------------------------------------
// 7. Arena del jefe (z = 40..60)
// ---------------------------------------------------------------------------
carve(4, 1, 40, 32, 10, 60);
// Canales de lava en los bordes laterales, fuera del área de combate.
for (let z = 42; z <= 59; z++) {
  set(4, 0, z, LAVA);
  set(32, 0, z, LAVA);
}
// Pilares de obsidiana (2x2) como cobertura.
for (const [px, pz] of [[8, 43], [27, 43], [8, 56], [27, 56]]) {
  fill(px, 1, pz, px + 1, 8, pz + 1, 'minecraft:obsidian');
  fill(px, 9, pz, px + 1, 9, pz + 1, 'minecraft:gilded_blackstone');
}
// Línea central de luz en el techo y en el suelo.
for (const lz of [45, 50, 55]) {
  set(18, 10, lz, SHROOMLIGHT);
}
set(18, 0, 50, 'minecraft:chiseled_polished_blackstone');
set(9, 1, 42, 'minecraft:gilded_blackstone');
set(27, 1, 42, 'minecraft:gilded_blackstone');
set(9, 1, 58, 'minecraft:gilded_blackstone');
set(27, 1, 58, 'minecraft:gilded_blackstone');
placeChest(18, 1, 58, 'north', 'dubaichocolate_craft:chests/obsidian_boss');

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
  long: (v) => ({ type: 4, value: v }),
  str: (v) => ({ type: 8, value: v }),
  compound: (v) => ({ type: 10, value: v }),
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

// ---------------------------------------------------------------------------
// 9. Comprobar recorrido principal (BFS; la puerta de sello cuenta como paso)
// ---------------------------------------------------------------------------
function passable(x, z) {
  const floor = get(x, 0, z);
  if (floor === AIR || floor === VOID || floor === LAVA) return false;
  const a = get(x, 1, z);
  const b = get(x, 2, z);
  const open = (s) => s === AIR || s.startsWith('dubaichocolate_craft:seal_door');
  return open(a) && open(b);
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
  return goals.filter((goal) => !seen.has(`${goal.pos[0]},${goal.pos[1]}`)).map((goal) => goal.name);
}

const goals = [
  { name: 'plaza', pos: [18, 10] },
  { name: 'distrito oeste', pos: [3, 10] },
  { name: 'distrito este', pos: [33, 10] },
  { name: 'puente', pos: [18, 22] },
  { name: 'sala del consejo', pos: [18, 33] },
  { name: 'arena', pos: [18, 50] },
];
const unreachable = reachable([18, 0], goals);
if (unreachable.length) {
  console.error('ERROR: zonas no alcanzables desde la entrada:', unreachable);
  process.exit(1);
}

const outPath = path.resolve('src/main/resources/data/dubaichocolate_craft/structure/ciudad_obsidiana/start.nbt');
fs.mkdirSync(path.dirname(outPath), { recursive: true });
fs.writeFileSync(outPath, zlib.gzipSync(nbt, { level: 9 }));

console.log(`Plantilla de la Ciudad de Obsidiana escrita en ${outPath}`);
console.log(`Tamaño: ${SX}x${SY}x${SZ}; bloques: ${blocks.length}; paleta: ${palette.length}.`);
console.log('Recorrido comprobado: entrada → plaza, distritos, puente, sala del consejo y arena.');
