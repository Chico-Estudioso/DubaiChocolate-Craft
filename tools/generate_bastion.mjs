// Genera la plantilla NBT del Bastión del Alba (T1) para Minecraft 1.21.1.
// Uso: node tools/generate_bastion.mjs
// Salida: src/main/resources/data/dubaichocolate_craft/structure/bastion_alba/start.nbt
//
// El diseño es contenido propio. La orientación base es entrada al sur (z = 0)
// y arena del jefe al norte (z = 44). El suelo está en y = 0.

import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';

const SX = 33;
const SY = 13;
const SZ = 45;
const DATA_VERSION = 3955; // Minecraft 1.21.1

const VOID = 'minecraft:structure_void';
const AIR = 'minecraft:air';

function st(name, props = null) {
  if (!props) return name;
  const keys = Object.keys(props).sort();
  return `${name}{${keys.map((k) => `${k}=${props[k]}`).join(',')}}`;
}

const TORCH = st('minecraft:torch');
const wallTorch = (facing) => st('minecraft:wall_torch', { facing });
const lantern = (hanging) => st('minecraft:lantern', { hanging: String(hanging), waterlogged: 'false' });
const banner = (color, facing) => st(`minecraft:${color}_wall_banner`, { facing });
const CAMPFIRE = st('minecraft:campfire', { facing: 'south', lit: 'true', signal_fire: 'false', waterlogged: 'false' });
const BARREL = st('minecraft:barrel', { facing: 'up', open: 'false' });
const ANVIL = st('minecraft:anvil', { facing: 'north' });
const chest = (facing) => st('minecraft:chest', { facing, type: 'single', waterlogged: 'false' });

// Cofres con botín: posición -> tabla de botín del bloque.
const chestLoot = new Map();

// Núcleo de Expedición: posición -> familia.
const coreFamily = new Map();
function placeCore(x, y, z, family) {
  set(x, y, z, 'dubaichocolate_craft:expedition_core');
  coreFamily.set(`${x},${y},${z}`, family);
}
function placeChest(x, y, z, facing, lootTable) {
  set(x, y, z, chest(facing));
  chestLoot.set(`${x},${y},${z}`, lootTable);
}

// Ruido determinista para mezclar materiales sin azar real.
function hash(x, y, z) {
  let h = (x * 73856093) ^ (y * 19349663) ^ (z * 83492791);
  h = Math.imul(h ^ (h >>> 13), 1274126177);
  return (h ^ (h >>> 16)) >>> 0;
}

function wallMat(x, y, z) {
  const h = hash(x, y, z) % 100;
  if (y <= 2 && h < 24) return 'minecraft:mossy_stone_bricks';
  if (h < 14) return 'minecraft:cracked_stone_bricks';
  if (h < 22) return 'minecraft:mossy_stone_bricks';
  return 'minecraft:stone_bricks';
}

function floorMat(x, z) {
  const h = hash(x, 91, z) % 100;
  if (h < 18) return 'minecraft:mossy_stone_bricks';
  if (h < 32) return 'minecraft:cracked_stone_bricks';
  if (h < 40) return 'minecraft:andesite';
  return 'minecraft:stone_bricks';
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

// ---------------------------------------------------------------------------
// 1. Suelos (y = 0)
// ---------------------------------------------------------------------------
for (let z = 2; z <= 18; z++) {
  for (let x = 2; x <= 30; x++) {
    let mat;
    if (x >= 13 && x <= 19) {
      mat = (x === 13 || x === 19) ? 'minecraft:chiseled_stone_bricks' : 'minecraft:stone_bricks';
    } else {
      mat = floorMat(x, z);
    }
    set(x, 0, z, mat);
  }
}
fill(14, 0, 0, 18, 0, 1, 'minecraft:stone_bricks');

// Salas laterales: suelo de tablas.
fill(2, 0, 7, 9, 0, 14, 'minecraft:oak_planks');
fill(23, 0, 7, 30, 0, 14, 'minecraft:oak_planks');

// Pasillo.
for (let z = 21; z <= 30; z++) {
  for (let x = 12; x <= 20; x++) {
    set(x, 0, z, floorMat(x, z));
  }
}

// Arena.
for (let z = 31; z <= 44; z++) {
  for (let x = 3; x <= 29; x++) {
    let mat = floorMat(x, z);
    if ((x === 16 && z >= 32 && z <= 43) || (z === 37 && x >= 4 && x <= 28)) {
      mat = 'minecraft:chiseled_stone_bricks';
    }
    set(x, 0, z, mat);
  }
}

// ---------------------------------------------------------------------------
// 2. Muros exteriores, torres y patio
// ---------------------------------------------------------------------------
// Muro de fachada (z = 0..1).
fill(0, 0, 0, 32, 6, 1, wallMat);
// Puerta principal.
carve(14, 1, 0, 18, 4, 1);
// Marco de la puerta principal.
fill(13, 1, 0, 13, 5, 1, 'minecraft:chiseled_stone_bricks');
fill(19, 1, 0, 19, 5, 1, 'minecraft:chiseled_stone_bricks');
fill(14, 5, 0, 18, 5, 1, 'minecraft:chiseled_stone_bricks');

// Muros laterales del patio (x = 0..1 y x = 31..32, z = 0..19).
fill(0, 0, 0, 1, 6, 19, wallMat);
fill(31, 0, 0, 32, 6, 19, wallMat);

// Almenas del muro de fachada y de los laterales.
for (let x = 0; x <= 32; x += 2) {
  set(x, 7, 0, wallMat(x, 7, 0));
}
for (let z = 2; z <= 18; z += 2) {
  set(0, 7, z, wallMat(0, 7, z));
  set(32, 7, z, wallMat(32, 7, z));
}

// Torres de esquina: macizas hasta y = 9, plataforma en y = 10.
function tower(x1, z1, x2, z2) {
  fill(x1, 0, z1, x2, 9, z2, wallMat);
  fill(x1, 10, z1, x2, 10, z2, 'minecraft:stone_bricks');
  for (let z = z1; z <= z2; z++) {
    for (let x = x1; x <= x2; x++) {
      const edge = x === x1 || x === x2 || z === z1 || z === z2;
      const corner = (x === x1 || x === x2) && (z === z1 || z === z2);
      if (edge && (corner || (x + z) % 2 === 0)) {
        set(x, 11, z, 'minecraft:stone_bricks');
      }
    }
  }
  const cx = (x1 + x2) / 2;
  const cz = (z1 + z2) / 2;
  set(cx, 11, cz, lantern(false));
  set(x1, 12, z1, TORCH);
  set(x2, 12, z2, TORCH);
  // Franja de remate en la base y en la cornisa.
  fill(x1, 8, z1, x2, 8, z2, 'minecraft:chiseled_stone_bricks');
}
tower(0, 0, 4, 4);
tower(28, 0, 32, 4);

// Atrio del patio: aire limpio alrededor de las torres.
carve(5, 1, 2, 27, 12, 4);
carve(2, 1, 5, 30, 12, 18);

// ---------------------------------------------------------------------------
// 3. Salas laterales opcionales
// ---------------------------------------------------------------------------
function room(x1, z1, x2, z2, doorX, doorZ1, doorZ2, doorSide) {
  // Muros perimetrales (y = 1..4).
  fill(x1, 1, z1, x2, 4, z1, wallMat);
  fill(x1, 1, z2, x2, 4, z2, wallMat);
  fill(x1, 1, z1, x1, 4, z2, wallMat);
  fill(x2, 1, z1, x2, 4, z2, wallMat);
  // Interior vacío.
  carve(x1 + 1, 1, z1 + 1, x2 - 1, 4, z2 - 1);
  // Tejado: borde de piedra y tablas dentro.
  fill(x1, 5, z1, x2, 5, z2, 'minecraft:stone_bricks');
  fill(x1 + 1, 5, z1 + 1, x2 - 1, 5, z2 - 1, 'minecraft:oak_planks');
  // Puerta.
  if (doorSide === 'east' || doorSide === 'west') {
    fill(doorX, 1, doorZ1, doorX, 2, doorZ2, AIR);
  } else {
    fill(doorZ1, 1, doorX, doorZ2, 2, doorX, AIR);
  }
}

// Oeste: cocina.
room(2, 7, 9, 14, 9, 10, 11, 'east');
set(4, 1, 10, 'minecraft:crafting_table');
set(5, 1, 11, CAMPFIRE);
set(8, 1, 8, BARREL);
set(8, 1, 13, BARREL);
set(8, 2, 13, BARREL);
set(3, 3, 9, wallTorch('east'));
set(3, 3, 12, wallTorch('east'));
set(6, 3, 8, wallTorch('south'));
placeChest(3, 1, 8, 'east', 'dubaichocolate_craft:chests/bastion_t1');

// Este: armería.
room(23, 7, 30, 14, 23, 10, 11, 'west');
set(29, 1, 8, 'minecraft:smithing_table');
set(28, 1, 11, ANVIL);
set(24, 1, 8, BARREL);
set(24, 1, 13, BARREL);
set(24, 2, 13, BARREL);
set(29, 3, 9, wallTorch('west'));
set(29, 3, 12, wallTorch('west'));
set(26, 3, 8, wallTorch('south'));
placeChest(29, 1, 13, 'west', 'dubaichocolate_craft:chests/bastion_t1');

// Banderas sobre las puertas de las salas.
set(10, 4, 10, banner('red', 'east'));
set(22, 4, 10, banner('red', 'west'));

// Banderas y luces del patio.
set(2, 4, 5, banner('red', 'east'));
set(30, 4, 5, banner('red', 'west'));
set(2, 3, 5, wallTorch('east'));
set(30, 3, 5, wallTorch('west'));
set(2, 3, 16, wallTorch('east'));
set(30, 3, 16, wallTorch('west'));
set(12, 3, 2, wallTorch('south'));
set(20, 3, 2, wallTorch('south'));
set(6, 1, 17, lantern(false));
set(26, 1, 17, lantern(false));

// ---------------------------------------------------------------------------
// 4. Muro interior (z = 19..20) con paso al pasillo
// ---------------------------------------------------------------------------
fill(0, 0, 19, 32, 6, 20, wallMat);
for (let x = 2; x <= 30; x += 2) {
  set(x, 7, 19, wallMat(x, 7, 19));
}
carve(14, 1, 19, 18, 4, 20);
fill(13, 1, 19, 13, 5, 20, 'minecraft:chiseled_stone_bricks');
fill(19, 1, 19, 19, 5, 20, 'minecraft:chiseled_stone_bricks');
fill(14, 5, 19, 18, 5, 20, 'minecraft:chiseled_stone_bricks');
// Banderas y luces en el lado del patio.
set(10, 4, 18, banner('red', 'north'));
set(22, 4, 18, banner('red', 'north'));
set(16, 5, 18, banner('orange', 'north'));
set(12, 3, 18, wallTorch('north'));
set(20, 3, 18, wallTorch('north'));

// ---------------------------------------------------------------------------
// 5. Pasillo de la llave (z = 21..30, x = 12..20)
// ---------------------------------------------------------------------------
fill(12, 0, 21, 12, 6, 30, wallMat);
fill(20, 0, 21, 20, 6, 30, wallMat);
fill(12, 6, 21, 20, 6, 30, 'minecraft:stone_bricks');
// Remates de piedra tallada en las esquinas del pasillo.
for (let z = 21; z <= 30; z += 3) {
  set(12, 3, z, 'minecraft:chiseled_stone_bricks');
  set(20, 3, z, 'minecraft:chiseled_stone_bricks');
}
carve(13, 1, 21, 19, 5, 30);
set(13, 3, 23, wallTorch('east'));
set(13, 3, 27, wallTorch('east'));
set(19, 3, 25, wallTorch('west'));
set(19, 3, 29, wallTorch('west'));
set(16, 5, 24, lantern(true));
set(16, 5, 28, lantern(true));

// ---------------------------------------------------------------------------
// 6. Arena del jefe (z = 31..44)
// ---------------------------------------------------------------------------
// Muros.
fill(3, 0, 31, 29, 8, 31, wallMat);
fill(3, 0, 44, 29, 8, 44, wallMat);
fill(3, 0, 31, 3, 8, 44, wallMat);
fill(29, 0, 31, 29, 8, 44, wallMat);
// Interior y cielo abierto.
carve(4, 1, 32, 28, 12, 43);
// Puerta desde el pasillo.
carve(14, 1, 31, 18, 4, 31);
fill(13, 1, 31, 13, 5, 31, 'minecraft:chiseled_stone_bricks');
fill(19, 1, 31, 19, 5, 31, 'minecraft:chiseled_stone_bricks');
fill(14, 5, 31, 18, 5, 31, 'minecraft:chiseled_stone_bricks');
// Brecha trasera (se puede abrir para volver): tablones en la pared norte.
fill(15, 1, 44, 17, 3, 44, 'minecraft:oak_planks');

// Almenas de la arena.
for (let z = 31; z <= 44; z++) {
  for (const x of [3, 29]) {
    const corner = z === 31 || z === 44;
    if (corner || (x + z) % 2 === 0) set(x, 9, z, wallMat(x, 9, z));
  }
}
for (let x = 3; x <= 29; x++) {
  for (const z of [31, 44]) {
    const corner = x === 3 || x === 29;
    if (corner || (x + z) % 2 === 0) set(x, 9, z, wallMat(x, 9, z));
  }
}

// Cuatro pilares de cobertura (2x2) con linterna arriba.
for (const [px, pz] of [[8, 34], [23, 34], [8, 40], [23, 40]]) {
  fill(px, 1, pz, px + 1, 5, pz + 1, 'minecraft:stone_bricks');
  fill(px, 6, pz, px + 1, 6, pz + 1, 'minecraft:chiseled_stone_bricks');
  set(px, 7, pz, lantern(false));
}

// Luces en las esquinas interiores de la arena.
set(5, 1, 33, lantern(false));
set(27, 1, 33, lantern(false));
set(5, 1, 42, lantern(false));
set(27, 1, 42, lantern(false));

// Núcleo de Expedición en la entrada del patio.
placeCore(16, 1, 4, 'bastion_alba');

// Cofre del jefe al fondo de la arena, junto a la brecha trasera.
placeChest(16, 1, 43, 'north', 'dubaichocolate_craft:chests/bastion_boss');

// ---------------------------------------------------------------------------
// 7. Exportar NBT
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
  Buffer.from([0, 0]), // nombre raíz vacío
  encodeTag(T.compound(root)),
]);

// ---------------------------------------------------------------------------
// 8. Comprobar recorrido principal (BFS) y datos básicos
// ---------------------------------------------------------------------------
function passable(x, z) {
  const floor = get(x, 0, z);
  if (floor === AIR || floor === VOID) return false;
  return get(x, 1, z) === AIR && get(x, 2, z) === AIR;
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
  { name: 'pasillo', pos: [16, 25] },
  { name: 'centro de la arena', pos: [16, 37] },
  { name: 'cocina', pos: [5, 10] },
  { name: 'armería', pos: [27, 10] },
];
const unreachable = reachable([16, 0], goals);
if (unreachable.length) {
  console.error('ERROR: zonas no alcanzables desde la entrada:', unreachable);
  process.exit(1);
}

const outPath = path.resolve('src/main/resources/data/dubaichocolate_craft/structure/bastion_alba/start.nbt');
fs.mkdirSync(path.dirname(outPath), { recursive: true });
fs.writeFileSync(outPath, zlib.gzipSync(nbt, { level: 9 }));

console.log(`Plantilla escrita en ${outPath}`);
console.log(`Tamaño: ${SX}x${SY}x${SZ}; bloques: ${blocks.length}; paleta: ${palette.length}; bytes: ${nbt.length}`);
console.log(`Cofres con botín: ${chestLoot.size}.`);
console.log('Recorrido comprobado: entrada → pasillo, arena, cocina y armería.');
