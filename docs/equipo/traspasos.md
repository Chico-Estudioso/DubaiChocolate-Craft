# Traspasos

Notas de fin de tarea, de la más reciente a la más antigua. Formato: qué se hizo, qué falta, qué no se probó.

## S-015 — Fortaleza de Escarcha (Buffy)

- **Hecho:** familia `fortaleza_escarcha` (T3) con plantilla `tools/generate_fortress.mjs`, enemigos `frost_sentinel` y `mist_hunter`, jefe `glacial_custodian`, objeto `frost_core`, botín, texturas y traducciones. Ver commit `0aba7b5`.
- **Falta:** efecto de los braseros (tarea T-01). Probar la familia en juego.
- **No probado:** no se arrancó Minecraft. La plantilla se generó (25×14×37, 11100 bloques, 12 materiales) y `./gradlew test build` pasó.

## S-014 — Cierre de `0.3.0` (Buffy)

- **Hecho:** zona segura `CampSafety` y comerciante `camp_merchant` (commits `4f45e55`, `05142f9`).
- **Falta:** probar en juego. El desbloqueo de planos solo anota el plano; las reliquias físicas llegan en la Fase 5.
- **No probado:** no se arrancó Minecraft.
