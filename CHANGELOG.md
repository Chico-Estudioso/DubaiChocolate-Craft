# Changelog

Todos los cambios importantes de DubaiChocolate-Craft se registran en este archivo.

El formato sigue las ideas de [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el proyecto usa versionado semántico (`MAYOR.MENOR.PARCHE`).

- `0.0.0`: documentación, sin mod jugable.
- `0.x.0`: versiones de prueba. La API, los datos y el equilibrio pueden cambiar.
- `1.0.0`: primera versión estable.

Las secciones posibles son: `Añadido`, `Cambiado`, `Corregido`, `Eliminado`, `Seguridad` y `Pendiente`.

## [Unreleased]

### Añadido

- Spawner de oleadas propio (`dubaichocolate_craft:wave_spawner`): bloque con entidad de bloque, estados inactivo/esperando/activo/agotado, radio de activación de 24 bloques solo para jugadores en supervivencia o aventura, aviso con sonido y partículas antes de cada oleada, tope de activos según el número de jugadores y presupuesto de 6 enemigos por defecto. Guarda su estado en NBT y tiene modelo, textura, traducciones y tabla de botín propias.
- Reglas puras de oleadas (`WaveRules`) y pruebas JUnit 5 para el límite de activos y el tamaño de oleada.
- Registro del Bastión del Alba como estructura jigsaw de una pieza: conjunto de plantillas, estructura, conjunto de estructura (separación 32, mínima 12, frecuencia 0.5) y etiqueta de biomas templados.
- Plantilla del Bastión del Alba (`data/dubaichocolate_craft/structure/bastion_alba/start.nbt`): entrada, patio, cocina, armería, pasillo y arena del jefe.
- Script `tools/generate_bastion.mjs` para regenerar la plantilla y comprobar su recorrido principal.
- Configuración común base (`worldgen`, `combat`, `loot`, `camp`, `debug`) con recarga en caliente.
- Comando `/dcc` con ayuda y `/dcc diagnose` para ver la versión y la configuración activa.
- Traducciones de los mensajes de comando al español y al inglés.
- Pruebas automáticas básicas con JUnit 5: id del mod, valores por defecto y rutas de la configuración.
- Proyecto Gradle base para NeoForge sobre Minecraft 1.21.1 (Gradle 9.2.1, ModDevGradle 2.0.152).
- Mod vacío `dubaichocolate_craft` (nombre visible `DubaiChocolate-Craft`, autor `Chico-Estudioso`) que carga en cliente y servidor.
- Wrapper de Gradle, `.gitignore` y `.gitattributes` del proyecto.
- Guía de compilación y ejecución de desarrollo en `README.md` y `docs/03-arquitectura-tecnica.md`.

### Cambiado

- Decididos el nombre, el id de mod `dubaichocolate_craft`, el paquete `com.dubaichocolate.craft` y el comando `/dcc` (ADR-011).
- Decidida la licencia: todos los derechos reservados (ADR-012).
- Fijadas las versiones de NeoForge 21.1.269, ModDevGradle 2.0.152, Gradle 9.2.1, Parchment 2024.11.17 y Java 21 (ADR-014).

### Pendiente

- Empezar la primera dungeon jugable (Bastión del Alba) para `0.1.0`.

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
