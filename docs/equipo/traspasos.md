# Traspasos

Notas de fin de tarea, de la más reciente a la más antigua. Formato: qué se hizo, qué falta, qué no se probó.

## S-016 — Ciudad de Obsidiana (agente-2, T-02)

- **Hecho:** familia `ciudad_obsidiana` (T3, Nether) en la rama `agente/agente-2/ciudad-obsidiana` (commits `fa06962`, `990698b`, `eef6cd4`, `225fce0`): plantilla `tools/generate_obsidian.mjs` (37×14×61, 31598 bloques) con entrada, plaza, dos distritos, puente sobre lava, sala del consejo, puerta de sello y arena; estructura `jigsaw`, `structure_set`, `template_pool` y etiqueta de biomas del Nether; definición `ciudad_obsidiana.json`; enemigos `ember_legionary` (cuerpo a cuerpo con escudo) y `cinder_warlock` (ataque a distancia con aviso en el suelo, sin armas de fuego); jefe `obsidian_consul` con barra de jefe, dos fases e invocaciones de legionarios; objeto `forged_obsidian` (Obsidiana Forjada); botín de entidades, jefe y cofres; texturas con `tools/generate_obsidian_textures.mjs`; traducciones es/en y familia añadida en `DungeonFamilies`.
- **Falta:** integrar la rama en `main`; probar en juego la generación en el Nether, los enemigos, el jefe y el botín; retomar T-01 y T-03.
- **No probado:** no se arrancó Minecraft. `./gradlew test build -q` pasó (EXIT=0, incluye `ExpeditionFilesTest`) y los JSON nuevos son válidos.

## S-015 — Fortaleza de Escarcha (Buffy)

- **Hecho:** familia `fortaleza_escarcha` (T3) con plantilla `tools/generate_fortress.mjs`, enemigos `frost_sentinel` y `mist_hunter`, jefe `glacial_custodian`, objeto `frost_core`, botín, texturas y traducciones. Ver commit `0aba7b5`.
- **Falta:** efecto de los braseros (tarea T-01). Probar la familia en juego.
- **No probado:** no se arrancó Minecraft. La plantilla se generó (25×14×37, 11100 bloques, 12 materiales) y `./gradlew test build` pasó.

## S-014 — Cierre de `0.3.0` (Buffy)

- **Hecho:** zona segura `CampSafety` y comerciante `camp_merchant` (commits `4f45e55`, `05142f9`).
- **Falta:** probar en juego. El desbloqueo de planos solo anota el plano; las reliquias físicas llegan en la Fase 5.
- **No probado:** no se arrancó Minecraft.
