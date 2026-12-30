# Traspasos

Notas de fin de tarea, de la más reciente a la más antigua. Formato: qué se hizo, qué falta, qué no se probó.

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
