# Estado del equipo

Actualizado: S-016 (2026-12-30).

| Agente | Rama actual | Tarea | Estado | Último commit |
| --- | --- | --- | --- | --- |
| Buffy | `main` (sin rama activa) | Efecto de los braseros de la Fortaleza de Escarcha | Libre | `8d02339` |
| agente-2 | `agente/agente-2/ciudad-obsidiana` | Familia Ciudad de Obsidiana (T3/T4, Nether) | En curso | — |

## Ficheros compartidos reservados

agente-2 (T-02, Ciudad de Obsidiana) reserva: `ModEntities`, `ModItems`, `ClientSetup`, `DungeonFamilies`, traducciones (`es_es.json`, `en_us.json`), `ROADMAP.md`, `CHANGELOG.md` y `docs/04-seguimiento.md`. T-01 puede trabajar en `GlacialCustodian` o en una clase nueva de `expedition/` sin tocar esos ficheros.

## Reparto previsto para las próximas fases

Regla general: cada agente coge una familia o un sistema completo. Los ficheros
compartidos se tocan de uno en uno y se reservan antes en este archivo.

| Fase | Contenido | Reparto propuesto | Orden |
| --- | --- | --- | --- |
| Fase 4 / `0.4.0` | Fortaleza de Escarcha (hecha), Ciudad de Obsidiana, Fortaleza Olvidada | Buffy: T-01 (braseros). agente-2: T-02 (Ciudad de Obsidiana). Después, uno de los dos: T-03 (Fortaleza Olvidada) | T-01 y T-02 en paralelo; T-03 cuando T-02 esté integrada |
| Fase 5 / `0.5.0` | Reliquias físicas, más jefes, botín y comercio | Se reparte por sistema: Buffy reliquias y progreso; agente-2 botín y comercio. Se decide al cerrar `0.4.0` | Tras integrar `0.4.0` |
| Fase 6 / `0.6.0` | Dungeons propias y multijugador | Se reparte por sistema: uno dungeons propias; el otro multijugador y pruebas con dos jugadores. Se decide al cerrar `0.5.0` | Tras integrar `0.5.0` |
| Fase 7 / `0.9.0` | Pulido y compatibilidad | Revisión cruzada: cada agente revisa lo del otro; los arreglos van en rama aparte | Tras cerrar `0.6.0` |
| Fase 8 / `1.0.0` | Versión estable | Lo lleva un agente; el otro revisa | Al final |

Cada fase se reparte al empezarla en `tareas.md`, no antes: así las tareas son concretas.

## Notas

- `0.4.0` está en curso: Fortaleza de Escarcha hecha (sin probar en juego); faltan Ciudad de Obsidiana y Fortaleza Olvidada.
- Las pruebas en juego las hace el usuario.
