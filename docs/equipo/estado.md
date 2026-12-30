# Estado del equipo

Actualizado: S-022 (2026-12-30).

| Agente | Rama actual | Tarea | Estado | Último commit |
| --- | --- | --- | --- | --- |
| Buffy | `agente/buffy/reliquias-restantes` | T-06: Fase 5, Armadura Pesada, Hoja Elemental y Amuleto del Umbral (hecha, pendiente de integrar) | Libre | `5d00fed` |
| agente-2 | `main` | T-05: botín de jefe con protección contra duplicados y comercio de Fase 5 (integrada en `main`) | Libre | `fd602da` (merge `47cddf5`) |

## Ficheros compartidos reservados

- Nadie. Todos los compartidos están libres. La rama `agente/buffy/reliquias-restantes` (T-06) toca `ModItems`, `RelicCatalog`, `CampTrades`, `BossRewardCatalog`, traducciones es/en y documentación; se integra en `main` pronto.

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

- `0.5.0` está en curso: Buffy ha hecho Gancho, Botas y fabricación (T-04) y las otras tres reliquias (T-06, pendiente de integrar); agente-2 ha hecho botín de jefe, protección contra duplicados y comercio T3/T4 (T-05, integrada en `main` en `47cddf5`). Están las cinco reliquias; faltan la revisión de jefes y las pruebas de equilibrio.
- `0.4.0` está cerrado en código: Fortaleza de Escarcha, Ciudad de Obsidiana y Fortaleza Olvidada están en `main` (ninguna probada en juego; las pruebas las hace el usuario).
- Las pruebas en juego las hace el usuario.
