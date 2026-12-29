# Seguimiento del proyecto

Este es el documento que se mira primero al empezar una sesión. Si hay dudas sobre qué toca hacer, manda este archivo. Se actualiza al final de cada sesión, sin excepciones.

## Estado actual

| Campo | Valor |
| --- | --- |
| Fase actual | Fase 2 y Fase 3 en curso |
| Fase anterior | Fase 1 — Base NeoForge (completada) |
| Versión en desarrollo | `0.1.0` (Bastión del Alba jugable; quedan las pruebas manuales) y `0.2.0` (formato de expedición, definiciones, Nido de la Hilandera, Cuaderno, Sello de Cacao, Núcleo de Expedición, estado por instancia, Llave y Puerta de Sello, escalado por grupo; quedan las pruebas en servidor/mundo real) |
| Última sesión | `S-012`, 2026-12-29 |
| Próximo paso | Probar en un servidor y un mundo reales lo hecho en `0.1.0` y `0.2.0` (lista de `DCC-011`, `/reload`, Nido en mundo nuevo, cuaderno, sello y puertas) y corregir lo que aparezca; después, cerrar `0.2.0` y empezar la Fase 4 (`0.3.0`) |
| Bloqueos | Ninguno |

## Tablero

Estados: `Backlog`, `Lista`, `En curso`, `Bloqueada`, `Hecha`. Las tareas de una fase se añaden cuando la fase anterior está cerca de cerrarse, salvo las que ya están definidas aquí.

| ID | Tarea | Fase / versión | Prioridad | Estado | Depende de | Criterio de hecho |
| --- | --- | --- | --- | --- | --- | --- |
| DCC-001 | Crear la base documental del proyecto | 0 / `0.0.0` | P0 | **Hecha** | — | Documentos creados, enlaces internos revisados y primera sesión anotada |
| DCC-002 | Elegir versión exacta de NeoForge y del complemento de Gradle; verificar Java 21 y la plantilla oficial de 1.21.1 | 1 / `0.1.0` | P0 | **Hecha** | — | Decisión anotada en `05-decisiones.md`; `java -version` comprobado; fuente oficial enlazada |
| DCC-003 | Crear el proyecto Gradle mínimo con el mod vacío | 1 / `0.1.0` | P0 | **Hecha** | DCC-002 | `./gradlew build` pasa; cliente y servidor arrancan; repositorio limpio de mundos y archivos temporales |
| DCC-004 | Añadir configuración base y el comando `/dcc` | 1 / `0.1.0` | P0 | **Hecha** | DCC-003 | El comando responde en un mundo; la configuración se genera y se puede cambiar |
| DCC-005 | Construir y exportar la plantilla del Bastión del Alba | 2 / `0.1.0` | P0 | **Hecha** | DCC-003 | Plantilla `.nbt` en recursos; recorrido completable; reglas de construcción cumplidas |
| DCC-006 | Registrar la estructura del Bastión y su generación por bioma | 2 / `0.1.0` | P0 | **Hecha** | DCC-003, DCC-005 | Aparece en mundo nuevo en biomas templados; no flota; no se duplica |
| DCC-007 | Implementar el spawner de oleadas con presupuesto | 2 / `0.1.0` | P0 | **Hecha** | DCC-003 | Genera oleadas limitadas; no se activa en creativo; guarda su estado al descargar chunks |
| DCC-008 | Implementar Guardia de Ceniza y Ballestero de Ceniza | 2 / `0.1.0` | P0 | **Hecha** | DCC-007 | Atacan con roles distintos; respetan el radio de la instancia; sueltan botín |
| DCC-009 | Implementar al Alcaide de Ceniza con dos fases y arena | 2 / `0.1.0` | P0 | **Hecha** | DCC-007 | Dos fases, ataques avisados, arena que se cierra y se abre, reinicio sin jugadores |
| DCC-010 | Añadir cofres y recompensa del jefe del Bastión | 2 / `0.1.0` | P0 | **Hecha** | DCC-006, DCC-009 | Cofres con botín de nivel 1; recompensa garantizada del jefe al morir |
| DCC-011 | Pasar la lista de pruebas de `0.1.0` y cerrar la documentación de la versión | 2 / `0.1.0` | P0 | Backlog | DCC-004 a DCC-010 | Lista de pruebas manuales de `03-arquitectura-tecnica.md` pasada; changelog y roadmap actualizados |
| DCC-012 | Añadir una prueba automática mínima (id del mod y configuración) | 1 / `0.1.0` | P0 | **Hecha** | DCC-003, DCC-004 | `./gradlew test` pasa con al menos una prueba |
| DCC-013 | Definir el formato JSON de expedición y cargar las definiciones en el servidor | 3 / `0.2.0` | P0 | **Hecha** | DCC-003 | Formato documentado; `ExpeditionValidator` y `ExpeditionReloadListener`; definiciones `bastion_alba.json` y `nido_hilandera.json` válidas; pruebas unitarias y `/dcc reload`; pendiente la prueba real en servidor |
| DCC-014 | Añadir el Sello de Cacao y el Cuaderno de Expedición | 3 / `0.2.0` | P0 | **Hecha** | DCC-013 | Sello `cacao_seal`, progreso por jugador, entrega en la primera victoria, objeto `expedition_book` con pantalla y traducciones |
| DCC-015 | Añadir el Núcleo de Expedición y el estado por instancia | 3 / `0.2.0` | P0 | **Hecha** | DCC-013 | Bloque `expedition_core`, `DungeonStates`, jefe derrotado y cofres abiertos anotados, `/dcc dungeon info` y `/dcc dungeon reset` |
| DCC-016 | Añadir la Llave de Sello y la Puerta de Sello | 3 / `0.2.0` | P0 | **Hecha** | DCC-015 | `seal_key` reutilizable, `seal_door` con apertura y cierre, recuperación desde el Núcleo |
| DCC-017 | Escalar la dificultad según el tamaño del grupo | 3 / `0.2.0` | P1 | **Hecha** | DCC-013 | `PartyRules` con pruebas y vida del jefe escalada según la definición y la configuración |
| DCC-018 | Añadir la segunda familia: Nido de la Hilandera | 3 / `0.2.0` | P0 | **Hecha** | DCC-013, DCC-015 | Plantilla, estructura, definición, dos enemigos, jefe, botines, traducciones y pruebas de archivos |

Las tareas de `0.2.0` en adelante se añaden al tablero al cerrar `0.1.0`, para no llenar la lista de tareas que todavía no tocan. El detalle de cada fase está en [ROADMAP.md](../ROADMAP.md).

## Definición de terminado

### Una tarea está hecha cuando...

1. Cumple su criterio de hecho.
2. Se comprobó con la prueba más pequeña que corresponda y el resultado quedó anotado en la sesión.
3. No deja errores nuevos sin explicar.
4. Actualiza la documentación que afecta.
5. No contiene recursos copiados del mod original.

### Una versión está lista cuando...

1. Todas las tareas P0 de su fase están hechas.
2. El proyecto compila y las pruebas automáticas pasan, cuando existan.
3. La lista de comprobaciones manuales de [03-arquitectura-tecnica.md](03-arquitectura-tecnica.md) está pasada.
4. El changelog tiene la sección de la versión con fecha.
5. El roadmap y el README reflejan el estado real.
6. Los problemas conocidos están escritos.
7. La etiqueta de versión se crea solo después de todo lo anterior.

### Una sesión está cerrada cuando...

1. Hay una entrada nueva en el registro de sesiones.
2. El estado actual tiene un próximo paso concreto.
3. El changelog y el roadmap están al día.
4. Cualquier decisión nueva está en [05-decisiones.md](05-decisiones.md).

## Registro de sesiones

Las sesiones se numeran `S-001`, `S-002`, etc. La más reciente va arriba. No se borran las antiguas.

| Sesión | Fecha | Fase | Qué se hizo | Qué se comprobó | Siguiente paso |
| --- | --- | --- | --- | --- | --- |
| S-012 | 2026-12-29 | 3 | Se implementó el resto de `0.2.0` en commits separados: Sello de Cacao (`cacao_seal`), progreso del jugador (`ExpeditionProgress` como dato adjunto), entrega del sello al morir el jefe y `/dcc expedition status`; `/dcc reload` y resumen de definiciones en `/dcc diagnose`; Núcleo de Expedición (`expedition_core`) con estado por dimensión en `SavedData` (`DungeonInstance`, `DungeonStates`), descubrimiento al acercarse y cofres abiertos anotados, `/dcc dungeon info` y `/dcc dungeon reset`; Llave y Puerta de Sello con recuperación desde el Núcleo; Cuaderno de Expedición (`expedition_book`) con carga útil y pantalla propia; escalado de vida del jefe por grupo (`PartyRules`); segunda familia Nido de la Hilandera (`T2`, subterránea) con plantilla generada con `tools/generate_nest.mjs`, estructura, definición `nido_hilandera.json`, enemigos Acechador y Tejedor de Seda, jefe La Hilandera, Seda Reforzada, botines, texturas propias y huevos de aparición. Se actualizaron `ADR-006` (aceptada) y `ADR-016`. | `./gradlew test build` pasó con 34 pruebas y 0 fallos (3+3+9+3+3+6+5+2) y los recursos nuevos (definiciones, tablas de botín, estructura, plantilla) se validaron con `ExpeditionFilesTest` y los generadores de node. No se arrancó Minecraft: no se probaron en juego la carga con `/reload`, el Nido en mundo nuevo, la pantalla del cuaderno, el sello, las puertas ni el escalado. | Probar en servidor y mundo reales lo hecho y corregir lo que aparezca; después cerrar `0.2.0` y empezar la Fase 4 |
| S-011 | 2026-12-29 | 3 | Se definió el formato JSON de definición de expedición (`data/dubaichocolate_craft/dungeon/<familia>.json`) con `id`, `tier` (0–4), `display_name`, `structure`, `seal`, `boss`, `encounters` (`mob`, `role`, `budget`, `waves`), `chest_loot`, `boss_loot`, `blueprint` opcional, `arena` opcional (`half_width_x`, `half_width_z`, de 1 a 64) y `party` opcional (`base_size`, `max_size`, `enabled`). Se creó la definición del Bastión del Alba (`bastion_alba.json`) con los perfiles de Guardia y Ballestero, la arena 12×6 y grupo de 1 a 4. Se añadieron el modelo `ExpeditionDefinition`, el validador puro `ExpeditionValidator`, el almacén `ExpeditionDefinitions`, el listener de recarga `ExpeditionReloadListener` (registrado en el bus de eventos, comprueba referencias a estructura, entidades y tablas de botín; los errores se registran sin tumbar el servidor) y las claves de idioma del nombre del Bastión. Se aceptó `ADR-005`. | `./gradlew test build` pasó con 25 pruebas y 0 fallos (3+2+9+6+5) y los JSON se validaron sintácticamente. No se arrancó el servidor: la carga real y la recarga con `/reload` quedan pendientes de prueba en un servidor en marcha. | `DCC-013`: probar la carga con `/reload` en el servidor y seguir con el Cuaderno de Expedición |
| S-010 | 2026-12-29 | 2 | Se añadió el catálogo de familias `DungeonFamilies` (`bastion_alba` con su estructura y plantilla) y los subcomandos `/dcc dungeon list`, `/dcc dungeon place <familia> [pos]` y `/dcc dungeon locate <familia>` (nivel de permiso 2), con mensajes es/en. `place` coloca la plantilla en la posición indicada o delante de quien ejecuta el comando y comprueba que los chunks estén cargados; `locate` usa la búsqueda de estructuras del generador a 100 chunks. Se añadieron 2 pruebas unitarias de `DungeonFamilies`. En el roadmap se marcó como hecho el modo de prueba y se anotó que el conjunto `random_spread` (espaciado 32, separación mínima 12, una pieza) ya impide dos Bastiones en el mismo sitio y limita su frecuencia, pendiente de confirmar en mundo nuevo. | `./gradlew test build` pasó con 16 pruebas y 0 fallos (3+2+6+5). No se ejecutaron los comandos en un servidor en marcha: las pruebas en juego quedan para el usuario en `DCC-011`. | `DCC-011`: pasar la lista de pruebas manuales de `0.1.0` y cerrar la documentación de la versión |
| S-009 | 2026-12-29 | 2 | Se implementó el jefe Alcaide de Ceniza (`ash_warden`): 120 de vida, barra de jefe con `ServerBossEvent`, dos fases al 50 % de vida, ataques avisados (`AshWardenAttackGoal`) de corte amplio, embestida y, en fase 2, golpe al suelo en área e invocación de hasta dos Guardias de Ceniza, con recuperación tras cada ataque. La arena se cierra con barreras en la puerta detectada en su perímetro (`ArenaGeometry`) y se abre al morir el jefe, al desaparecer o tras 200 ticks sin jugadores dentro; el jefe vuelve a su punto de inicio y recupera la vida al reiniciarse. Estado en NBT (`dcc_fighting`, `dcc_phase`, `dcc_no_player_ticks`, `dcc_arena_barriers`). Se añadieron `WardenRules`, `ArenaGeometry`, 6 pruebas unitarias, renderizador con escala 1.35, textura propia, huevo de aparición y tabla de botín con Placa de Ceniza garantizada. En `DCC-010` se añadió el objeto `ash_plate` (Placa de Ceniza) con textura propia y pestaña de creativo, se colocaron en la plantilla dos cofres de botín de nivel 1 (cocina y armería) y el cofre del jefe en la arena con las mesas `chests/bastion_t1` y `chests/bastion_boss`, y se añadieron los huevos de aparición a la pestaña de huevos. | `./gradlew test build` pasó con 14 pruebas y 0 fallos. En el servidor dedicado, por RCON, se colocó la plantilla del Bastión y se invocó al Alcaide en el centro de la arena: `data get entity` mostró 120 de vida, `dcc_home`, `dcc_phase: 1`, `dcc_fighting: 0b` y `dcc_arena_barriers` vacío; con `execute if block` se comprobó que las celdas de la puerta son aire y el suelo bajo ellas piedra. Las mesas de botín son JSON válido y la plantilla contiene los tres cofres con `minecraft:container_loot`. No se probaron con jugador real la pelea, las fases, los ataques, la barra de jefe, el cierre y apertura de la arena, el reinicio sin jugadores ni la apertura de los cofres: el cliente local da problemas en este equipo y el usuario hará las pruebas manuales en `DCC-011`. | `DCC-011`: pasar la lista de pruebas manuales de `0.1.0` y cerrar la documentación de la versión |
| S-008 | 2026-12-29 | 2 | Se implementaron los enemigos del Bastión: base `DungeonMob` (no atacar en creativo ni espectador, sin despawn natural, radio de instancia de 32 bloques con punto de aparición en `dcc_home`), `ash_guard` (cuerpo a cuerpo lento con `TelegraphedMeleeGoal`: aviso de 20 ticks con sonido y humo, golpe de 5 de daño, 30 ticks de recuperación) y `ash_crossbowman` (a distancia con ballesta, `RangedCrossbowAttackGoal`, radio 14, se detiene para recargar). Se añadieron `ModEntities`, `ModItems` con huevos de aparición, renderizadores de cliente (`ClientSetup`, `AshGuardRenderer`, `AshCrossbowmanRenderer`, `AshCrossbowmanModel`), texturas propias 64×64 generadas con `tools/generate_ash_textures.mjs`, tablas de botín `entities/ash_guard` y `entities/ash_crossbowman`, traducciones es/en y se cambió el mob por defecto del spawner de oleadas a `dubaichocolate_craft:ash_guard`. | `./gradlew test build` pasó con 8 pruebas y 0 fallos. En el servidor dedicado, por RCON, se invocaron ambos enemigos con `/summon`: `data get entity` mostró `dcc_home` en ambos, vida máxima 22 del guardia y 18 del ballestero, daño de ataque 5 del guardia y ballesta en la mano del ballestero. `/loot spawn ... loot` soltó Iron Nugget (guardia) y 2 Arrow (ballestero). El spawner colocado con `/setblock` mostró `mob: "dubaichocolate_craft:ash_guard"` por defecto. Sin errores en el registro; el servidor salió con `stop` (código 0). No se probaron con jugador real el combate cuerpo a cuerpo, los disparos, el límite de radio, la no activación en creativo ni el renderizado en cliente; se hará en `DCC-011`. | `DCC-009`: implementar al Alcaide de Ceniza con dos fases y arena |
| S-007 | 2026-12-28 | 2 | Se implementó el spawner de oleadas `dubaichocolate_craft:wave_spawner`: bloque con entidad de bloque tickeable, `WaveRules` (4 activos base, +2 por jugador extra, tope 9, oleada de 2, 6 enemigos por spawner), aviso con sonido y partículas, generación en suelo sólido lejos de jugadores, etiquetas `dcc_dungeon_mob` y `dcc_wave_<pos>`, estados inactivo/esperando/activo/agotado y persistencia NBT. Se añadieron modelo, blockstate, textura PNG propia de 16×16, item, tabla de botín y traducciones es/en. Se añadió `WaveRulesTest` (5 pruebas). | `./gradlew test build` pasó con 8 pruebas y 0 fallos. En el servidor dedicado, por RCON, se colocó el bloque con `/setblock` a partir de datos NBT personalizados; `/data get block` mostró los campos, y sin jugadores cerca el ticker lo devolvió a `state: 0` (`timer: 0`) conservando `mob: husk` y `remaining: 6`. La tabla de botín soltó 1 `Wave Spawner` con `/loot spawn ... mine`. Tras reiniciar el servidor, `/data get block` mantuvo `encounter`, `mob` y `remaining`. Sin errores en el registro; el servidor salió con `stop` (código 0). No se pudo probar con un jugador real la activación en supervivencia, la no activación en creativo ni el gasto completo de las 3 oleadas; se hará en `DCC-011`. | `DCC-008`: implementar Guardia de Ceniza y Ballestero de Ceniza |
| S-006 | 2026-12-28 | 2 | Se registró el Bastión del Alba como estructura `minecraft:jigsaw` de una pieza: conjunto de plantillas, estructura, conjunto de estructura (espaciado 32, separación 12, frecuencia 0.5) y etiqueta de biomas templados. Se confirmó y aceptó `ADR-004`. | En un mundo nuevo (`dcc-bastion-test`), `/locate structure dubaichocolate_craft:bastion_alba` encontró el Bastión a 615 bloques. Al forzar la carga de la zona se generó: el escaneo de la región halló una sola agrupación de bloques propios (banderas, hoguera, yunques, pilares), con base en y=70 y techo en y=82, y terreno alrededor en y≈69–71. Sin errores en el registro. El servidor se detuvo con `stop` (código 0). | `DCC-007`: implementar el spawner de oleadas con presupuesto |
| S-005 | 2026-12-28 | 2 | Se diseñó y generó la plantilla del Bastión del Alba (`bastion_alba/start.nbt`, 33×13×45): entrada, torres, patio, cocina, armería, pasillo y arena del jefe con coberturas y salida trasera tapiada. Se añadió el script reproducible `tools/generate_bastion.mjs`. | La búsqueda en anchura del generador confirmó el recorrido entrada → pasillo → arena, y el acceso a cocina y armería. En el servidor dedicado se colocó con `/place template` y se comprobaron bloques clave con `/execute if block`: marco de la puerta, suelo, bandera, pilares, luces de la arena y brecha trasera. El servidor se detuvo con `stop` (código 0) y no hubo errores. | `DCC-006`: registrar la estructura del Bastión y su generación por bioma |
| S-004 | 2026-12-28 | 1 | Se añadieron pruebas automáticas con JUnit 5 para el id del mod, los valores por defecto y las rutas de la configuración. Se marcó la Fase 1 como completada. | `./gradlew test` pasó con 3 pruebas, 0 fallos y 0 errores. `./gradlew build` sigue pasando. | `DCC-005`: construir y exportar la plantilla del Bastión del Alba |
| S-003 | 2026-12-28 | 1 | Se añadió la configuración común base (`worldgen`, `combat`, `loot`, `camp`, `debug`) con recarga en caliente. Se añadió el comando `/dcc` con ayuda y `/dcc diagnose`, con traducciones al español y al inglés. | `./gradlew build` pasó. En el servidor dedicado, por RCON, `/dcc` y `/dcc diagnose` respondieron. Se generó `run/config/dubaichocolate_craft-common.toml`; al editar `separationMultiplier`, `maxPartySize` y `logPlacement` con el servidor en marcha, `/dcc diagnose` mostró los valores nuevos. El servidor se detuvo con `stop` y salió con código 0. | `DCC-005`: construir y exportar la plantilla del Bastión del Alba |
| S-002 | 2026-12-28 | 1 | Se confirmaron nombre, id `dubaichocolate_craft`, paquete `com.dubaichocolate.craft`, autor `Chico-Estudioso` y licencia (ADR-011 y ADR-012). Se instaló Temurin 21 en `~/.jdks/temurin-21`. Se fijaron versiones: NeoForge 21.1.269, ModDevGradle 2.0.152, Gradle 9.2.1 y Parchment 2024.11.17 (ADR-014). Se creó el proyecto Gradle base con el mod vacío, el wrapper oficial y la guía de compilación. | `./gradlew build` pasó y generó `build/libs/dubaichocolate_craft-0.1.0.jar`. El servidor de desarrollo arrancó y cargó el mod (`Done (13.455s)`). El cliente abrió su ventana, cargó el mod (`mod/dubaichocolate_craft`) y quedó en el bucle de render; el sonido se desactivó por falta de dispositivo de audio. Ambos procesos se detuvieron a mano; el código de salida no es cero por esa detención. | `DCC-004`: añadir configuración base y el comando `/dcc` |
| S-001 | 2026-12-28 | 0 | Se confirmó Chocolate Quest como referencia y NeoForge como cargador. Se creó la documentación base: visión, referencia, diseño de dungeons, arquitectura, roadmap, changelog, seguimiento, decisiones y convenciones. | Revisión de enlaces internos y coherencia entre documentos. Sin código ni compilación porque todavía no existe proyecto. | `DCC-002`: fijar versiones y verificar la plantilla de NeoForge 1.21.1 |

## Problemas conocidos

- El equipo no tiene dispositivo de audio: el cliente de desarrollo muestra errores de OpenAL/ALSA y desactiva sonido y música. No impide jugar ni probar el mod.
- Java 21 está instalado en `~/.jdks/temurin-21`, pero no en el `PATH` del sistema. Hay que usar `JAVA_HOME` o configurarlo en el editor.
- La activación real del spawner de oleadas con un jugador (supervivencia, creativo y muerte de oleadas) está pendiente de prueba manual en `DCC-011`: sin cliente conectado no hay jugador en el servidor dedicado.
- El combate real y el renderizado de los enemigos de ceniza (golpe avisado, disparos con ballesta, respeto del radio, no atacar en creativo y aspecto visual) están pendientes de prueba manual en `DCC-011`; en la sesión S-008 solo se comprobó su registro y sus datos en servidor dedicado.
- Las pruebas manuales del jefe Alcaide de Ceniza (dos fases, ataques avisados, invocaciones, barra de jefe, cierre y apertura de la arena y reinicio sin jugadores), de los cofres y de la Placa de Ceniza están pendientes de que el usuario las haga en su equipo (`DCC-011`). El cliente local de desarrollo no se usa por problemas al abrirse en este equipo.
- Los subcomandos `/dcc dungeon list`, `/dcc dungeon place <familia> [pos]` y `/dcc dungeon locate <familia>` están compilados y tienen pruebas unitarias, pero no se han ejecutado en un servidor en marcha; se prueban en `DCC-011`.
- La carga de definiciones de expedición (`ExpeditionReloadListener`) y la recarga con `/reload` están compiladas y el validador tiene pruebas unitarias, pero no se han probado en un servidor en marcha. La referencia de `seal` ya existe como objeto (`cacao_seal`), pero el listener todavía no comprueba que exista; `blueprint` solo se valida de formato.
- Pendiente de probar en juego (S-012): la pantalla del Cuaderno de Expedición, la entrega del Sello de Cacao, el descubrimiento al acercarse al Núcleo, `/dcc dungeon info`, `/dcc dungeon reset`, la Puerta de Sello, el escalado de vida del jefe por grupo y el Nido de la Hilandera en mundo nuevo (generación subterránea a y=-24, enemigos, telarañas, jefe y puerta de sello). El cliente local no se usa por problemas al abrirse.
- En el estado de instancia, las oleadas agotadas y las puertas abiertas están en el modelo pero todavía no se anotan solas; los cofres abiertos y el jefe derrotado sí. `/dcc dungeon reset` reinicia instancias y spawners.
- El Nido de la Hilandera no cierra su arena al empezar la pelea (ADR-016) y su jefe usa golpe avisado, telarañas e invocaciones en dos fases, sin salto de embestida.

## Decisiones pendientes que afectan al siguiente paso

- `ADR-004` a `ADR-006`: enfoque de generación, carga de datos y estado. Se confirman al probar la API real de 1.21.1.
- `ADR-007` a `ADR-009` y `ADR-013`: toque propio, alcance, armas de fuego y presentación visual. Siguen como propuestas hasta la fase que las use.

## Preguntas abiertas

- ¿El gancho y las botas deben sentirse como homenaje directo o buscamos mecánicas más distintas?
- ¿La Ruta del Cacao se queda dentro del cuaderno o también se refleja en logros?

Las respuestas se anotan como decisión. Las preguntas que no bloquean no se responden con prisa.

## Cuándo se revisa este documento

- Al final de cada sesión.
- Al cerrar cada fase, con una revisión completa del roadmap.
- Cuando cambia el alcance o aparece un bloqueo.
- Antes de publicar cualquier versión.

No se usan fechas de entrega estimadas. Se usan estados, prioridades y el siguiente paso concreto.
