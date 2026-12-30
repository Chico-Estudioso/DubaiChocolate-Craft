# Arquitectura técnica

Este documento explica cómo se construirá el mod. Es un plan, no una descripción de código existente. Las clases, nombres de archivo y APIs exactas se confirman contra las fuentes de NeoForge 1.21.1 al crear el proyecto.

## 1. Restricciones

- Minecraft **1.21.1**, Java **21**.
- **NeoForge 21.1.269**, **Gradle 9.2.1**, **ModDevGradle 2.0.152** y **Parchment 2024.11.17** (ADR-014).
- Un solo jar para cliente y servidor.
- Sin mixins en el diseño base. Solo se considerarán si una función no se puede hacer de otra forma y con una decisión registrada.
- Sin dependencias externas pesadas al principio. Si un modelo o una animación no se puede hacer bien con los recursos vanilla, se evalúa una librería de animación antes de añadirla.
- El servidor manda. El cliente solo dibuja y envía intenciones.
- Todo lo que pueda ser dato o etiqueta, será dato o etiqueta.

## 2. Decisiones técnicas propuestas

| Tema | Propuesta | Estado |
| --- | --- | --- |
| Herramienta de construcción | Gradle 9.2.1 con ModDevGradle 2.0.152 | Fijado en `ADR-014` |
| Generación de dungeons | Sistema de estructuras de Minecraft con piezas conectadas (*jigsaw*), plantillas `.nbt`, procesadores y conjuntos de estructura | Propuesta inicial |
| Definiciones de expedición | JSON cargado en el servidor con un listener de recarga, no como registro dinámico | Propuesta inicial |
| Identidad de una instancia | Dimensión + posición del bloque Núcleo de Expedición | Propuesta inicial |
| Estado de la instancia | `SavedData` por dimensión, con clave por posición del núcleo | Propuesta inicial |
| Progreso del jugador | Datos adjuntos al jugador de NeoForge, guardados con código | Propuesta inicial |
| Interfaz | Libro o menú propio sencillo, sincronizado por red; barra de jefe vanilla | Propuesta inicial |
| Red | Cargas útiles (*payloads*) de NeoForge para el cuaderno y avisos de estado | Propuesta inicial |
| Recursos visuales | Modelos y animaciones de estilo vanilla primero; renderizador propio solo donde haga falta | Propuesta inicial |

Cada propuesta que afecte al código se cerrará en `DCC-002` o al empezar la fase correspondiente.

## 3. Estructura prevista del proyecto

```text
DubaiChocolate-Craft/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── gradle/wrapper/
├── docs/
├── src/
│   ├── main/
│   │   ├── java/com/dubaichocolate/craft/
│   │   │   ├── DubaiChocolateMod.java
│   │   │   ├── config/
│   │   │   ├── registry/
│   │   │   ├── dungeon/          # Definiciones, familias, niveles, estado
│   │   │   ├── structure/        # Piezas, procesadores, colocación
│   │   │   ├── block/            # Núcleo, spawner, puerta de sello
│   │   │   ├── blockentity/
│   │   │   ├── entity/           # Mobs, jefes y control de fases
│   │   │   ├── item/             # Reliquias, llaves, cuaderno
│   │   │   ├── expedition/       # Sellos, planos, progreso, escalado
│   │   │   ├── loot/             # Funciones y condiciones propias
│   │   │   ├── command/          # /dcc
│   │   │   ├── network/
│   │   │   └── data/             # Generadores de datos
│   │   ├── templates/
│   │   │   └── META-INF/         # Plantilla de neoforge.mods.toml
│   │   └── resources/
│   │       ├── assets/dubaichocolate_craft/
│   │       └── data/dubaichocolate_craft/
│   │           ├── dungeon/              # Definiciones de expedición
│   │           ├── worldgen/structure/
│   │           ├── worldgen/structure_set/
│   │           ├── worldgen/template_pool/
│   │           ├── worldgen/processor_list/
│   │           ├── tags/worldgen/biome/has_structure/
│   │           ├── structure/            # Plantillas .nbt
│   │           ├── loot_table/
│   │           ├── recipe/
│   │           └── tags/
│   └── test/java/com/dubaichocolate/craft/
├── CHANGELOG.md
├── CONTRIBUTING.md
├── README.md
└── ROADMAP.md
```

El grupo `com.dubaichocolate.craft`, el id de mod `dubaichocolate_craft`, la clase `DubaiChocolateMod` y el comando `/dcc` están fijados en `ADR-011`. El proyecto base se creó en `DCC-003`; las carpetas de contenido se añadirán cuando hagan falta.

## 4. Registro de contenido

- Usar `DeferredRegister` para bloques, objetos, entidades, efectos, sonidos, creatividades y demás registros.
- Los ids llevan el espacio de nombres `dubaichocolate_craft`: por ejemplo, `dubaichocolate_craft:expedition_core`.
- Los bloques con estado propio usan `BlockEntity` y se registran con su tipo.
- Las entidades usan atributos registrados y mesas de botín propias.
- Los objetos con comportamiento usan clases propias, no una clase gigante con condicionales por id.
- Los recursos del cliente (modelos, texturas, sonidos, traducciones) viven bajo `assets/dubaichocolate_craft`.
- Los datos del servidor viven bajo `data/dubaichocolate_craft`.

### Primer lote de registros previsto

| Tipo | Id de ejemplo | Cuándo |
| --- | --- | --- |
| Bloque + entidad de bloque | `expedition_core` | Fase 2 |
| Bloque + entidad de bloque | `wave_spawner` | Fase 2 |
| Entidad | `ash_guard`, `ash_crossbowman` | Fase 2 |
| Entidad | `ash_warden` (jefe) | Fase 2 |
| Objeto | `ash_plate` (Placa de Ceniza) | Fase 2 |
| Bloque + entidad de bloque | `seal_door` | Fase 3 |
| Objeto | `expedition_book` | Fase 3 |
| Objeto | `seal_key` | Fase 3 |
| Objeto + entidad | `expedition_hook` | Fase 5 |
| Objeto | `mist_boots` | Fase 5 |

Los ids son orientativos. Se pueden renombrar antes de `0.1.0` o antes de la fase que los introduzca.

## 5. Generación del mundo

### Enfoque

Usar el sistema de estructuras de Minecraft con piezas conectadas (*jigsaw*):

1. Una **plantilla inicial** contiene la entrada y los conectores de las primeras salas.
2. Varios **conjuntos de plantillas** agrupan piezas: pasillos, salas, esquinas, arena, decoración.
3. Una **estructura** define el conjunto inicial, el tamaño máximo, la altura de inicio, la adaptación al terreno y el líquido permitido.
4. Un **conjunto de estructura** define la dispersión: separación, separación mínima y sal.
5. Una **etiqueta de bioma** decide en qué biomas puede aparecer.
6. Los **procesadores** aplican desgaste, musgo, nieve u otros cambios sin duplicar plantillas.

Ventajas: es el sistema nativo, se puede sobrescribir con paquetes de datos, funciona con etiquetas de biomas de otros mods y no obliga a escribir un generador de chunks propio.

El esquema exacto de los JSON de estructura cambia entre versiones. **No se escribirá de memoria.** En `DCC-006` se copió el formato de los archivos reales de 1.21.1. El Bastión del Alba usa una estructura `minecraft:jigsaw` de una sola pieza: `template_pool/bastion_alba/start.json` con un `minecraft:single_pool_element`, `size: 1`, `terrain_adaptation: beard_thin`, `project_start_to_heightmap: WORLD_SURFACE_WG`, `start_height.absolute: 0` y un conjunto `minecraft:random_spread` (espaciado 32, separación 12, frecuencia 0.5, sal fija). La etiqueta `data/dubaichocolate_craft/tags/worldgen/biome/has_structure/bastion_alba.json` incluye llanuras, pradera, cerezo, bosques templados y taigas no nevadas.

### Qué haremos a mano y qué con generador de datos

- A mano: estructuras, conjuntos de estructura, conjuntos de plantillas, procesadores, definiciones de expedición y mesas de botín, porque son decisiones de diseño y se leen mejor en revisiones.
- Con generador de datos cuando el proyecto lo tenga configurado: modelos de bloque y objeto, estados de bloque, etiquetas repetitivas y recetas simples.
- Las plantillas `.nbt` se guardan en `src/main/resources/data/dubaichocolate_craft/structure/`. La primera plantilla, `bastion_alba/start.nbt`, se genera con un script reproducible (`node tools/generate_bastion.mjs`) que escribe el formato NBT de 1.21.1 (DataVersion 3955), coloca los cofres con su tabla de botín en `blocks[].nbt.components` y comprueba el recorrido con una búsqueda en anchura. El script se usa porque permite regenerar la plantilla sin abrir el cliente; el resultado se valida colocándolo en un servidor real con `/place template`.

### Ubicación y terreno

- **Superficie:** usar altura proyectada a la superficie y adaptación de terreno suave. Probar en colinas, costa y nieve.
- **Subterráneo:** usar una altura constante o un rango acotado, con una entrada que conecte con cuevas o una grieta visible. Verificar que no se genere en el aire ni dentro de lava.
- **Nether:** usar altura fija dentro del rango seguro, con techo y base suficientes para que la ciudad no se corte.
- **Costa u océano:** el barco debe tener una plantilla para agua y otra para varado en tierra. La variante se elige con un procesador o con una estructura hija; se decide al construirla.
- **Integración:** evitar estructuras flotando. Los cimientos pueden ser visibles si parecen muros de contención.

### Configuración de generación

La configuración del mod y los datos del mundo tienen un límite importante: los JSON de generación no leen la configuración del mod por sí solos. Plan:

- **Fase 2:** usar conjuntos de estructura vanilla con valores fijos en JSON. Los administradores pueden sobrescribirlos con un paquete de datos.
- **Fase 3 o 4:** añadir un tipo propio de colocación, por ejemplo `dubaichocolate_craft:configurable_random_spread`, que lea la configuración del servidor y aplique:
  - activar o desactivar una familia;
  - multiplicar la separación;
  - mantener la sal fija por familia.
- Si el tipo propio resulta frágil o incompatible, se vuelve al JSON vanilla y se documenta que la generación se ajusta con paquetes de datos. No se promete una opción que no funcione.

Cambiar la generación afecta a chunks nuevos. Un `/reload` no mueve estructuras ya generadas. Para probar una configuración nueva de generación se usa un mundo nuevo.

### Límites de rendimiento

- Tamaño máximo de estructura acotado por nivel: `T1` y `T2` pequeños, `T4` solo uno por zona lejana.
- Separación mínima entre dungeons de la misma familia.
- Sin bucles de carga de chunks: una dungeon nunca debe forzar la generación de otra.
- Los spawners y jefes solo trabajan en chunks cargados.
- Las plantillas no incluyen entidades con lógica pesada; los mobs se generan por spawner o marcador al entrar.
- Medir con mundo de prueba antes de aumentar tamaños o frecuencia.

## 6. Definiciones de expedición

### Carga

Las definiciones viven en `data/dubaichocolate_craft/dungeon/<familia>.json` y se cargan en el servidor con un listener de recarga. Se recargan con `/reload`. El cliente no las lee directamente: recibe por red solo lo necesario para el cuaderno.

Motivo: es más sencillo y robusto que un registro dinámico para datos de juego, y evita problemas de sincronización en 1.21.1. Si más adelante hace falta que el cliente conozca todo el catálogo, se síncrona con una carga útil al entrar.

### Campos previstos

| Campo | Tipo | Obligatorio | Uso |
| --- | --- | --- | --- |
| `id` | texto | Sí | Id de la familia; debe coincidir con el nombre del archivo |
| `tier` | entero 0–4 | Sí | Nivel de dificultad y franja de progresión |
| `display_name` | texto o clave de traducción | Sí | Nombre visible |
| `structure` | id de estructura | Sí | Estructura que se genera o se coloca |
| `seal` | id de objeto | Sí para familias con jefe | Sello que entrega la primera victoria |
| `boss` | id de entidad | Sí para familias con jefe | Jefe de la familia |
| `encounters` | lista de perfiles | Sí | Mob roles, presupuestos y oleadas |
| `chest_loot` | id de mesa de botín | Sí | Cofres comunes |
| `boss_loot` | id de mesa de botín | Sí | Cofre del jefe |
| `blueprint` | id de reliquia o plano | No | Desbloqueo garantizado de la primera victoria |
| `arena` | rectángulo o marcadores | No | Límites para cerrar la arena y escalar |
| `party` | objeto | No | Tamaño base, máximo y multiplicadores |

Un ejemplo de formato se escribirá cuando exista el código que lo lee. Hasta entonces, este documento manda sobre los campos, no al revés.

Implementado en `S-011`: la definición del Bastión del Alba está en `data/dubaichocolate_craft/dungeon/bastion_alba.json`. Campos actuales: `id` (debe coincidir con el nombre del archivo), `tier` (0–4), `display_name` (clave de traducción), `structure`, `seal`, `boss`, `encounters` (lista no vacía de `{mob, role, budget, waves}`, con `budget` y `waves` mayores que 0), `chest_loot`, `boss_loot`, `blueprint` opcional, `arena` opcional (`half_width_x` y `half_width_z` entre 1 y 64) y `party` opcional (`base_size`, `max_size` con `max_size >= base_size`, `enabled`; por defecto 1, 4 y verdadero). El bioma no se repite en la definición: lo fija la estructura `jigsaw` del Bastión. La validación de forma vive en `ExpeditionValidator` (pura, con pruebas unitarias); las referencias a estructura, jefe, mobs y tablas de botín se comprueban en `ExpeditionReloadListener` al cargar. Las referencias a `seal` y `blueprint` solo se validan de formato por ahora. El listener se registra en `AddReloadListenerEvent`, así que se ejecuta al arrancar el servidor y en cada `/reload`; los errores se escriben en el log y la definición inválida no se carga.

### Validación

Al cargar, el servidor comprueba:

- Campos obligatorios presentes y con tipo correcto.
- `id` igual al nombre del archivo.
- Estructura, jefe, objetos y mesas de botín existen.
- Nivel entre 0 y 4.
- Presupuestos mayores que cero.
- Referencias de arena dentro de un margen razonable.
- Que una familia sin jefe no tenga sello.

Si una definición falla, se registra un error claro y esa familia se marca como inválida. No se cae el servidor por un archivo mal escrito. `/dcc diagnose` muestra el resultado.

## 7. Identidad y estado de una instancia

### Identidad

El **Núcleo de Expedición** es un bloque con entidad de bloque que se coloca en cada plantilla. La identidad de una instancia es:

```text
dimensión + posición del núcleo
```

Ventajas:

- No hace falta generar un identificador aleatorio al colocar la estructura.
- La posición del núcleo no cambia.
- Es fácil de depurar con `/dcc dungeon info`.

El núcleo no se puede romper en supervivencia. Si un administrador lo rompe en creativo, su estado queda huérfano; `/dcc diagnose` puede listar núcleos huérfanos y `/dcc dungeon recover` los reconstruye. Esta última parte es opcional para la Fase 3.

### Estado de la dungeon

Se guarda en `SavedData` por dimensión:

- Jefe derrotado.
- Salas u oleadas agotadas.
- Cofres abiertos.
- Puertas abiertas.
- Arena activa.
- Primera victoria por jugador, si se necesita para el sello.
- Fecha y hora del último reinicio.

El estado se modifica en el servidor. Los bloques que dependen de él (puertas, spawners, núcleo) se actualizan con eventos de bloque, no con comandos ni bloques de comandos ocultos.

### Progreso del jugador

- Sellos obtenidos por familia.
- Planos desbloqueados.
- Reliquias obtenidas.
- Dungeons descubiertas.
- Campamento hogar.
- Contadores de primeras victorias.

Se guarda con datos adjuntos de NeoForge en el jugador. Debe sobrevivir a la muerte, al cambio de dimensión y a la reconexión. La API exacta se prueba en la Fase 3. Si los datos adjuntos dan problemas en 1.21.1, la alternativa es `SavedData` por UUID; no se mezclan ambos sin decisión.

Implementado en `S-012` (ADR-006 y ADR-016):

- Progreso: `ExpeditionProgress` como dato adjunto `dubaichocolate_craft:expedition_progress` registrado en `ModAttachments` (`AttachmentType.serializable`). Guarda sellos, familias descubiertas, victorias por familia, planos, reliquias y campamento hogar. `ExpeditionProgressRules` contiene la regla pura de primera victoria y el conteo de sellos por nivel.
- Instancia: bloque `expedition_core` con entidad de bloque `expedition_core` (campo `family`). El estado se guarda en `DungeonStates` (`SavedData` por dimensión, nombre `dubaichocolate_craft_dungeons`) con clave por `BlockPos.asLong()` del núcleo; `DungeonInstance` guarda familia, jefe derrotado, cofres abiertos (posiciones), oleadas agotadas, puertas abiertas y último reinicio.
- Al morir un jefe, `ExpeditionRewards` busca la definición cuyo `boss` coincide, entrega el sello a los participantes (quien mata y jugadores en 48 bloques) la primera vez y marca el jefe derrotado en el núcleo más cercano. `DungeonWorldEvents` anota los cofres abiertos.
- Al acercarse un jugador a menos de 16 bloques del núcleo, se anota el descubrimiento en su progreso. Al usar el núcleo, muestra el estado de la instancia y entrega una Llave de Sello si el jugador no tiene ninguna y el jefe sigue vivo.
- `/dcc dungeon info` muestra el núcleo más cercano y `/dcc dungeon reset [radio]` reinicia instancias y spawners de oleadas cercanos.

## 8. Bloques, entidades y objetos

### Núcleo de Expedición

- Bloque con entidad de bloque.
- Guarda referencia a la definición de familia y al estado resumido.
- Al primer tick asigna su identidad si no la tiene.
- Interactuar abre el Cuaderno en la ficha de esa familia.
- No se rompe en supervivencia. En creativo, avisa antes de romperse.

### Spawner de oleadas

- Bloque `dubaichocolate_craft:wave_spawner` con entidad de bloque `wave_spawner`.
- Campos NBT: `encounter` (por defecto `bastion_alba/patio`), `mob` (por defecto `dubaichocolate_craft:ash_guard` desde `DCC-008`), `remaining` (6), `wave`, `state` (0 inactivo, 1 esperando, 2 activo, 3 agotado), `timer` y `waitTicks`.
- Solo genera si hay un jugador vivo en supervivencia o aventura a menos de 24 bloques. No cuenta jugadores en creativo ni espectador.
- Antes de cada oleada avisa con sonido (`RESPAWN_ANCHOR_CHARGE`) y partículas de humo (20 ticks). La oleada tarda 40 ticks en empezar y no supera 2 enemigos por vez.
- Comprueba el tope de activos antes de generar: 4 en solitario, +2 por jugador extra, máximo 9 (config `combat.partyScaling` y `combat.maxPartySize`). Los activos se cuentan por la etiqueta `dcc_wave_<posLong>` en un radio de 48 bloques.
- La siguiente oleada empieza cuando quedan como mucho 1 enemigo vivo de la anterior o pasan 120 ticks de espera máxima, y siempre que haya hueco en el tope.
- Los enemigos llevan la etiqueta `dcc_dungeon_mob` y la de su oleada. Se generan en suelo sólido con dos bloques de aire, a más de 4 bloques de cualquier jugador.
- Guarda su estado en la entidad de bloque al cambiar; si se descarga el chunk, conserva `encounter`, `mob`, `remaining`, `wave`, `state`, `timer` y `waitTicks`.
- El estado de instancia compartida y el apagado al morir el jefe llegan con el núcleo de expedición (Fase 3).

### Puerta de sello y barrera de arena

- La puerta de sello comprueba la llave y el estado de la instancia.
- La barrera de arena se cierra al empezar la pelea y se abre al ganar, al morir todos o al reiniciar.
- Los límites de la arena se definen con la definición o con marcadores de la plantilla. Se validan al cargar.
- Nunca se encierra a un jugador que no está en la pelea ni se impide la salida después de terminar.

### Mobs

- Clase base común solo para lo que de verdad se comparte: pertenencia a una instancia, despawn controlado, no atacar en creativo y evitar salir del radio.
- Cada mob define sus atributos, metas de IA y mesa de botín.
- Reutilizar metas vanilla de deambular, mirar, atacar cuerpo a cuerpo, atacar a distancia y evitar peligro.
- Metas propias solo para roles que lo necesiten: cubrirse, recargar, poner telaraña, empujar.
- Los mobs no modifican bloques del mundo salvo que sea una mecánica aprobada (por ejemplo, telarañas temporales de La Hilandera).
- Implementado en `DCC-008`: base `DungeonMob` (no ataca en creativo ni espectador, no se despide solo, guarda el punto de aparición en `dcc_home` y no sale de un radio de 32 bloques), `ash_guard` (22 de vida, velocidad 0.20, golpe avisado de 20 ticks, 30 de recuperación y alcance 2.5) y `ash_crossbowman` (18 de vida, ballesta en mano, `RangedCrossbowAttackGoal` con radio 14 y recarga). Ambos tienen atributos registrados, huevos de aparición, renderizador propio con texturas 64×64 generadas con `tools/generate_ash_textures.mjs` y tablas de botín en `loot_table/entities/`. Las texturas y animaciones propias se revisan visualmente en `DCC-011`.

### Jefes

- Entidad propia con controlador de fases.
- Fase = conjunto de ataques permitidos, velocidad, señales visuales y música o sonido si existe.
- Los ataques se implementan como habilidades con tres momentos: aviso, efecto, recuperación.
- La vida y el daño se definen con atributos; el escalado por grupo se aplica al aparecer y al cambiar el número de participantes.
- La barra de jefe usa `ServerBossEvent`.
- Si el jefe queda atascado o fuera de la arena, se teletransporta al punto de inicio tras unos segundos.
- El jefe no puede salir de la arena ni atravesar paredes.
- No se usan bloques de comandos ni entidades invisibles con lógica si se puede hacer con código del mod.

Implementado en `DCC-009` para el Bastión del Alba:

- Entidad `ash_warden` (Alcaide de Ceniza): 120 de vida, velocidad 0.24, daño 6, resistencia al empuje 0.6, tamaño 0.9×2.5 y renderizador humanoide escalado a 1.35 con textura propia.
- Dos fases: la fase 2 empieza al 50 % de vida (`WardenRules.phaseFor`) con rugido y partículas.
- Ataques con aviso, efecto y recuperación (`AshWardenAttackGoal`): corte amplio (aviso 20 ticks, radio 4, daño 6, recuperación 30), embestida (aviso 20 con línea de humo, 12 ticks de carrera, daño 7, recuperación 40), y en fase 2 golpe al suelo en área (aviso 30 con anillo de humo, radio 5, daño 8, recuperación 60 como ventana de castigo) e invocación de hasta dos Guardias de Ceniza con la etiqueta `dcc_boss_summon` (aviso 20, recuperación 30). Los invocados desaparecen al morir o reiniciarse el jefe.
- Arena: rectángulo de 12×6 bloques de medio ancho alrededor de `dcc_home` (ADR-015). Al entrar un jugador en supervivencia o aventura se cierra la puerta con bloques de barrera, aparece la barra de jefe y el jefe ataca. Al morir el jefe, al salir todos los jugadores o tras 200 ticks sin nadie dentro, el jefe vuelve a su punto de inicio, recupera su vida, retira los invocados y abre la arena.
- Estado en NBT: `dcc_fighting`, `dcc_phase`, `dcc_no_player_ticks` y `dcc_arena_barriers`. La geometría y la detección de la puerta están en `ArenaGeometry`, con pruebas unitarias sobre una arena sintética (`WardenRulesTest`).
- Tabla de botín `entities/ash_warden` con hierro, carbón y pedernal, más una Placa de Ceniza garantizada al morir.

### Cofres y recompensa del jefe

- Objeto `ash_plate` (Placa de Ceniza), material de la familia, con textura propia generada con `tools/generate_item_textures.mjs` y entrada en la pestaña de ingredientes. Los huevos de aparición de los tres enemigos están en la pestaña de huevos.
- `tools/generate_bastion.mjs` coloca tres cofres en la plantilla: cocina y armería con la tabla `dubaichocolate_craft:chests/bastion_t1` (botín de nivel 1: comida, flechas, pepitas, antorchas, carbón, pedernal, lingotes y manzana dorada rara) y el cofre del jefe al fondo de la arena con `dubaichocolate_craft:chests/bastion_boss` (lingotes, flechas, comida, placa, oro y manzana dorada).
- En 1.21.1 el cofre guarda su tabla de botín como componente: la entrada del bloque en la plantilla lleva `nbt.components."minecraft:container_loot"` con `loot_table` y `seed`.
- El cofre del jefe está siempre accesible en la arena en la Fase 2; su apertura compartida y el botín por jugador llegarán con el estado de instancia (Fase 3).

### Cuaderno, sellos y puertas (S-012)

- Objeto `expedition_book` (Cuaderno de Expedición): al usarlo, el servidor arma `ExpeditionBookPayload` con id, nombre, nivel, descubrimiento, sello y victorias de cada definición cargada y lo envía con `PacketDistributor.sendToPlayer`; el cliente abre `ExpeditionBookScreen`, una pantalla sencilla sin menú de contenedor. La carga útil se registra en `RegisterPayloadHandlersEvent` (`ModPayloads`) con protocolo `1`.
- Objeto `cacao_seal` (Sello de Cacao): se entrega la primera vez que un jugador vence al jefe de una familia; el progreso queda anotado aparte aunque el objeto se pierda.
- Objeto `seal_key` (Llave de Sello): no se gasta. El bloque `seal_door` (Puerta de Sello) se abre con clic derecho con la llave, no tiene colisión mientras está abierta y se cierra solo a los 100 ticks si no hay ningún jugador dentro.
- Escalado por grupo: `PartyRules` calcula el tamaño efectivo del grupo (entre `party.base_size` y `party.max_size`, o 1 si el escalado está desactivado) y multiplica la vida del jefe un 50 % por jugador extra sobre el tamaño base. El Alcaide de Ceniza aplica el multiplicador al empezar la pelea y vuelve a su vida base al reiniciarse. El tope de activos de oleadas ya usaba la configuración de grupo (`WaveRules`).
- El Nido de la Hilandera usa el mismo estado por instancia y su puerta de sello separa la cámara de huevos de la arena; la arena no se cierra durante la pelea (ADR-016).

### Reliquias

- **Gancho:** objeto con entidad propia o proyectil; cálculo en servidor; el cliente solo dibuja. No atraviesa bloques: se comprueba la línea de visión antes de enganchar. No se engancha a entidades en la primera versión.
- **Botas:** modifican el movimiento y el daño por caída; usan una carga que se recarga en el suelo; el estado se sincroniza para que el cliente muestre la carga.
- **Armadura:** atributos y resistencia al empuje; sin evento por tick si se puede resolver con atributos.
- **Armas elementales:** efecto al golpear con enfriamiento por objetivo; sin daño extra si el objetivo es inmune.
- **Amuleto:** evento de daño con carga y aviso.

Ninguna reliquia debe requerir una tecla nueva si se puede usar con clic derecho, clic izquierdo o agacharse. Si hace falta una tecla, se registra en controles y se documenta.

## 9. Red

- El servidor nunca confía en el cliente para dar objeto, abrir puerta o marcar jefe.
- Cargas útiles previstas:
  - Sincronizar el Cuaderno al abrirlo o al cambiar el progreso.
  - Mostrar carga de botas y enfriamiento del gancho.
  - Avisar de un jefe o de una arena activa si la barra vanilla no basta.
- Las cargas útiles llevan versión o un campo de protocolo para detectar mod desactualizado.
- Si el cliente no tiene el mod, no puede entrar. Se indica en los metadatos.
- No se envía el catálogo completo de definiciones si el cliente no lo necesita.

## 10. Comandos

Todos bajo `/dcc`. Nivel de permiso 2 para administración, salvo los de consulta propia.

| Comando | Qué hace | Fase |
| --- | --- | --- |
| `/dcc dungeon list` | Lista familias cargadas y su estado | 2 |
| `/dcc dungeon place <familia> [pos]` | Coloca una dungeon de prueba en la posición o delante del jugador | 2 |
| `/dcc dungeon locate <familia>` | Busca la estructura generada más cercana | 2 |
| `/dcc dungeon info` | Muestra identidad, estado y jefe de la instancia más cercana | 3 |
| `/dcc dungeon reset <radio>` | Reinicia el estado de las instancias cercanas | 3 |
| `/dcc dungeon export <familia> <desde> <hasta>` | Exporta una zona construida a una plantilla `.nbt` válida para el mod | 6 |
| `/dcc dungeon recover` | Recupera un núcleo huérfano | 3, opcional |
| `/dcc expedition status [jugador]` | Muestra sellos, planos y campamento hogar | 3 |
| `/dcc reload` | Recarga definiciones de expedición | 3 |
| `/dcc diagnose` | Muestra versión del mod y configuración; en Fase 3 también valida definiciones, referencias y núcleos huérfanos | 1 (base), ampliado en 3 |

`/dcc` sin argumentos muestra la ayuda. `/dcc diagnose` requiere nivel de permiso 2. `/dcc dungeon place` sirve para probar. No sustituye a la generación natural y no se anuncia como función de juego.

Implementado en `S-010`: `/dcc dungeon list`, `/dcc dungeon place <familia> [pos]` y `/dcc dungeon locate <familia>` requieren nivel de permiso 2. Las familias se definen en `DungeonFamilies` (`bastion_alba` y, desde `S-012`, `nido_hilandera`, cada una con su estructura y su plantilla `.../start`). `place` acepta una posición opcional; sin ella usa la posición de quien ejecuta el comando, y comprueba que todos los chunks de la plantilla estén cargados antes de colocarla. `locate` busca la estructura registrada a 100 chunks de la posición actual.

Implementado en `S-012`: `/dcc dungeon info` (núcleo más cercano en un radio de 4 chunks, requiere jugador), `/dcc dungeon reset [radio]` (por defecto 64; reinicia instancias y spawners de oleadas cargados dentro del radio), `/dcc expedition status [jugador]` (muestra sellos, descubrimientos, victorias y campamento hogar; señalar a otro jugador requiere permiso 2), `/dcc reload` (recarga recursos del servidor con `MinecraftServer.reloadResources`, lo que vuelve a ejecutar `ExpeditionReloadListener`, y muestra cuántas definiciones son válidas y cuántas tienen error) y `/dcc dungeon list` añade las definiciones cargadas con su nivel y jefe. `/dcc diagnose` añade el número de definiciones válidas y con error, y lista los errores.

Implementado en `S-013`: `/dcc dungeon place campamento` coloca la plantilla del Campamento de Expedición (no es una familia de dungeon ni tiene definición); `/dcc camp buy <compra>` y `/dcc camp unlock <plano>` ejecutan el comercio y el desbloqueo de planos si el jugador está junto a una Mesa de Planos (`CampTableBlock` y `CampTrades`; decisión en `ADR-017`).

Implementado en `S-026`: `/dcc dungeon export <familia> <desde> <hasta>` (nivel de permiso 2) copia la zona entre las dos esquinas a una `StructureTemplate` y la guarda con `StructureTemplateManager.save` en `<mundo>/generated/dubaichocolate_craft/structures/<familia>/start.nbt`. Reglas puras en `TemplateExportRules`: nombre de familia en minúsculas, números y guion bajo, que no sea una familia existente ni `campamento`, y tamaño de la zona (máximo 128 bloques por lado y 1 000 000 de bloques). El comando exige que la zona tenga al menos un Núcleo de Expedición y le escribe la familia en su NBT; si ya existe una plantilla con ese id, avisa y no la sobrescribe. Guía paso a paso en [06-guia-dungeons-propias.md](06-guia-dungeons-propias.md).

Implementado en `S-014`: el Campamento incluye el comerciante `camp_merchant` (`PathfinderMob` que abre el mismo menú al interactuar; se coloca como entidad en la plantilla) y la zona segura `CampSafety`, que escucha `FinalizeSpawnEvent` y cancela la aparición de `Monster` que no sean `DungeonMob` cuando el tipo de aparición es natural o de spawner y hay una Mesa de Planos a 24 bloques en horizontal y 16 en vertical.

## 11. Configuración

Archivo común o de servidor con `ModConfigSpec`. Categorías previstas:

- `worldgen`: activar generación, multiplicador de separación, familias activas. Solo se aplica con el tipo de colocación propio de la Fase 3/4.
- `combat`: escalado por grupo, tope de grupo, daño de mobs de dungeon, despawn.
- `loot`: sello garantizado, botín de jefe por jugador, protección contra duplicados.
- `camp`: permitir varios campamentos, límite de hogar activo.
- `debug`: registro de colocación, validación estricta, mensajes de diagnóstico.

La configuración de equilibrio debe poder cambiarse sin recompilar. Los valores por defecto viven en el código y se documentan en la guía de jugador al llegar a `0.9.0`.

Implementado en `DCC-004` como archivo común (`run/config/dubaichocolate_craft-common.toml`) con `DccConfig`:

- `worldgen`: `enabled`, `separationMultiplier`.
- `combat`: `partyScaling`, `maxPartySize`, `mobDamageMultiplier`.
- `loot`: `guaranteedSeal`, `bossLootPerPlayer`, `duplicateProtection`.
- `camp`: `allowMultipleCamps`, `maxHomeCamps`.
- `debug`: `logPlacement`, `strictValidation`, `verboseDiagnostics`.

Los valores se recargan al cambiar el archivo con el servidor en marcha y `/dcc diagnose` los muestra. Las opciones de generación se aplicarán cuando exista el tipo de colocación propio de la Fase 3/4.

## 12. Rendimiento y compatibilidad

- No usar mixins.
- No reemplazar tablas de mobs vanilla de forma global.
- Usar etiquetas de bioma para generación, de bloques para herramientas y de entidades para efectos.
- Evitar comprobar todos los jugadores del servidor en cada tick. Cada spawner y jefe mira solo su radio.
- Los jefes y spawners usan el tick de su entidad o entidad de bloque, no un planificador global con cientos de tareas.
- Las búsquedas de estructuras se hacen bajo demanda con comandos, no en cada tick.
- Las plantillas y definiciones se cargan una vez y se reutilizan.
- Limitar partículas y sonidos en ataques de área para no tapar la pantalla.
- Probar con al menos dos mods de biomas si es posible, usando solo etiquetas.
- Probar con mundo existente y con el mod retirado. Retirar el mod deja bloques y entidades desconocidos; el mundo no debe corromperse. La guía debe avisar de que las dungeons ya generadas no desaparecen.

## 13. Pruebas y verificación

### Pruebas automáticas

- Carga y lectura de definiciones de expedición.
- Validación de campos y referencias.
- Lógica de niveles, sellos y protección contra duplicados.
- Cálculo de escalado por grupo, sin depender de entidades reales.
- Identidad de instancia a partir de dimensión y posición.

Las pruebas unitarias se escriben con el marco de pruebas que configure el proyecto (JUnit 5 si el complemento de Gradle lo permite sin fricción). No se afirma que existan hasta que estén en el repositorio.

En `S-013` hay 37 pruebas JUnit 5: configuración (3), `DungeonFamilies` (3), `ExpeditionValidator` (9), `ExpeditionProgress` (3), `PartyRules` (3), `WardenRules` (6), `WaveRules` (5), `ExpeditionFilesTest` (2) y `CampTradesTest` (3). `ExpeditionFilesTest` valida todas las definiciones de `data/dubaichocolate_craft/dungeon/` y comprueba que existen su estructura, su plantilla, su familia y sus tablas de botín; la suite cubre ya tres familias (`bastion_alba`, `nido_hilandera`, `presa_dorada`). La prueba de la carga con `/reload` en un servidor en marcha sigue pendiente.

### Comprobaciones manuales mínimas

Cada versión que añada generación o combate debe pasar esta lista:

| Caso | Qué se comprueba |
| --- | --- |
| Mundo nuevo | La dungeon aparece en biomas válidos, no flota y se puede completar |
| Mundo existente | Los chunks nuevos generan la dungeon sin errores |
| Un jugador | Se completa en solitario con equipo razonable |
| Dos jugadores | Estado compartido, sin jefes duplicados, sellos individuales |
| Creativo | Los spawners no se activan solos al construir |
| Muerte del grupo | La arena se reinicia y no se pierde progreso ya cobrado |
| Salir y volver | El estado persiste al descargar y cargar chunks |
| `/reload` | Las definiciones se recargan; un JSON inválido no tumba el servidor |
| Familia desactivada | No aparecen estructuras nuevas de esa familia |
| Mod retirado | El mundo carga; los bloques desconocidos no corrompen el guardado |

Las pruebas de rendimiento se miden con un mundo de prueba y cifras anotadas. No se afirma una mejora de velocidad sin medición.

## 14. Riesgos técnicos

| Riesgo | Por qué importa | Cómo lo tratamos |
| --- | --- | --- |
| Esquema JSON de 1.21.1 distinto al recordado | Un archivo inválido no genera nada o falla al cargar | Generar ejemplos en el entorno de desarrollo antes de escribir a mano |
| Plantillas `.nbt` con entidades o datos que cambian de versión | Bloques o entidades rotas | Exportar con el cliente de 1.21.1 y validar en cada versión |
| Puertas y arenas dinámicas dentro de jigsaw | Los procesadores no ejecutan lógica dinámica | Usar bloques con entidad de bloque y estado de instancia; validar límites al cargar |
| Colocación configurable | Leer configuración desde JSON de mundo no es directo | Tipo de colocación propio en Fase 3/4 o volver a paquetes de datos |
| Estado huérfano al romper el núcleo | Se pierde la relación con la instancia | Núcleo irrompible en supervivencia y comando de recuperación |
| Escalado por grupo injusto | Más jugadores pueden hacer la pelea más difícil de lo debido | Probar con 1, 2 y 4 jugadores; escalar vida y spawns antes que daño |
| Rendimiento de jefes y oleadas | Entidades y efectos por tick | Medir; limitar invocaciones y partículas; no usar tareas globales |
| Dependencia de una tecla o UI | El cliente puede no sincronizar | Servidor manda; el cliente solo muestra estado recibido |

## 15. Compilación y ejecución

Entorno comprobado el 2026-12-28:

- Java: Temurin 21.0.13.1 LTS instalado en `~/.jdks/temurin-21` (no está en el `PATH` del sistema).
- Proyecto: Gradle 9.2.1 (wrapper), ModDevGradle 2.0.152, NeoForge 21.1.269, Parchment 2024.11.17 y Minecraft 1.21.1.
- Estructura y archivos base copiados de la plantilla oficial MDK de 1.21.1 y adaptados al mod.

Comandos en Linux (desde la raíz del repositorio):

```bash
export JAVA_HOME="$HOME/.jdks/temurin-21"
export PATH="$JAVA_HOME/bin:$PATH"

./gradlew build          # compila y empaqueta el mod
./gradlew runClient      # abre el cliente de desarrollo
./gradlew runServer      # arranca el servidor dedicado de desarrollo
./gradlew test           # ejecuta las pruebas, cuando existan
```

La primera ejecución descarga Gradle, NeoForge, Minecraft y las librerías de desarrollo; puede tardar varios minutos. El jar compilado queda en `build/libs/`. Los directorios `run/`, `build/` y `.gradle/` están ignorados por Git.

## 16. Qué se decidió antes de escribir código

Cerrado en `DCC-002` y `DCC-003`:

1. Versión exacta de NeoForge y del complemento de Gradle (ADR-014).
2. Grupo de paquetes, id de mod, nombre visible, autor y clase principal (ADR-011).
3. Confirmar Java 21 en el entorno (ADR-014).
4. Confirmar la plantilla oficial de metadatos del mod para NeoForge 1.21.1; está en `src/main/templates/META-INF/neoforge.mods.toml`.

Antes de la Fase 2:

1. Formato exacto de estructuras y conjuntos de estructura en 1.21.1.
2. Cómo se exportan las plantillas y qué bloques especiales se incluyen.
3. Si el núcleo se coloca en la plantilla inicial o con una pieza propia.

Antes de la Fase 3:

1. Formato de definiciones y estrategia de carga.
2. API de datos adjuntos del jugador.
3. Estrategia de identidad y reinicio de instancias.

Cada punto cerrado se anota en [05-decisiones.md](05-decisiones.md).
