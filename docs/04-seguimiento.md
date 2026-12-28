# Seguimiento del proyecto

Este es el documento que se mira primero al empezar una sesión. Si hay dudas sobre qué toca hacer, manda este archivo. Se actualiza al final de cada sesión, sin excepciones.

## Estado actual

| Campo | Valor |
| --- | --- |
| Fase actual | Fase 2 — Primera expedición jugable (en curso) |
| Fase anterior | Fase 1 — Base NeoForge (completada) |
| Versión en desarrollo | `0.1.0` (base, configuración, `/dcc`, pruebas, Bastión generado y spawner de oleadas; enemigos y jefe pendientes) |
| Última sesión | `S-007`, 2026-12-28 |
| Próximo paso | `DCC-008`: implementar Guardia de Ceniza y Ballestero de Ceniza |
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
| DCC-008 | Implementar Guardia de Ceniza y Ballestero de Ceniza | 2 / `0.1.0` | P0 | Lista | DCC-007 | Atacan con roles distintos; respetan el radio de la instancia; sueltan botín |
| DCC-009 | Implementar al Alcaide de Ceniza con dos fases y arena | 2 / `0.1.0` | P0 | Backlog | DCC-007 | Dos fases, ataques avisados, arena que se cierra y se abre, reinicio sin jugadores |
| DCC-010 | Añadir cofres y recompensa del jefe del Bastión | 2 / `0.1.0` | P0 | Backlog | DCC-006, DCC-009 | Cofres con botín de nivel 1; recompensa garantizada del jefe al morir |
| DCC-011 | Pasar la lista de pruebas de `0.1.0` y cerrar la documentación de la versión | 2 / `0.1.0` | P0 | Backlog | DCC-004 a DCC-010 | Lista de pruebas manuales de `03-arquitectura-tecnica.md` pasada; changelog y roadmap actualizados |
| DCC-012 | Añadir una prueba automática mínima (id del mod y configuración) | 1 / `0.1.0` | P0 | **Hecha** | DCC-003, DCC-004 | `./gradlew test` pasa con al menos una prueba |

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
