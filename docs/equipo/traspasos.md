# Traspasos

Notas de fin de tarea, de la más reciente a la más antigua. Formato: qué se hizo, qué falta, qué no se probó.

## T-08 — Exportar una zona construida a una plantilla (Buffy, S-026)

- **Hecho:** `/dcc dungeon export <familia> <desde> <hasta>` (nivel de permiso 2) copia la zona entre dos esquinas a una `StructureTemplate` y la guarda en `<mundo>/generated/dubaichocolate_craft/structures/<familia>/start.nbt`; exige al menos un Núcleo de Expedición y le escribe la familia en el NBT; avisa si la plantilla ya existe. Reglas puras `TemplateExportRules` (nombre de familia en minúsculas, números y guion bajo, que no sea una familia existente ni `campamento`; máximo 128 bloques por lado y 1 000 000 de bloques), 7 pruebas en `TemplateExportRulesTest`, claves es/en, `ADR-019`, `docs/06-guia-dungeons-propias.md` y notas en `ROADMAP.md`, `CHANGELOG.md` y `docs/03-arquitectura-tecnica.md`.
- **Falta:** probar el comando en un mundo (validaciones, archivo guardado, familia escrita en el Núcleo y bloqueo si la plantilla ya existe). Sigue la importación como paquete de datos con definición, estructura y conjunto de plantillas.
- **No probado:** no se arrancó Minecraft. `./gradlew test build -q` pasó (EXIT=0, 59 pruebas) y los JSON de idioma se validaron.

## T-07 — Revisión de jefes (Buffy, S-024)

- **Hecho:** reglas puras `BossResetRules` (radio de 32 bloques y reinicio tras 200 ticks sin jugadores cerca), reinicio de pelea en los cinco jefes de T2 a T4 (vida completa, fase 1, velocidad base, invocados retirados, barra vacía y vuelta al punto de inicio) y aviso de 10 ticks con sonido y partículas en las telarañas de La Hilandera (`WebSpitGoal`). Revisado que los seis jefes tienen ataques avisados con ventana de castigo y recompensa por `ExpeditionRewards`. Decisión en `ADR-018`.
- **Complemento (S-025, rama `agente/buffy/jefes-atasco`):** si un jefe T2–T4 pasa 5 s con objetivo vivo a más de 6 bloques y la navegación terminada, se recoloca en un hueco libre junto al objetivo o vuelve a su punto de inicio (`DungeonMob.tickStuck` y `BossResetRules.needsReposition`, con 2 pruebas más en `BossResetRulesTest`); el botín de jefe anuncia en el chat el material recibido (`boss_material`, es/en). Se amplió `ADR-018`.
- **Falta:** probar en juego el reinicio de cada jefe, el aviso de la telaraña, la recolocación y el mensaje de botín; faltan las pruebas de equilibrio de la Fase 5.
- **No probado:** no se arrancó Minecraft. `./gradlew test build -q` pasó (EXIT=0).

## T-06 — Armadura Pesada, Hoja Elemental y Amuleto del Umbral (Buffy, S-022)

- **Hecho:** `HeavyArmorItem` (`heavy_armor`, peto con material `heavy`, 8 de defensa, dureza 2 y 592 de durabilidad; aplica Lentitud I mientras se lleva puesto), `ElementalBladeItem` (`elemental_blade`, espada de fuego con base de netherite que prende al enemigo 4 segundos) y `ThresholdAmuletItem` (`threshold_amulet`, Resistencia II 6 segundos, enfriamiento de 30 segundos). Alta en `ModItems`, planos en `CampTrades` (Ciudad de Obsidiana, Fortaleza de Escarcha y Fortaleza Olvidada), compras en `RelicCatalog` (Obsidiana Forjada, Núcleo de Escarcha, Núcleo Olvidado y materiales de las familias), tirada de reliquia del 20 % en los jefes de esas tres familias (`BossRewardCatalog`), texturas e iconos con `tools/generate_relic_textures.mjs` (incluye capas de armadura `heavy`), modelos, claves es/en, pruebas de `RelicCatalog` y documentación. Rama `agente/buffy/reliquias-restantes`, commit `5d00fed`.
- **Falta:** probar en juego las tres reliquias, sus planos, su fabricación y su caída de jefe. Integrada en `main` en el merge `5d5303d`.
- **No probado:** no se arrancó Minecraft. `./gradlew test build -q` pasó (EXIT=0) y los JSON de idioma se validaron.

## T-05 — Botín de jefe y comercio de Fase 5 (agente-2, S-020)

- **Hecho:** `BossRewardCatalog` (material garantizado y reliquia opcional por familia), `BossRewardRules` (reglas puras) y `ExpeditionRewards`: al morir el jefe, cada participante recibe el material de su familia y una tirada de reliquia del 20 % (Gancho en Bastión, Botas en Nido); si la reliquia ya estaba en el progreso del jugador, la tirada se convierte en el doble de material de familia y se avisa en el chat. Tres compras nuevas en la Mesa de Planos (manzana dorada por Núcleo de Escarcha, polvo de blaze por Obsidiana Forjada, perla de ender por Núcleo Olvidado) y arreglo de `supplies_arrows` (`minecraft:arrows` → `minecraft:arrow`). Claves es/en, `BossRewardTest` (8 pruebas) y documentación actualizada. Rama `agente/agente-2/botin-comercio`, commit `fd602da`.
- **Falta:** probar en juego el botín de jefe, la conversión de duplicados y las compras nuevas; asignar reliquia a las familias T3/T4 cuando existan sus reliquias (Armadura Pesada, Hoja Elemental, Amuleto del Umbral). Integrada en `main` en el merge `47cddf5`.
- **No probado:** no se arrancó Minecraft. `./gradlew test build -q` pasó (EXIT=0) y los JSON de idioma se validaron.

## T-04 — Reliquias y fabricación en el campamento (Buffy, S-019)

- **Hecho:** `expedition_hook` (tira del jugador hacia el primer bloque sólido a 24 bloques, enfriamiento de 3 s), `mist_boots` (armadura `mist`, salto extra agachado en el aire con caída lenta de 4 s y enfriamiento de 3 s), `RelicCatalog`, `/dcc camp craft <reliquia>`, botón en la Mesa de Planos, texturas con `tools/generate_relic_textures.mjs`, modelos, pestaña de creativo, traducciones es/en y pruebas `RelicCatalogTest`. Decisión en `ADR-016`.
- **Falta:** probar en juego el gancho, las botas, la armadura puesta y la fabricación; faltan Armadura Pesada, Hoja Elemental y Amuleto del Umbral.
- **No probado:** no se arrancó Minecraft. `./gradlew test build -q` pasó (EXIT=0).

## T-03 — Fortaleza Olvidada integrada (Buffy, S-018)

- **Hecho:** alta en `DungeonFamilies` (`fortaleza_olvidada`), definición `dungeon/fortaleza_olvidada.json` (T4, jefe `forgotten_guardian`, encuentros `forgotten_automaton` y `forgotten_sentry`, botín `chests/forgotten_t4` y `chests/forgotten_boss`, sello `cacao_seal`), claves de idioma es/en, pestaña de creativo (`ModItems`) para `forgotten_core` y los huevos, y notas en `ROADMAP.md` y `CHANGELOG.md`.
- **Falta:** probar en juego la generación subterránea, los enemigos, el jefe y el botín.
- **No probado:** no se arrancó Minecraft. `./gradlew test build -q` pasó (EXIT=0).

## S-016 — Ciudad de Obsidiana (agente-2, T-02)

- **Hecho:** familia `ciudad_obsidiana` (T3, Nether) en la rama `agente/agente-2/ciudad-obsidiana` (commits `fa06962`, `990698b`, `eef6cd4`, `225fce0`): plantilla `tools/generate_obsidian.mjs` (37×14×61, 31598 bloques) con entrada, plaza, dos distritos, puente sobre lava, sala del consejo, puerta de sello y arena; estructura `jigsaw`, `structure_set`, `template_pool` y etiqueta de biomas del Nether; definición `ciudad_obsidiana.json`; enemigos `ember_legionary` (cuerpo a cuerpo con escudo) y `cinder_warlock` (ataque a distancia con aviso en el suelo, sin armas de fuego); jefe `obsidian_consul` con barra de jefe, dos fases e invocaciones de legionarios; objeto `forged_obsidian` (Obsidiana Forjada); botín de entidades, jefe y cofres; texturas con `tools/generate_obsidian_textures.mjs`; traducciones es/en y familia añadida en `DungeonFamilies`.
- **Falta:** probar en juego la generación en el Nether, los enemigos, el jefe y el botín.
- **No probado:** no se arrancó Minecraft. `./gradlew test build -q` pasó (EXIT=0, incluye `ExpeditionFilesTest`) y los JSON nuevos son válidos.

## T-03 — Fortaleza Olvidada, parte no compartida (Buffy, S-016)

- **Hecho:** plantilla `tools/generate_forgotten.mjs` (25×14×37, subterránea, pizarra y cobre), estructura jigsaw a y=-40, pool, tag de biomas, tablas de botín `forgotten_t4` y `forgotten_boss`, entidades `forgotten_automaton`, `forgotten_sentry` y jefe `forgotten_guardian` (fase 2 invoca autómatas), objeto `forgotten_core`, huevos de aparición, renderizadores y texturas (scripts `generate_forgotten_textures.mjs` y `generate_item_textures.mjs`).
- **Pendiente al integrar (ficheros compartidos):** alta en `DungeonFamilies`, definición `dungeon/fortaleza_olvidada.json`, claves de idioma es/en, pestaña de creativo en `ModItems`, `ROADMAP.md`, `CHANGELOG.md` y `docs/04-seguimiento.md`. No se añadió la definición a propósito para no romper `ExpeditionFilesTest` mientras falta la familia.
- **No probado:** no se arrancó Minecraft. `./gradlew test build` pasó.

## T-01 — Braseros de la Fortaleza de Escarcha (Buffy, S-016)

- **Hecho:** clase `expedition/FrostComfort.java`: si un jugador tiene congelación y hay una hoguera de alma encendida a 6 bloques en horizontal y 4 en vertical, pierde 80 puntos de congelación por segundo. No cura ni quita efectos. No toca ficheros compartidos.
- **Falta:** probar en juego.
- **No probado:** no se arrancó Minecraft. `./gradlew test build` pasó.

## S-015 — Fortaleza de Escarcha (Buffy)

- **Hecho:** familia `fortaleza_escarcha` (T3) con plantilla `tools/generate_fortress.mjs`, enemigos `frost_sentinel` y `mist_hunter`, jefe `glacial_custodian`, objeto `frost_core`, botín, texturas y traducciones. Ver commit `0aba7b5`.
- **Falta:** efecto de los braseros (tarea T-01). Probar la familia en juego.
- **No probado:** no se arrancó Minecraft. La plantilla se generó (25×14×37, 11100 bloques, 12 materiales) y `./gradlew test build` pasó.

## S-014 — Cierre de `0.3.0` (Buffy)

- **Hecho:** zona segura `CampSafety` y comerciante `camp_merchant` (commits `4f45e55`, `05142f9`).
- **Falta:** probar en juego. El desbloqueo de planos solo anota el plano; las reliquias físicas llegan en la Fase 5.
- **No probado:** no se arrancó Minecraft.
