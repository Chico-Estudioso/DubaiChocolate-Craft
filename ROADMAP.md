# Roadmap

Este roadmap es una guía de trabajo, no una promesa de fechas. El orden puede cambiar si una prueba o un problema técnico lo justifica. Cada cambio de orden se anota en [docs/05-decisiones.md](docs/05-decisiones.md).

## Leyenda

- `[x]` Hecho y comprobado.
- `[ ]` Pendiente.
- **Tamaño:** S (una sesión corta), M (varias sesiones), L (una fase grande que puede dividirse).
- **Prioridad:** P0 imprescindible para el hito, P1 importante, P2 se puede mover a otra versión.

## Resumen de versiones

| Versión | Nombre | Objetivo |
| --- | --- | --- |
| `0.0.0` | Documentación | Tener claro qué hacemos y cómo lo seguimos |
| `0.1.0` | Primer viaje | Base NeoForge y una dungeon de nivel 1 jugable de principio a fin |
| `0.2.0` | Expediciones | Sellos, cuaderno, generación por datos y segunda familia |
| `0.3.0` | Ruta de la costa | Campamento, barco pirata y comercio básico |
| `0.4.0` | Rutas extremas | Fortaleza de escarcha, ciudad del Nether y fortaleza olvidada |
| `0.5.0` | Reliquias | Objetos de exploración, jefes pulidos y botín con planos |
| `0.6.0` | Dungeons propias | Exportar e importar dungeons y mejorar el multijugador |
| `0.9.0` | Pulido | Rendimiento, compatibilidad, configuración y documentación de jugador |
| `1.0.0` | Estable | Contenido principal completo y estable |

---

## Fase 0 — Documentación y decisiones (`0.0.0`) — Completada

**Tamaño:** M · **Prioridad:** P0

- [x] Confirmar referencia principal: Chocolate Quest (dungeons), no Chocolate Craft.
- [x] Confirmar cargador: NeoForge para Minecraft 1.21.1.
- [x] Separar con claridad el mod original del nuestro y fijar una política de contenido propio.
- [x] Escribir visión, pilares y límites.
- [x] Documentar el original y sus lecciones.
- [x] Diseñar la primera propuesta de familias, niveles, jefes, encuentros y botín.
- [x] Definir la arquitectura técnica inicial.
- [x] Crear roadmap, changelog, seguimiento, decisiones y convenciones de trabajo.
- [x] Registrar la primera sesión.

**Salida:** documentación coherente, sin contradicciones entre documentos.

---

## Fase 1 — Base NeoForge — Completada

**Tamaño:** M · **Prioridad:** P0 · **Entra en:** `0.1.0`

- [x] Elegir versión exacta de NeoForge 21.1.x y de la plantilla de Gradle. Anotar la decisión (ADR-014).
- [x] Crear el proyecto con Java 21, `gradlew` y el id de mod `dubaichocolate_craft`.
- [x] Arrancar cliente y servidor dedicado con el mod vacío.
- [x] Fijar el grupo de paquetes y la estructura de carpetas (ADR-011).
- [x] Añadir configuración común básica.
- [x] Añadir el comando `/dcc` con subcomandos de diagnóstico.
- [x] Añadir una prueba automática mínima de carga y una comprobación manual de arranque.
- [x] Documentar cómo compilar, ejecutar y probar en [`docs/03-arquitectura-tecnica.md`](docs/03-arquitectura-tecnica.md).

**Salida:** proyecto que compila, abre un mundo y ejecuta `/dcc`.

---

## Fase 2 — Primera expedición jugable (`0.1.0`) — En curso

**Tamaño:** L · **Prioridad:** P0

**Dungeon piloto:** Bastión del Alba, nivel 1, biomas templados.

- [x] Construir y exportar la plantilla de la dungeon con pasillo, salas, arena de jefe y salida.
- [x] Registrarla como estructura generada con el sistema de piezas de Minecraft.
- [x] Configurar bioma, separación, altura y aparición en mundo nuevo.
- [x] Añadir un modo de prueba con `/dcc dungeon place <familia>`. (También `/dcc dungeon list` y `/dcc dungeon locate <familia>`; compilado y con pruebas unitarias, pendiente de ejecutar en el servidor en `DCC-011`.)
- [x] Añadir dos enemigos propios con roles distintos: uno cuerpo a cuerpo y uno a distancia. (Guardia de Ceniza y Ballestero de Ceniza; comportamiento en combate y renderizado pendientes de prueba con jugador real en `DCC-011`.)
- [x] Añadir un jefe con dos fases, ataques avisados y arena que se cierra y se abre sin dejar al jugador atrapado. (Alcaide de Ceniza; pendiente de prueba manual con jugador real en `DCC-011`.)
- [x] Colocar cofres con botín de nivel 1 y una recompensa garantizada del jefe. (Dos cofres de nivel 1 en la plantilla, cofre del jefe en la arena y Placa de Ceniza garantizada al morir el Alcaide; pendiente de prueba manual en `DCC-011`.)
- [x] Añadir un bloque de aparición de oleadas con presupuesto limitado. No debe activarse en creativo. (Falta la prueba con jugador real; se cubre en la lista de pruebas de `DCC-011`.)
- [x] Impedir que la dungeon se genere dos veces en el mismo sitio y limitar su frecuencia. (El conjunto de estructura es de tipo `random_spread` de una sola pieza con espaciado 32, separación mínima 12 y frecuencia 0.5; pendiente de confirmar en mundo nuevo en `DCC-011`.)
- [ ] Probar en mundo nuevo, mundo existente, un jugador y dos jugadores.
- [ ] Anotar resultados, problemas conocidos y ajustes.

**Salida:** una persona puede encontrar el Bastión, limpiarlo, matar al jefe, abrir el cofre y salir sin comandos.

**No entra todavía:** sellos, cuaderno, más familias, reliquias, comercio.

---

## Fase 3 — Sistema de expediciones (`0.2.0`) — En curso

**Tamaño:** L · **Prioridad:** P0

- [x] Definir el formato JSON de una expedición: familia, nivel, estructura, bioma, jefe, encuentros, botín y sello. (Formato en `data/dubaichocolate_craft/dungeon/<familia>.json`, validador `ExpeditionValidator` y pruebas unitarias; el bioma queda en la estructura `jigsaw`, no en la definición.)
- [x] Cargar las definiciones en el servidor y recargarlas con `/reload`. (Listener `ExpeditionReloadListener` y comando `/dcc reload`; las definiciones inválidas se registran y no se cargan. Pendiente la prueba real en un servidor en marcha.)
- [x] Añadir el Cuaderno de Expedición con descubrimientos, niveles y completados. (Objeto `expedition_book` y pantalla `ExpeditionBookScreen`; pendiente de ver la pantalla en el cliente real.)
- [x] Añadir el Sello de Cacao: garantizado la primera vez que cada jugador vence al jefe de una familia. (`cacao_seal` y `ExpeditionProgress`; pendiente de probar con jugador real.)
- [x] Guardar el estado por dungeon: jefe derrotado, cofres abiertos, oleadas agotadas y puertas. (Jefe derrotado y cofres abiertos se anotan solos; oleadas y puertas quedan en el modelo y se reinician con `/dcc dungeon reset`; falta enganchar las oleadas agotadas y las puertas al estado.)
- [x] Añadir un núcleo de expedición que identifique cada dungeon generada. (`expedition_core` con familia y posición; colocado en las plantillas del Bastión y del Nido.)
- [x] Añadir llaves de sello reutilizables dentro de su dungeon y un modo de recuperarlas si se pierden. (`seal_key`, `seal_door` y entrega desde el Núcleo si el jefe sigue vivo.)
- [x] Ajustar la dificultad según el número de jugadores dentro de la dungeon, con límite y opción de desactivar. (`PartyRules`: vida del jefe y tope de oleadas según jugadores y configuración.)
- [x] Añadir la segunda familia: Nido de la Hilandera, nivel 2, subterráneo. (Plantilla, estructura, definición, dos enemigos, jefe y botines; pendiente de probar en mundo nuevo.)
- [ ] Añadir pruebas del formato JSON y de la carga con `/reload`. (Pruebas del formato y de los archivos hechas; falta probar la carga con `/reload` en un servidor en marcha.)
- [x] Actualizar el changelog y la documentación de jugador. (Documentación técnica y changelog al día; la guía de jugador llega en `0.9.0`.)

**Salida:** dos familias jugables, progreso persistente y definiciones editables por datos.

**Pendiente para cerrar `0.2.0`:** pruebas en un servidor/mundo real (carga de definiciones con `/reload`, Nido en mundo nuevo, cuaderno, sello y puertas).

---

## Fase 4 — Familias y campamento (`0.3.0` y `0.4.0`) — En curso

**Tamaño:** L · **Prioridad:** P1

### `0.3.0` — Ruta de la costa

- [x] Campamento de Expedición: estructura segura, mesa de planos y comerciante. (Plantilla `tools/generate_camp.mjs`, estructura jigsaw, Mesa de Planos `camp_table`, comerciante `camp_merchant` colocado en la plantilla y zona segura `CampSafety` que cancela la aparición natural de mobs hostiles a 24 bloques; pendiente probar en mundo nuevo.)
- [x] La Presa Dorada: barco pirata en costa u océano, nivel 2, con capitana y bodega de botín. (Plantilla, estructura, definición, Corsario, Ballestero de Abordaje, jefa Capitana Marea Negra, Tela de Vela Encantada y botines; pendiente probar en mundo nuevo.)
- [x] Compra de suministros con materiales de expedición. (Mesa de Planos y `/dcc camp buy`, cerca de la mesa.)
- [x] Interfaz de planos: gastar sellos y materiales para desbloquear reliquias. (Menú clicable en el chat y `/dcc camp unlock`; desbloquea el plano en el progreso, la reliquia física llega en la Fase 5.)

### `0.4.0` — Rutas extremas

- [x] Fortaleza de Escarcha: nivel 3, biomas fríos, con braseros que dan respiro y un jefe glacial. (Hecho: familia `fortaleza_escarcha`, plantilla `tools/generate_fortress.mjs`, `frost_sentinel`, `mist_hunter`, jefe `glacial_custodian`, `frost_core`, botín, texturas y traducciones. Los braseros de alma encendidos quitan congelación al jugador a 6 bloques en horizontal y 4 en vertical (`FrostComfort`). Pendiente probar en juego.)
- [x] Ciudad de Obsidiana: nivel 3, dimensión del Nether, con distritos, lava y un cónsul. (Hecho: familia `ciudad_obsidiana`, plantilla `tools/generate_obsidian.mjs`, `ember_legionary`, `cinder_warlock`, jefe `obsidian_consul`, `forged_obsidian`, botín, texturas y traducciones. Compilada y con pruebas automáticas; falta probar en juego.)
- [x] Fortaleza Olvidada: nivel 4, subterránea, con autómatas y un guardián final. (Hecho: familia `fortaleza_olvidada`, plantilla `tools/generate_forgotten.mjs`, `forgotten_automaton`, `forgotten_sentry`, jefe `forgotten_guardian`, `forgotten_core`, botín, texturas y traducciones. Compilada y con pruebas automáticas; falta probar en juego.)
- [ ] Revisar la separación y la frecuencia de todas las familias en un mundo de prueba.
- [ ] Revisar que ninguna estructura flote, corte aldeas o bloquee la salida de una cueva de forma grave.

**Salida:** seis familias de dungeon más el campamento.

**Nota:** si una familia no alcanza la calidad mínima, se mueve a `0.5.0` antes que publicarla a medias.

---

## Fase 5 — Reliquias, jefes y botín (`0.5.0`) — En curso

**Tamaño:** L · **Prioridad:** P1

- [x] Gancho de expedición: tirar un gancho, tirar de la cuerda y acercarse a una pared. Con enfriamiento y sin atravesar bloques. (Hecho: `expedition_hook` tira del jugador hacia el primer bloque sólido a 24 bloques como máximo; enfriamiento de 3 s; `ExpeditionHookItem`. Pendiente probar en juego.)
- [x] Botas de niebla: salto extra controlado y caída lenta con coste o enfriamiento. (Hecho: `mist_boots`, armadura propia `mist`; agachado en el aire mientras cae da un salto extra y caída lenta de 4 s, con enfriamiento de 3 s; `MistBootsItem`. Pendiente probar en juego.)
- [x] Armadura pesada: más protección, menos movilidad. (Hecho: `heavy_armor`, peto con material `heavy` de 8 de defensa y dureza 2; mientras se lleva puesto aplica Lentitud I; `HeavyArmorItem`. Pendiente probar en juego.)
- [x] Armas elementales: fuego, hielo o rayo con efectos claros y resistencias. (Hecho: `elemental_blade`, espada de fuego con base de netherite que prende fuego al enemigo durante 4 segundos; `ElementalBladeItem`. Pendiente probar en juego.)
- [x] Planos de reliquia: se desbloquean con sello y materiales; la reliquia se fabrica en el campamento. (Hecho: catálogo `RelicCatalog`, botón en la Mesa de Planos y `/dcc camp craft <reliquia>`; exige el plano desbloqueado y consume los materiales. Las cinco reliquias están en el catálogo: `expedition_hook`, `mist_boots`, `heavy_armor`, `elemental_blade` y `threshold_amulet`.)
- [x] Botín de jefe: sello garantizado la primera vez, materiales siempre y reliquia con posibilidad de caer. (Hecho: `BossRewardCatalog` y `BossRewardRules`; al morir el jefe, cada participante recibe el material de su familia y una tirada de reliquia con probabilidad del 20 % en las familias que la tienen; el sello sigue siendo garantizado la primera vez. Pendiente probar en juego.)
- [x] Protección contra duplicados: si la reliquia ya está desbloqueada, esa tirada se convierte en materiales. (Hecho: si la reliquia estaba en el progreso del jugador, la tirada se convierte en el doble de material de familia y se avisa en el chat. Pendiente probar en juego.)
- [x] Revisar todos los jefes: aviso previo de cada ataque, ventana de castigo, reinicio si se atasca y recompensa clara. (Hecho: los seis jefes usan ataques avisados con ventana de castigo; las telarañas de La Hilandera ahora avisan con sonido y partículas antes de ralentizar; los cinco jefes de T2 a T4 reinician la pelea (vida completa, fase 1, invocados retirados y vuelta al inicio) tras 10 s sin jugadores a 32 bloques, con reglas puras en `BossResetRules`; la recompensa de todos los jefes pasa por `ExpeditionRewards`; si un jefe pasa 5 s sin camino hacia su objetivo, se recoloca a su lado (`DungeonMob.tickStuck`); el botín anuncia en el chat el material recibido (`boss_material`). Pendiente probar en juego.)
- [ ] Pruebas de equilibrio en solitario y en grupo de hasta cuatro jugadores.

**Salida:** las reliquias se obtienen jugando y no dependen solo de la suerte.

**Fuera de esta fase:** armas de fuego. Se estudiarán como módulo opcional solo si el equilibrio base está cerrado.

---

## Fase 6 — Dungeons propias y multijugador (`0.6.0`) — Pendiente

**Tamaño:** L · **Prioridad:** P2

- [x] Exportar una zona construida a una plantilla válida para el mod, con guía paso a paso. (Hecho: `/dcc dungeon export <familia> <desde> <hasta>` guarda la plantilla en `<mundo>/generated/dubaichocolate_craft/structures/<familia>/start.nbt`, exige un Núcleo de Expedición y le escribe la familia; reglas puras en `TemplateExportRules`; guía en `docs/06-guia-dungeons-propias.md`. Pendiente probar en juego.)
- [ ] Importar una dungeon propia como paquete de datos con su archivo de definición.
- [ ] Validar la definición al cargar: campos obligatorios, referencias, jefe, botín y tamaño.
- [ ] Mostrar errores claros en el registro y en un comando de diagnóstico.
- [ ] Estado compartido de la dungeon en multijugador: puertas, jefe, cofres y oleadas.
- [ ] Botín de jefe por jugador participante, con opción de desactivar.
- [ ] Revisar qué pasa si un jugador sale y entra, muere, se desconecta o cambia de dimensión.

**Salida:** una persona puede crear una dungeon sencilla, cargarla y jugarla con amigos.

---

## Fase 7 — Pulido y compatibilidad (`0.9.0`) — Pendiente

**Tamaño:** L · **Prioridad:** P0 para `1.0.0`

- [ ] Medir el coste de generar y cargar dungeons en un mundo de prueba. Anotar cifras reales, no impresiones.
- [ ] Revisar límites de mobs, oleadas y entidades por zona.
- [ ] Añadir etiquetas de bioma y dimensión para que otros paquetes de datos puedan ajustar la generación.
- [ ] Revisar compatibilidad con biomas de mods habituales mediante etiquetas, sin código específico.
- [ ] Revisar comando `/dcc` completo: listar, localizar, colocar, diagnosticar y recargar.
- [ ] Escribir guía de instalación, configuración y resolución de problemas.
- [ ] Escribir guía de creador de dungeons si la Fase 6 está cerrada.
- [ ] Revisar textos, nombres y traducciones (español e inglés como mínimo).
- [ ] Revisar la licencia y los créditos.
- [ ] Congelar contenido nuevo y pasar a corregir solo errores.

**Salida:** versión candidata con lista de problemas conocidos.

---

## Fase 8 — Versión estable (`1.0.0`) — Pendiente

**Tamaño:** M · **Prioridad:** P0

- [ ] Cerrar todos los P0 y P1 abiertos.
- [ ] Probar un mundo nuevo de principio a fin.
- [ ] Probar un mundo existente con el mod añadido y con el mod retirado.
- [ ] Probar servidor dedicado con al menos dos jugadores.
- [ ] Publicar changelog final, guía de instalación y créditos.
- [ ] Etiquetar la versión en Git.

**Salida:** primera versión estable.

---

## Fuera de alcance por ahora

Estas ideas no están prohibidas, pero no se trabajan hasta que el núcleo esté estable:

- Armas de fuego y munición.
- Dimensiones propias.
- Sistema de facciones complejo.
- Motor de misiones y diálogos con ramificaciones.
- Más de 200 objetos nuevos.
- Compatibilidad con cargadores distintos de NeoForge.
- Versiones de Minecraft distintas de 1.21.1.
- PvP competitivo o equilibrio para servidores de facciones.

Si alguna entra, se hace como módulo opcional y con una decisión registrada.

## Riesgos y cómo los controlamos

| Riesgo | Señal de alarma | Respuesta |
| --- | --- | --- |
| El alcance crece demasiado | Una versión acumula familias y sistemas nuevos | Mover contenido a la versión siguiente y cerrar primero el hito actual |
| La generación pesa demasiado | Tirones al explorar o al cargar chunks | Reducir tamaño y frecuencia; medir antes de culpar al mod |
| Los jefes son esponjas de vida | La pelea se alarga sin decisiones nuevas | Cambiar vida por fases, ataques y ventanas de castigo |
| El botín depende de la suerte | Jugadores repiten la misma dungeon sin avanzar | Sello garantizado, planos y protección contra duplicados |
| El proyecto se estanca | Varias semanas sin una salida jugable | Volver al hito más pequeño que se pueda probar |
| Problemas legales | Copiar recursos o nombres del original | Contenido propio, revisión antes de publicar |

## Revisión del roadmap

Al cerrar cada fase:

1. Comprobar cada casilla contra una prueba real.
2. Mover lo que no se haya cumplido.
3. Actualizar la tabla de versiones de este archivo y del [README](README.md).
4. Anotar la revisión en [docs/04-seguimiento.md](docs/04-seguimiento.md).
