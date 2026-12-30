# Estado del equipo

Actualizado: S-020 (2026-12-30).

| Agente | Rama actual | Tarea | Estado | Último commit |
| --- | --- | --- | --- | --- |
| Buffy | `main` | T-04: Fase 5, reliquias (Gancho, Botas y fabricación en el campamento) hechas | Libre | `S-019` |
| agente-2 | `agente/agente-2/botin-comercio` | T-05: botín de jefe con protección contra duplicados y comercio de Fase 5 (hecha, pendiente de integrar) | Libre | `fd602da` |

## Ficheros compartidos reservados

- Nadie. Todos los compartidos están libres. La rama `agente/agente-2/botin-comercio` (T-05) toca `ExpeditionRewards`, `CampTrades`, traducciones es/en y documentación; se integra en `main` pronto.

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

- `0.5.0` está en curso: Buffy ha hecho Gancho, Botas y fabricación (T-04); agente-2 ha hecho botín de jefe, protección contra duplicados y comercio T3/T4 (T-05). Faltan Armadura Pesada, Hoja Elemental, Amuleto del Umbral, revisión de jefes y pruebas de equilibrio.
- `0.4.0` está cerrado en código: Fortaleza de Escarcha, Ciudad de Obsidiana y Fortaleza Olvidada están en `main` (ninguna probada en juego; las pruebas las hace el usuario).
- Las pruebas en juego las hace el usuario.
