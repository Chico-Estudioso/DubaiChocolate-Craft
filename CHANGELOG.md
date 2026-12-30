# Changelog

Todos los cambios importantes de DubaiChocolate-Craft se registran en este archivo.

El formato sigue las ideas de [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el proyecto usa versionado semántico (`MAYOR.MENOR.PARCHE`).

- `0.0.0`: documentación, sin mod jugable.
- `0.x.0`: versiones de prueba. La API, los datos y el equilibrio pueden cambiar.
- `1.0.0`: primera versión estable.

Las secciones posibles son: `Añadido`, `Cambiado`, `Corregido`, `Eliminado`, `Seguridad` y `Pendiente`.

## [Unreleased]

### Añadido

- Exportación de dungeons propias, primer paso de la Fase 6: `/dcc dungeon export <familia> <desde> <hasta>` copia una zona construida a una plantilla `.nbt` válida para el mod en `<mundo>/generated/dubaichocolate_craft/structures/<familia>/start.nbt`, escribe la familia en los Núcleos de Expedición de la zona y avisa si la plantilla ya existe; reglas puras en `TemplateExportRules` (nombre, tamaño máximo 128 por lado y 1 000 000 de bloques), 7 pruebas en `TemplateExportRulesTest` y guía paso a paso en `docs/06-guia-dungeons-propias.md`.
- Revisión de jefes: los cinco jefes de T2 a T4 (La Hilandera, Capitana Marea Negra, El Custodio Glacial, El Cónsul de Obsidiana y El Guardián Olvidado) reinician la pelea tras 10 segundos sin jugadores a 32 bloques (vida completa, fase 1, velocidad base, invocados retirados, barra vacía y vuelta al punto de inicio), con reglas puras en `BossResetRules` y 2 pruebas nuevas; las telarañas de La Hilandera (`WebSpitGoal`) avisan con sonido y partículas antes de ralentizar.
- Revisión de jefes, complemento: si un jefe pasa 5 segundos con objetivo lejos y sin camino, se recoloca a un lado del objetivo o vuelve a su punto de inicio (`DungeonMob.tickStuck`, `BossResetRules.needsReposition`, 2 pruebas más en `BossResetRulesTest`). El botín del jefe anuncia en el chat el material recibido (`boss_material`, es/en).

- Armadura Pesada (`heavy_armor`, reliquia): peto con material `heavy` (8 de defensa, dureza 2, 592 de durabilidad); mientras se lleva puesto aplica Lentitud I para quitar movilidad (`HeavyArmorItem`).
- Hoja Elemental (`elemental_blade`, reliquia): espada de fuego con base de netherite (8 de daño) que al golpear prende fuego al enemigo durante 4 segundos (`ElementalBladeItem`).
- Amuleto del Umbral (`threshold_amulet`, reliquia): al usarlo da Resistencia II durante 6 segundos, con enfriamiento de 30 segundos (`ThresholdAmuletItem`).
- Planos, compras y botín de jefe de las tres reliquias nuevas: planos `heavy_armor` (Ciudad de Obsidiana, 2 Obsidiana Forjada), `elemental_blade` (Fortaleza de Escarcha, 2 Núcleo de Escarcha) y `threshold_amulet` (Fortaleza Olvidada, 2 Núcleo Olvidado); cada reliquia se fabrica con los materiales de su familia y la tirada de reliquia de esos jefes es del 20 %; texturas con `tools/generate_relic_textures.mjs` (iconos y capas de armadura `heavy`), modelos y claves es/en.
- Botín de jefe por familia (`BossRewardCatalog`, `BossRewardRules` y `ExpeditionRewards`): al morir el jefe, cada participante recibe el material de su familia (Ash Plate, Seda Reforzada, Tela de Vela Encantada, Núcleo de Escarcha, Obsidiana Forjada o Núcleo Olvidado) y una tirada de reliquia del 20 % en las familias que la tienen. Si la reliquia ya estaba desbloqueada, la tirada se convierte en el doble de material de familia y se avisa en el chat.
- 3 compras nuevas en la Mesa de Planos con materiales de las familias T3 y T4: manzana dorada por Núcleo de Escarcha, polvo de blaze por Obsidiana Forjada y perla de ender por Núcleo Olvidado.
- 8 pruebas unitarias de `BossRewardTest` para el botín de jefe, la protección contra duplicados y el catálogo de compras.
- Gancho de Expedición (`expedition_hook`, reliquia): al usarlo tira del jugador hacia el primer bloque sólido que encuentra en la dirección de la mirada (hasta 24 bloques, sin atravesar bloques), con enfriamiento de 3 segundos.
- Botas de Niebla (`mist_boots`, reliquia): armadura propia con material `mist` (2 de defensa); agachado en el aire mientras cae da un salto extra y caída lenta de 4 segundos, con enfriamiento de 3 segundos.
- Fabricación de reliquias en el campamento: catálogo `RelicCatalog`, botón en la Mesa de Planos y `/dcc camp craft <reliquia>`; exige el plano desbloqueado y consume los materiales. Texturas propias con `tools/generate_relic_textures.mjs`, modelos, pestaña de creativo, traducciones es/en y 2 pruebas de `RelicCatalog`.
- Fortaleza Olvidada (`fortaleza_olvidada`, T4, subterránea): plantilla generada con `tools/generate_forgotten.mjs` (pizarra y cobre), estructura jigsaw a y=-40 en biomas templados, definición `fortaleza_olvidada.json`; enemigos Autómata Olvidado (`forgotten_automaton`, cuerpo a cuerpo) y Centinela Olvidado (`forgotten_sentry`, a distancia); jefe El Guardián Olvidado (`forgotten_guardian`) con barra de jefe, dos fases e invocación de autómatas; objeto Núcleo Olvidado (`forgotten_core`); tablas de botín `chests/forgotten_t4` y `chests/forgotten_boss`; texturas propias generadas con `tools/generate_forgotten_textures.mjs`; huevos de aparición, pestaña de creativo y traducciones es/en.
- Ciudad de Obsidiana (`ciudad_obsidiana`, T3, Nether): plantilla generada con `tools/generate_obsidian.mjs` (entrada, plaza, dos distritos opcionales, puente sobre lava, sala del consejo, puerta de sello y arena), estructura jigsaw, conjunto de estructura, conjunto de plantillas y etiqueta de biomas del Nether; definición `ciudad_obsidiana.json`; enemigos Legionario Ígneo (`ember_legionary`, cuerpo a cuerpo con escudo) y Brujo de Brasas (`cinder_warlock`, ataque a distancia con aviso en el suelo); jefe Cónsul de Obsidiana (`obsidian_consul`) con barra de jefe, dos fases e invocaciones; objeto Obsidiana Forjada (`forged_obsidian`); tablas de botín de cofres y entidades; texturas propias generadas con `tools/generate_obsidian_textures.mjs`; huevos de aparición y traducciones es/en.
- Fortaleza de Escarcha: los braseros de alma encendidos quitan congelación al jugador cercano (6 bloques en horizontal, 4 en vertical) mediante `FrostComfort`.
- Fortaleza de Escarcha (T3): familia de dungeon en biomas nevados con estructura jigsaw propia (plantilla `tools/generate_fortress.mjs`), Núcleo de Escarcha (`frost_core`), enemigos Centinela de Escarcha (`frost_sentinel`) y Cazador de Niebla (`mist_hunter`), jefe El Custodio Glacial (`glacial_custodian`) con barra e invocaciones, tablas de botín, texturas y traducciones.
- Tercera familia jugable: La Presa Dorada (`T2`, costa u océano), con barco pirata generado con `tools/generate_ship.mjs`, estructura jigsaw, definición `presa_dorada.json`, enemigos Corsario y Ballestero de Abordaje (arco, sin armas de fuego), jefa Capitana Marea Negra con dos fases e invocaciones, material Tela de Vela Encantada, botines, texturas propias y huevos de aparición.
- Campamento de Expedición: plantilla generada con `tools/generate_camp.mjs`, estructura jigsaw con biomas templados, bloque Mesa de Planos (`camp_table`), comerciante (`camp_merchant`) con textura y huevo propios y zona segura (`CampSafety`): no aparecen mobs hostiles de forma natural a 24 bloques de una Mesa de Planos (los de dungeon, huevos, comandos e invocaciones no se bloquean).
- Comercio de suministros en la Mesa de Planos: catálogo `CampTrades` (pan por Placa de Ceniza, flechas por Seda Reforzada, antorchas por Tela de Vela Encantada), menú clicable en el chat y comandos `/dcc camp buy` y `/dcc camp unlock`, que exigen estar cerca de una Mesa de Planos.
- Desbloqueo de planos con sello y materiales: Gancho de Expedición (sello del Bastión + 2 Tela de Vela Encantada) y Botas de Niebla (sello del Nido + 2 Seda Reforzada); el plano queda anotado en el progreso del jugador.
- 3 pruebas unitarias nuevas de `CampTrades` (37 en total).
- Cierre de cabos de `0.2.0`: el listener comprueba que el sello exista como objeto, el spawner marca oleadas agotadas en el Núcleo y la Puerta de Sello anota su apertura en la instancia.
- Segunda familia jugable: Nido de la Hilandera (`T2`, subterráneo), con plantilla propia generada con `tools/generate_nest.mjs` (sala de capullos, cámara de huevos, puerta de sello y arena), estructura jigsaw, conjunto de estructura, etiqueta de biomas y definición `nido_hilandera.json`.
- Enemigos del Nido: Acechador de Seda (`silk_stalker`, cuerpo a cuerpo rápido con golpe avisado) y Tejedor de Seda (`silk_weaver`, control a distancia con telarañas que ralentizan), con texturas propias, huevos de aparición y tablas de botín.
- Jefe del Nido: La Hilandera (`loom_mother`, 160 de vida, barra de jefe, telarañas, fase 2 al 50 % con invocación de hasta dos Acechadores).
- Material Seda Reforzada (`silk_reinforced`), con textura propia, caída de los mobs del Nido y entrega garantizada del jefe, y cofres del Nido (`chests/nest_t2` y `chests/nest_boss`).
- Sello de Cacao (`cacao_seal`) como objeto y progreso por jugador (`ExpeditionProgress`, dato adjunto del jugador): sellos, familias descubiertas, victorias por familia, planos, reliquias y campamento hogar. El jefe entrega el sello la primera vez que cada jugador participante lo vence.
- Cuaderno de Expedición (`expedition_book`): al usarlo, el servidor envía el resumen de familias por red y el cliente abre una pantalla con nivel, descubrimiento, sello y victorias.
- Núcleo de Expedición (`expedition_core`): bloque con entidad de bloque que da identidad a la dungeon (familia y posición), anota el descubrimiento al acercarse, muestra el estado al usarlo, no se rompe en supervivencia y entrega una Llave de Sello si el jugador la ha perdido.
- Estado por instancia en `SavedData` por dimensión (`DungeonInstance` y `DungeonStates`): jefe derrotado, cofres abiertos y oleadas, con `/dcc dungeon info` y `/dcc dungeon reset [radio]`.
- Llave de Sello (`seal_key`) reutilizable y Puerta de Sello (`seal_door`), que se abre con la llave y se cierra sola si no hay nadie dentro.
- Escalado de la vida del jefe según el tamaño del grupo (`PartyRules` y config `combat.partyScaling`).
- Comandos `/dcc expedition status [jugador]`, `/dcc reload`, y resumen de definiciones y errores en `/dcc diagnose` y `/dcc dungeon list`.
- Pruebas unitarias nuevas para el progreso, el escalado por grupo y la coherencia de los archivos de definición (34 pruebas en total).
- Jefe del Bastión del Alba, Alcaide de Ceniza (`dubaichocolate_craft:ash_warden`): 120 de vida, barra de jefe vanilla, dos fases (la segunda empieza al 50 % de vida) y ataques avisados: corte amplio, embestida con línea de aviso y, en fase 2, golpe al suelo en área e invocación de hasta dos Guardias de Ceniza, cada uno con su ventana de recuperación.
- Arena de jefe que se cierra con barreras en la puerta al empezar la pelea y se abre al morir el jefe, al desaparecer o tras 10 segundos sin jugadores dentro; al reiniciarse, el jefe vuelve a su punto de inicio, recupera su vida y retira a los invocados.
- Reglas puras `WardenRules` y `ArenaGeometry` con 6 pruebas JUnit 5 para las fases, el reinicio, el tope de invocados y la detección de la puerta de la arena.
- Objeto Placa de Ceniza (`dubaichocolate_craft:ash_plate`) con textura propia, pestaña de creativo y entrega garantizada al morir el Alcaide.
- Cofres con botín de nivel 1 en la plantilla del Bastión (cocina y armería) y cofre del jefe en la arena, con las mesas de botín `chests/bastion_t1` y `chests/bastion_boss`.
- Huevos de aparición de los enemigos de ceniza en la pestaña de huevos de creativo.
- Script `tools/generate_item_textures.mjs` para regenerar la textura de la Placa de Ceniza.
- Enemigos del Bastión del Alba: Guardia de Ceniza (`dubaichocolate_craft:ash_guard`), cuerpo a cuerpo, lento y con golpe avisado con sonido y humo, y Ballestero de Ceniza (`dubaichocolate_craft:ash_crossbowman`), que ataca a distancia con ballesta, se detiene y recarga.
- Base común `DungeonMob`: los enemigos no atacan en creativo ni espectador, no se despiden solos y respetan un radio de instancia de 32 bloques alrededor de su punto de aparición (`dcc_home` en NBT).
- Tablas de botín propias para ambos enemigos (`entities/ash_guard` y `entities/ash_crossbowman`).
- Huevos de aparición para ambos enemigos, con modelo, colores y traducciones es/en.
- Texturas propias de 64×64 para ambos enemigos, generadas con `tools/generate_ash_textures.mjs`, y renderizadores propios con pose de ballesta.
- Spawner de oleadas propio (`dubaichocolate_craft:wave_spawner`): bloque con entidad de bloque, estados inactivo/esperando/activo/agotado, radio de activación de 24 bloques solo para jugadores en supervivencia o aventura, aviso con sonido y partículas antes de cada oleada, tope de activos según el número de jugadores y presupuesto de 6 enemigos por defecto. Guarda su estado en NBT y tiene modelo, textura, traducciones y tabla de botín propias.
- Reglas puras de oleadas (`WaveRules`) y pruebas JUnit 5 para el límite de activos y el tamaño de oleada.
- Registro del Bastión del Alba como estructura jigsaw de una pieza: conjunto de plantillas, estructura, conjunto de estructura (separación 32, mínima 12, frecuencia 0.5) y etiqueta de biomas templados.
- Plantilla del Bastión del Alba (`data/dubaichocolate_craft/structure/bastion_alba/start.nbt`): entrada, patio, cocina, armería, pasillo y arena del jefe.
- Script `tools/generate_bastion.mjs` para regenerar la plantilla y comprobar su recorrido principal.
- Configuración común base (`worldgen`, `combat`, `loot`, `camp`, `debug`) con recarga en caliente.
- Comando `/dcc` con ayuda y `/dcc diagnose` para ver la versión y la configuración activa.
- Subcomandos de prueba `/dcc dungeon list`, `/dcc dungeon place <familia> [pos]` y `/dcc dungeon locate <familia>` para listar familias, colocar una dungeon de prueba y buscar la estructura generada más cercana; catálogo de familias en `DungeonFamilies` con pruebas unitarias.
- Formato JSON de definición de expedición (`data/dubaichocolate_craft/dungeon/<familia>.json`): la definición del Bastión del Alba (`bastion_alba.json`) incluye nivel, nombre visible, estructura, sello, jefe, perfiles de encuentro, botines, arena y grupo.
- Validador puro `ExpeditionValidator` (campos obligatorios, tipos, rangos, ids de recurso y encuentros), almacén `ExpeditionDefinitions` y listener de recarga `ExpeditionReloadListener` para cargar las definiciones al arrancar y con `/reload`; una definición inválida se registra como error y no se carga. Las referencias a estructura, entidades y tablas de botín se comprueban en el servidor. 9 pruebas unitarias nuevas.
- Traducciones de los mensajes de comando al español y al inglés.
- Pruebas automáticas básicas con JUnit 5: id del mod, valores por defecto y rutas de la configuración.
- Proyecto Gradle base para NeoForge sobre Minecraft 1.21.1 (Gradle 9.2.1, ModDevGradle 2.0.152).
- Mod vacío `dubaichocolate_craft` (nombre visible `DubaiChocolate-Craft`, autor `Chico-Estudioso`) que carga en cliente y servidor.
- Wrapper de Gradle, `.gitignore` y `.gitattributes` del proyecto.
- Guía de compilación y ejecución de desarrollo en `README.md` y `docs/03-arquitectura-tecnica.md`.

### Corregido

- La compra `supplies_arrows` de la Mesa de Planos usaba `minecraft:arrows` (no existe) y ahora usa `minecraft:arrow`.

### Cambiado

- El mob por defecto del spawner de oleadas pasa de `minecraft:zombie` a `dubaichocolate_craft:ash_guard`.
- Decididos el nombre, el id de mod `dubaichocolate_craft`, el paquete `com.dubaichocolate.craft` y el comando `/dcc` (ADR-011).
- Decidida la licencia: todos los derechos reservados (ADR-012).
- Fijadas las versiones de NeoForge 21.1.269, ModDevGradle 2.0.152, Gradle 9.2.1, Parchment 2024.11.17 y Java 21 (ADR-014).

### Pendiente

- Pasar la lista de pruebas manuales de `0.1.0` y cerrar la documentación de la versión (`DCC-011`).

## [0.0.0] - 2026-12-28

### Añadido

- Portada del proyecto y explicación de la propuesta.
- Visión, pilares, límites y aclaración sobre Chocolate Quest frente a Chocolate Craft.
- Referencia documentada del mod original de 1.7.10 y sus fuentes.
- Diseño inicial de familias de dungeon, niveles, jefes, encuentros, botín, reliquias y campamento.
- Arquitectura técnica prevista para NeoForge 1.21.1.
- Roadmap por fases y versiones.
- Sistema de seguimiento: tablero, registro de sesiones, decisiones y definición de terminado.
- Convenciones de trabajo y reglas para mantener el changelog al día.

### Pendiente

- Elegir la versión exacta de NeoForge y la plantilla de Gradle.
- Crear el proyecto compilable.
- Publicar la primera versión de prueba.
