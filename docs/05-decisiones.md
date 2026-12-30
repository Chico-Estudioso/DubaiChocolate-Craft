# Registro de decisiones

Cada decisión importante se anota aquí. Una decisión no se cambia en silencio: se sustituye por otra y se explica por qué.

## Estados

- **Aceptada:** se puede usar como base de trabajo.
- **Propuesta:** es la opción prevista, pero se puede discutir o cambiar antes de que el código dependa de ella.
- **Pendiente:** hay que decidirla antes de una fecha o tarea concreta.
- **Sustituida:** ya no vale; se indica la decisión nueva.
- **Rechazada:** se consideró y no se eligió.

## Plantilla

```markdown
## ADR-NNN: Título

- Fecha:
- Estado:
- Sustituye a:

### Contexto

Qué problema hay que resolver.

### Decisión

Qué se elige.

### Consecuencias

Qué se vuelve más fácil, qué se vuelve más difícil y qué habrá que comprobar.
```

---

## ADR-001: Referencia Chocolate Quest y plataforma NeoForge 1.21.1

- Fecha: 2026-12-28
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

El repositorio empezó como "remake de Chocolate Craft", pero el mod famoso de 1.7.10 con dungeons es **Chocolate Quest** (antes Better Dungeons), de Chocolatin. Chocolate Craft es otro mod, centrado en chocolate. Además, el proyecto ya indicaba Minecraft 1.21.1 y el usuario confirmó NeoForge.

### Decisión

- La referencia principal es **Chocolate Quest**, en su versión de 1.7.10.
- El cargador es **NeoForge** para **Minecraft 1.21.1**.
- No se incluye contenido de Chocolate Craft como base. Cualquier idea de chocolate será solo identidad propia, no una mezcla de mods.

### Consecuencias

- Todas las funciones se diseñan para NeoForge 1.21.1 y Java 21.
- No hay que mantener compatibilidad con Forge 1.7.10 ni con otros cargadores.
- La referencia de diseño está en [01-referencia-original.md](01-referencia-original.md).

---

## ADR-002: Contenido propio y sin recursos del original

- Fecha: 2026-12-28
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

El mod original figura como *All Rights Reserved* en CurseForge. Aunque las ideas de juego se pueden estudiar, copiar su expresión concreta puede causar problemas legales y además nos impide tener una identidad propia.

### Decisión

- No se copia código, texturas, modelos, sonidos, música, traducciones, plantillas ni nombres propios del original.
- Los jefes, objetos y lugares llevan nombres nuevos.
- Las mecánicas generales se rediseñan con nuestro sistema de niveles, sellos y campamento.
- Cada recurso de terceros debe tener licencia compatible y crédito.

### Consecuencias

- Hay que crear todos los recursos desde cero o encargarlos con licencia clara.
- "Gancho", "botas de salto" o "armadura pesada" son mecánicas genéricas; "Hookshot", "Cloud Boots" o "Shelob" no se usan como nombres.
- Antes de publicar se hará una revisión de nombres, recursos y créditos.

---

## ADR-003: Versionado y cierre de fases

- Fecha: 2026-12-28
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

El proyecto necesita un seguimiento constante y una forma sencilla de saber qué está terminado.

### Decisión

- Se usa versionado semántico: `0.0.0` para documentación, `0.x.0` para pruebas y `1.0.0` para la primera versión estable.
- El trabajo se organiza en fases con tareas y criterios de hecho.
- Una sesión no se cierra sin actualizar changelog, roadmap, estado y decisiones.
- `1.0.0` no añade contenido nuevo: solo cierra y corrige lo que ya existe.

### Consecuencias

- El roadmap puede cambiar, pero cada cambio queda anotado.
- Las versiones de prueba pueden cambiar formatos de datos sin migración; después de `1.0.0`, no sin aviso.

---

## ADR-004: Generación con estructuras y piezas conectadas

- Fecha: 2026-12-28
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

Las dungeons necesitan plantillas grandes, variaciones de salas, integración con biomas y compatibilidad con paquetes de datos. Escribir un generador propio de chunks desde cero añade riesgo y mantenimiento.

### Decisión

- Usar el sistema de estructuras de Minecraft con piezas conectadas (*jigsaw*), plantillas `.nbt`, procesadores y conjuntos de estructura.
- Usar JSON de generación de la versión 1.21.1, verificados contra ejemplos reales del entorno de desarrollo.
- Las puertas, arenas y spawners con lógica viven en bloques con entidad de bloque y en el estado de la instancia, no en procesadores.
- Un tipo propio de colocación solo se añade si hace falta que la configuración del mod controle la generación.

### Consecuencias

- La Fase 1 debe confirmar el esquema exacto de 1.21.1.
- La generación se puede sobrescribir con paquetes de datos.
- La configuración de generación desde el mod puede llegar más tarde que el resto.
- En `DCC-006` se confirmó el esquema de 1.21.1 con el Bastión del Alba: estructura `minecraft:jigsaw` de una pieza (`size: 1`), un `single_pool_element`, `terrain_adaptation: beard_thin`, proyección `WORLD_SURFACE_WG` y conjunto `minecraft:random_spread`. El Bastión apareció en un mundo nuevo en biomas templados.

---

## ADR-005: Definiciones de expedición como datos del servidor

- Fecha: 2026-12-28 (aceptada en 2026-12-29 al implementarla en `S-011`)
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

Las familias, niveles, jefes y mesas de botín deben poder ajustarse sin recompilar. También deben poder recargarse y validarse sin tumbar el servidor.

### Decisión

- Las definiciones viven en `data/dubaichocolate_craft/dungeon/<familia>.json`.
- El servidor las carga con un listener de recarga y las recarga con `/reload`.
- No se usa un registro dinámico de datos en la primera implementación.
- El cliente recibe por red solo lo necesario para el cuaderno y la interfaz.
- Una definición inválida se marca como inválida y se informa del error; no se cae el servidor.

### Consecuencias

- Hay que documentar el formato y escribir pruebas de validación.
- Los cambios de definición se aplican a instancias existentes solo en la parte de juego que se lea en vivo; la generación del mundo no cambia en chunks ya creados.
- En `S-011` se concretó: archivo `data/<namespace>/dungeon/<id>.json`; carga con `ExpeditionReloadListener` (`SimpleJsonResourceReloadListener`) al arrancar y con `/reload`; el validador de forma es puro (`ExpeditionValidator`) y comprueba campos obligatorios, tipos, rangos, ids de recurso y encuentros; las referencias a estructura, entidades y tablas de botín se comprueban al cargar en el servidor; una definición inválida se guarda en el mapa de errores, se registra en el log y no se carga. Las referencias a objetos (`seal`, `blueprint`) solo se validan de formato hasta que exista el objeto correspondiente.

---

## ADR-006: Identidad y estado de una instancia

- Fecha: 2026-12-28 (aceptada en 2026-12-29 al implementarla en `S-012`)
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

El mod debe saber qué dungeon es cada estructura generada, qué jefe está muerto, qué cofres se abrieron y qué jugadores ya obtuvieron el sello.

### Decisión

- Cada dungeon tiene un bloque **Núcleo de Expedición**.
- La identidad de la instancia es `dimensión + posición del núcleo`.
- El estado de la instancia se guarda en `SavedData` por dimensión.
- El progreso del jugador se guarda con datos adjuntos de NeoForge; si la API da problemas, se usa `SavedData` por UUID con una decisión nueva.
- El núcleo no se puede romper en supervivencia.

### Consecuencias

- Romper el núcleo en creativo deja estado huérfano; se puede añadir un comando de recuperación.
- Las pruebas deben cubrir descarga de chunks, muerte, cambio de dimensión y reconexión.
- En `S-012` se concretó: la identidad es `dimensión + BlockPos` del bloque `expedition_core` (familia guardada en su entidad de bloque); el estado se guarda por dimensión en `SavedData` (`DungeonStates`) con clave por posición empaquetada; el progreso del jugador usa datos adjuntos de NeoForge (`AttachmentType.serializable` con `ExpeditionProgress`).

---

## ADR-016: Sello, Cuaderno y arena del Nido sin cierre

- Fecha: 2026-12-29
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

`0.2.0` necesita cerrar el bucle de recompensa por datos sin añadir aún reliquias, planos ni campamento. El Nido de la Hilandera es subterráneo y su primera versión se construye sin marcadores de arena en la plantilla.

### Decisión

- El Sello de Cacao (`cacao_seal`) se entrega como objeto y se anota en el progreso del jugador (`ExpeditionProgress`). El progreso es la fuente de verdad para el Cuaderno y no se pierde al morir.
- La primera victoria se decide con `ExpeditionProgressRules.recordVictory` y se comprueba al morir el jefe con `ExpeditionRewards`, que busca la definición cuyo `boss` coincide con la entidad muerta. Participan quien mata y los jugadores en 48 bloques.
- El Cuaderno de Expedición es un objeto que envía al cliente una carga útil con el resumen de familias y abre una pantalla propia; el cliente no lee definiciones.
- La arena del Nido no se cierra en esta versión: el jefe usa la barra de jefe y sus invocaciones, y el cierre de arena sigue siendo propio del Alcaide de Ceniza (ADR-015) hasta que existan marcadores de arena por definición.
- El escalado por grupo aplica a la vida del jefe con `PartyRules` (1,5× al 50 % por jugador extra sobre el tamaño base) y al tope de oleadas que ya existía.

### Consecuencias

- El Cuaderno y los sellos ya funcionan con cualquier familia que declare su jefe en la definición.
- Si se pierde el objeto Sello de Cacao, el progreso lo conserva.
- La puerta de sello del Nido se abre con la Llave de Sello y se cierra sola si no hay nadie dentro; la arena no se cierra durante la pelea.

---

## ADR-017: Comercio y planos del campamento desde el chat

- Fecha: 2026-12-29
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

`0.3.0` necesita comprar suministros y desbloquear planos sin añadir todavía una interfaz de contenedor ni una entidad comerciante con su propio renderizado y red.

### Decisión

- La Mesa de Planos (`camp_table`) muestra en el chat las compras y los planos con botones clicables (`ClickEvent` con `/dcc camp buy <compra>` y `/dcc camp unlock <plano>`).
- Los comandos exigen estar a menos de 16 bloques en horizontal y 8 en vertical de una Mesa de Planos; el servidor comprueba materiales, sello y que el plano no esté ya desbloqueado.
- El catálogo vive en `CampTrades` (compras y planos) y las cantidades son las iniciales de `docs/02`.
- Los planos desbloqueados se guardan en `ExpeditionProgress.blueprints`; la reliquia física y su fabricación llegan en la Fase 5.
- El Campamento se coloca con `/dcc dungeon place campamento` y no es una familia de dungeon: no tiene definición, jefe ni Núcleo.

### Consecuencias

- No hace falta una pantalla de menú nueva para el comercio en `0.3.0`.
- El comercio se puede probar y ajustar por comandos; más adelante se puede cambiar a un menú propio sin cambiar el catálogo.
- La seguridad del campamento (sin mobs hostiles dentro) y el comerciante como entidad quedan pendientes para cerrar `0.3.0`.

---

## ADR-007: Toque propio con Sellos de Cacao, planos y campamento

- Fecha: 2026-12-28
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

En el original, muchos objetos solo se conseguían por comercio, cofres o tiradas. Queremos conservar la emoción del botín sin que una racha mala bloquee el progreso.

### Decisión

- El jefe entrega un **Sello de Cacao** garantizado la primera vez que cada jugador lo vence.
- El sello, los materiales de familia y los planos permiten fabricar reliquias en el campamento.
- Las victorias siguientes dan materiales y una tirada de reliquia.
- Si la reliquia ya está desbloqueada, la tirada se convierte en materiales.
- Los sellos no ocupan inventario ni se pierden al morir.

### Consecuencias

- Hay que implementar progreso por jugador y protección contra duplicados.
- Las reliquias dejan de depender de una sola tirada, pero el campamento se vuelve una parada importante del bucle.
- El campamento y los planos entran en `0.3.0`, no en `0.1.0`.

---

## ADR-008: Alcance de contenido para `1.0.0`

- Fecha: 2026-12-28
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

El original tenía muchas capas: estructuras, mobs, jefes, NPC, magia, armas de fuego, armaduras y más. Repetir todo a la vez multiplicaría el tiempo y bajaría la calidad.

### Decisión

El contenido principal de `1.0.0` será:

- Seis familias de dungeon: Bastión del Alba (`T1`), Nido de la Hilandera (`T2`), La Presa Dorada (`T2`), Fortaleza de Escarcha (`T3`), Ciudad de Obsidiana (`T3`) y Fortaleza Olvidada (`T4`).
- Un Campamento de Expedición, como estructura aparte.
- Cinco reliquias: Gancho de Expedición, Botas de Niebla, Armadura Pesada, Hoja Elemental y Amuleto del Umbral.
- Dos o tres enemigos por familia y un jefe por familia.
- Cuaderno, sellos, planos, comercio básico y botín por niveles.

Queda fuera de `1.0.0`: armas de fuego, dimensiones propias, facciones complejas, magia con maná, motor de misiones, PvP competitivo y más de 200 objetos.

### Consecuencias

- El conteo de familias debe ser siempre seis más el campamento en todos los documentos.
- Las ideas fuera de alcance pueden volver como módulo opcional con una decisión nueva.

---

## ADR-009: Sin armas de fuego en el núcleo

- Fecha: 2026-12-28
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

Las armas de fuego existen en las betas del original, pero añaden munición, recarga, puntería, sonido y equilibrio de combate a distancia. Ya tenemos arcos, ballestas y armas elementales.

### Decisión

- No hay armas de fuego en `1.0.0`.
- Se pueden estudiar como módulo opcional después de `1.0.0`, desactivado por defecto.
- Los enemigos piratas usan ballesta, no pistola.

### Consecuencias

- Menos objetos y menos equilibrio que mantener.
- Si el módulo se añade, necesita decisión propia y no puede romper el equilibrio base.

---

## ADR-010: Idioma de documentación e identificadores

- Fecha: 2026-12-28
- Estado: **Aceptada**
- Sustituye a: —

### Decisión

- Documentación, changelog y mensajes de commit en español.
- Identificadores de código, datos y recursos en inglés.
- Textos visibles para el jugador traducidos al menos a español e inglés.

### Consecuencias

- Los nombres de archivo y código son consistentes con Minecraft.
- La documentación puede ser leída por el equipo sin traducir términos técnicos.

---

## ADR-011: Nombre, id de mod y comandos de trabajo

- Fecha: 2026-12-28
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

El repositorio se llama DubaiChocolate-Craft y el usuario confirmó ese nombre como nombre final. El id de mod y el grupo de paquetes deben fijarse antes de crear el proyecto, porque cambiarlos después afecta a mundos y recursos. El id de mod no puede llevar guiones: el cargador exige el patrón `[a-z][a-z0-9_]{1,63}`.

### Decisión

- Nombre visible: **DubaiChocolate-Craft**.
- Autor: **Chico-Estudioso**.
- Id de mod y espacio de nombres: `dubaichocolate_craft`.
- Grupo y paquete raíz: `com.dubaichocolate.craft`.
- Clase principal: `com.dubaichocolate.craft.DubaiChocolateMod`.
- Comando de administración y pruebas: `/dcc`.

### Consecuencias

- Todos los ids de registro empiezan por `dubaichocolate_craft:`.
- Los recursos del cliente viven en `assets/dubaichocolate_craft/` y los datos en `data/dubaichocolate_craft/`.
- El comando `/dcc` queda reservado por el mod.
- Cambiar el nombre visible más adelante es posible, pero el id de mod no debería cambiar después de publicar.

---

## ADR-012: Licencia del proyecto

- Fecha: 2026-12-28
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

El repositorio no tenía licencia. El usuario eligió todos los derechos reservados.

### Decisión

- El código y los recursos propios quedan con **todos los derechos reservados** (`All Rights Reserved`).
- El repositorio se puede ver, pero no se permite copiar, modificar ni redistribuir el código o los recursos sin permiso escrito.
- No se aceptan contribuciones externas sin un acuerdo previo.
- Los recursos de terceros, si los hay, llevan licencia compatible y crédito; nunca se usa contenido del mod original.

### Consecuencias

- Se puede publicar con una licencia clara.
- El proyecto no es de código abierto: no se puede empaquetar ni reutilizar sin permiso.
- Cualquier cambio de licencia se anota como una decisión nueva.

---

## ADR-013: Presentación visual sin dependencias pesadas al principio

- Fecha: 2026-12-28
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

Los jefes y mobs propios necesitan modelos y animaciones. Añadir una librería de animación desde el primer día aumenta dependencias y trabajo de integración.

### Decisión

- Empezar con modelos y animaciones de estilo vanilla y renderizadores propios solo donde aporten.
- Evaluar una librería de animación si un jefe no se puede animar bien sin ella.
- Cualquier dependencia nueva se anota como decisión y se justifica.

### Consecuencias

- Menos riesgo en la Fase 1 y la Fase 2.
- Los jefes pueden verse más sencillos al principio; se mejora cuando el bucle sea divertido.

---

## ADR-014: Versiones y entorno de la base NeoForge

- Fecha: 2026-12-28
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

`DCC-002` requiere fijar versiones exactas y comprobar el entorno. El usuario pidió la última versión de NeoForge para 1.21.1 y el Java recomendado. El equipo no tenía Java instalado.

### Decisión

| Componente | Versión | Motivo |
| --- | --- | --- |
| Minecraft | 1.21.1 | Plataforma fijada en `ADR-001`. |
| NeoForge | 21.1.269 | Última versión de la línea 21.1.x para 1.21.1 en el repositorio oficial de NeoForge. |
| ModDevGradle | 2.0.152 | Última versión del complemento oficial para proyectos NeoForge. |
| Gradle (wrapper) | 9.2.1 | Versión del wrapper de la plantilla oficial de 1.21.1 (MDK). |
| Parchment | 2024.11.17 para 1.21.1 | Nombres de Minecraft más legibles en desarrollo. |
| Java | Temurin 21.0.13.1 LTS | Java 21 es la versión recomendada para 1.21.1; se instaló en `~/.jdks/temurin-21`. |

Fuentes: [NeoForge](https://projects.neoforged.net/neoforged/neoforge), [MDK 1.21.1](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle), [ModDevGradle](https://projects.neoforged.net/neoforged/ModDevGradle), [Temurin 21](https://adoptium.net/temurin/releases/?version=21).

### Consecuencias

- El proyecto compila con Java 21 y usa los mapeos de Parchment.
- Java no está en el `PATH` del sistema: hay que usar `JAVA_HOME=~/.jdks/temurin-21` o configurarlo en el editor.
- Las versiones se pueden actualizar dentro de la línea 21.1.x cuando haga falta; un salto de Minecraft o de línea de NeoForge requiere una decisión nueva.
- Los comandos de compilación y ejecución están en [03-arquitectura-tecnica.md](03-arquitectura-tecnica.md).

---

## ADR-015: Arena de jefe derivada del punto de aparición

- Fecha: 2026-12-29
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

El Alcaide de Ceniza necesita cerrar la arena al empezar la pelea y abrirla al terminar o al reiniciarse. En la Fase 2 todavía no existen el núcleo de expedición ni las definiciones por datos (ADR-005 y ADR-006), y la plantilla no lleva marcadores de arena.

### Decisión

- La arena del jefe es un rectángulo horizontal de 12 bloques de medio ancho en X y 6 en Z alrededor de su punto de aparición (`dcc_home`), que coincide con el centro de la arena del Bastión.
- Al empezar la pelea, el jefe busca huecos de paso en el muro perimetral del rectángulo y los cierra con bloques de barrera temporales. Si el perímetro no tiene muro al menos al 75 %, no coloca barreras.
- Al morir, al reiniciarse sin jugadores o al desaparecer el jefe, se retiran solo las barreras que él colocó. Sus posiciones se guardan en NBT (`dcc_arena_barriers`).
- La pelea empieza cuando hay al menos un jugador vivo en supervivencia o aventura dentro del rectángulo, y se reinicia tras 200 ticks (10 segundos) sin ninguno.

### Consecuencias

- Funciona sin bloques ni definiciones nuevos y se puede probar con `/summon` dentro de una arena.
- Los límites son fijos para el Bastión; cuando exista el núcleo de expedición (Fase 3), la definición de la familia podrá dar los límites de la arena.
- Un jefe invocado en campo abierto pelea sin barreras, porque no detecta un perímetro cerrado.

---

## ADR-016: Reliquias fabricables en el campamento

- Fecha: 2026-12-30
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

En la Fase 5 las reliquias pasan a ser objetos reales. Los planos ya se desbloquean en la Mesa de Planos desde `0.3.0` y el progreso guarda los planos y las reliquias, pero faltaba la forma de fabricarlas dentro del juego.

### Decisión

- Las reliquias se fabrican en el campamento, cerca de una Mesa de Planos, con un botón del menú o con `/dcc camp craft <reliquia>`.
- Cada reliquia tiene un catálogo (`RelicCatalog`) con su plano, su objeto resultante y sus materiales. Fabricarla exige el plano desbloqueado y consume los materiales.
- El catálogo tiene cinco reliquias: Gancho de Expedición, Botas de Niebla, Armadura Pesada, Hoja Elemental y Amuleto del Umbral. Cada una tiene su plano con el sello de su familia y materiales de esa familia, y el jefe de esa familia la puede soltar con un 20 % (el Bastión del Alba para el Gancho, el Nido para las Botas, la Ciudad de Obsidiana para la Armadura, la Fortaleza de Escarcha para la Hoja y la Fortaleza Olvidada para el Amuleto). La Presa Dorada no tiene reliquia.
- Gancho de Expedición: tira del jugador hacia el primer bloque sólido de la mirada, hasta 24 bloques, con enfriamiento de 3 segundos. No atraviesa bloques ni funciona en agua o montado.
- Botas de Niebla: armadura propia (material `mist`, 2 de defensa). Si el jugador mantiene agachado en el aire mientras cae, recibe un salto extra, caída lenta de 4 segundos y enfriamiento de 3 segundos.
- Armadura Pesada: peto con material `heavy` (8 de defensa, dureza 2). Mientras se lleva puesto aplica Lentitud I para quitar movilidad.
- Hoja Elemental: espada de fuego con base de netherite. Al golpear a un enemigo lo prende fuego durante 4 segundos; los enemigos inmunes al fuego solo reciben el daño de la espada.
- Amuleto del Umbral: al usarlo da Resistencia II durante 6 segundos, con enfriamiento de 30 segundos. No cura ni quita efectos.
- La reliquia fabricada se anota en `ExpeditionProgress.relics`.

### Consecuencias

- El desbloqueo de planos de `0.3.0` ya sirve para algo y el bucle de recompensa se cierra sin depender de la suerte.
- La protección contra duplicados del botín de jefes puede consultar `ExpeditionProgress.relics`.
- Falta decidir si fabricar una reliquia se limita a una vez por jugador o se puede repetir; por ahora se puede repetir si el plano sigue desbloqueado y hay materiales.

---

## ADR-018: Reinicio de jefes sin jugadores y avisos de ataque a distancia

- Fecha: 2026-12-30
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

Al revisar los seis jefes de familia para cerrar la Fase 5 se vio que solo el Alcaide de Ceniza reiniciaba la pelea si el grupo se iba o moría. Los otros cinco jefes conservaban el daño y la fase 2, y La Hilandera ralentizaba con telarañas sin aviso previo.

### Decisión

- Todos los jefes comparten las reglas puras `BossResetRules`: un jugador cuenta si está vivo, no es creativo ni espectador y está a 32 bloques o menos; la pelea se reinicia tras 200 ticks (10 s) sin jugadores cerca.
- Al reiniciar, el jefe recupera toda la vida, vuelve a la fase 1, vuelve a su velocidad base, retira a sus invocados, quita la barra de jefe y vuelve a su punto de inicio. El Alcaide de Ceniza además abre la arena.
- Las telarañas de La Hilandera (`WebSpitGoal`) tienen un aviso de 10 ticks con sonido y partículas antes de aplicar la lentitud; si el objetivo se aleja, no le afecta.
- La recompensa de todos los jefes sigue pasando por `ExpeditionRewards`: sello la primera vez, material siempre, tirada de reliquia con protección contra duplicados y mensajes en el chat; el material recibido se anuncia con la clave `boss_material` (es/en).
- Si un jefe pasa 100 ticks (5 s) con objetivo vivo a más de 6 bloques y la navegación terminada, se le recoloca en un hueco libre junto al objetivo dentro del radio de la instancia, o en su punto de inicio si no hay hueco (`DungeonMob.tickStuck`, `BossResetRules.needsReposition`).

### Consecuencias

- Una pelea abandonada no deja al jefe a media vida ni con invocados sueltos.
- Un jefe que se queda sin camino (por ejemplo, con el jugador subido a un pilar) no queda bloqueado: se recoloca a su lado.
- El reinicio del Alcaide de Ceniza conserva además su cierre de arena, que es propio de su familia.

---

## ADR-019: Exportación de zonas construidas a plantillas

- Fecha: 2026-12-30
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

La Fase 6 pide que una persona pueda construir una dungeon propia y convertirla en una plantilla válida para el mod. Hasta ahora las plantillas se generan con scripts de Node o con bloques de estructura, y ninguna de las dos formas comprueba que la zona tenga los bloques propios del mod.

### Decisión

- El comando `/dcc dungeon export <familia> <desde> <hasta>` (nivel de permiso 2) captura la zona entre dos esquinas con `StructureTemplate.fillFromWorld` y la guarda con `StructureTemplateManager.save` en `<mundo>/generated/dubaichocolate_craft/structures/<familia>/start.nbt`. El archivo se copia a un paquete de datos en `data/dubaichocolate_craft/structure/<familia>/start.nbt`.
- Las reglas puras `TemplateExportRules` validan el nombre de familia (minúsculas, números y guion bajo; no puede ser una familia existente ni `campamento`) y el tamaño (máximo 128 bloques por lado y 1 000 000 de bloques).
- La zona debe tener al menos un Núcleo de Expedición; el comando le escribe la familia en su NBT para que la plantilla sea válida para el mod.
- Si ya existe una plantilla con ese id, el comando avisa y no la sobrescribe.

### Consecuencias

- El creador no tiene que escribir NBT a mano ni usar scripts para una zona nueva.
- El comando no crea la definición, la estructura ni el conjunto de plantillas: eso queda para la importación como paquete de datos.
- Las plantillas exportadas no se pueden regenerar sin borrar el archivo de `generated/` y ejecutar `/reload`.

---

## Decisiones que se cerrarán más adelante

| Decisión | Cuándo | Tarea |
| --- | --- | --- |
| Formato de definiciones y carga (`ADR-005`) | Inicio de Fase 3 | Tareas de `0.2.0` |
| Datos adjuntos frente a `SavedData` por UUID | Inicio de Fase 3 | Tareas de `0.2.0` |
