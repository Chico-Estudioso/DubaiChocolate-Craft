# Seguimiento del proyecto

Este es el documento que se mira primero al empezar una sesión. Si hay dudas sobre qué toca hacer, manda este archivo. Se actualiza al final de cada sesión, sin excepciones.

## Estado actual

| Campo | Valor |
| --- | --- |
| Fase actual | Fase 1 — Base NeoForge (siguiente) |
| Fase anterior | Fase 0 — Documentación y decisiones (completada) |
| Versión en desarrollo | `0.1.0` (sin código todavía) |
| Última sesión | `S-001`, 2026-12-28 |
| Próximo paso | `DCC-002`: fijar versiones exactas y verificar la plantilla de NeoForge 1.21.1 |
| Bloqueos | Ninguno |

## Tablero

Estados: `Backlog`, `Lista`, `En curso`, `Bloqueada`, `Hecha`. Las tareas de una fase se añaden cuando la fase anterior está cerca de cerrarse, salvo las que ya están definidas aquí.

| ID | Tarea | Fase / versión | Prioridad | Estado | Depende de | Criterio de hecho |
| --- | --- | --- | --- | --- | --- | --- |
| DCC-001 | Crear la base documental del proyecto | 0 / `0.0.0` | P0 | **Hecha** | — | Documentos creados, enlaces internos revisados y primera sesión anotada |
| DCC-002 | Elegir versión exacta de NeoForge y del complemento de Gradle; verificar Java 21 y la plantilla oficial de 1.21.1 | 1 / `0.1.0` | P0 | **Lista** | — | Decisión anotada en `05-decisiones.md`; `java -version` comprobado; fuente oficial enlazada |
| DCC-003 | Crear el proyecto Gradle mínimo con el mod vacío | 1 / `0.1.0` | P0 | Backlog | DCC-002 | `./gradlew build` pasa; cliente y servidor arrancan; repositorio limpio de mundos y archivos temporales |
| DCC-004 | Añadir configuración base y el comando `/dcc` | 1 / `0.1.0` | P0 | Backlog | DCC-003 | El comando responde en un mundo; la configuración se genera y se puede cambiar |
| DCC-005 | Construir y exportar la plantilla del Bastión del Alba | 2 / `0.1.0` | P0 | Backlog | DCC-003 | Plantilla `.nbt` en recursos; recorrido completable; reglas de construcción cumplidas |
| DCC-006 | Registrar la estructura del Bastión y su generación por bioma | 2 / `0.1.0` | P0 | Backlog | DCC-003, DCC-005 | Aparece en mundo nuevo en biomas templados; no flota; no se duplica |
| DCC-007 | Implementar el spawner de oleadas con presupuesto | 2 / `0.1.0` | P0 | Backlog | DCC-003 | Genera oleadas limitadas; no se activa en creativo; guarda su estado al descargar chunks |
| DCC-008 | Implementar Guardia de Ceniza y Ballestero de Ceniza | 2 / `0.1.0` | P0 | Backlog | DCC-007 | Atacan con roles distintos; respetan el radio de la instancia; sueltan botín |
| DCC-009 | Implementar al Alcaide de Ceniza con dos fases y arena | 2 / `0.1.0` | P0 | Backlog | DCC-007 | Dos fases, ataques avisados, arena que se cierra y se abre, reinicio sin jugadores |
| DCC-010 | Añadir cofres y recompensa del jefe del Bastión | 2 / `0.1.0` | P0 | Backlog | DCC-006, DCC-009 | Cofres con botín de nivel 1; recompensa garantizada del jefe al morir |
| DCC-011 | Pasar la lista de pruebas de `0.1.0` y cerrar la documentación de la versión | 2 / `0.1.0` | P0 | Backlog | DCC-004 a DCC-010 | Lista de pruebas manuales de `03-arquitectura-tecnica.md` pasada; changelog y roadmap actualizados |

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
| S-001 | 2026-12-28 | 0 | Se confirmó Chocolate Quest como referencia y NeoForge como cargador. Se creó la documentación base: visión, referencia, diseño de dungeons, arquitectura, roadmap, changelog, seguimiento, decisiones y convenciones. | Revisión de enlaces internos y coherencia entre documentos. Sin código ni compilación porque todavía no existe proyecto. | `DCC-002`: fijar versiones y verificar la plantilla de NeoForge 1.21.1 |

## Problemas conocidos

Ninguno. Todavía no hay código.

## Decisiones pendientes que afectan al siguiente paso

- `ADR-011`: confirmar si el nombre, el id de mod y el grupo de paquetes se quedan como están antes de crear el proyecto. Cambiarlos después de publicar es costoso.
- `ADR-012`: licencia del proyecto. No bloquea la Fase 1, sí bloquea cualquier publicación.
- `ADR-004` a `ADR-006`: enfoque de generación, carga de datos y estado. Se confirman al probar la API real de 1.21.1.

## Preguntas abiertas

- ¿El nombre final será DubaiChocolate-Craft o cambiaremos antes de `0.1.0`?
- ¿Qué licencia queremos para el código y para los recursos?
- ¿El gancho y las botas deben sentirse como homenaje directo o buscamos mecánicas más distintas?
- ¿La Ruta del Cacao se queda dentro del cuaderno o también se refleja en logros?

Las respuestas se anotan como decisión. Las preguntas que no bloquean no se responden con prisa.

## Cuándo se revisa este documento

- Al final de cada sesión.
- Al cerrar cada fase, con una revisión completa del roadmap.
- Cuando cambia el alcance o aparece un bloqueo.
- Antes de publicar cualquier versión.

No se usan fechas de entrega estimadas. Se usan estados, prioridades y el siguiente paso concreto.
