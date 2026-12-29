# DubaiChocolate-Craft

Remake y homenaje de **Chocolate Quest** (antes **Better Dungeons**), el mod de dungeons de Chocolatin para Minecraft 1.7.10, adaptado a **Minecraft 1.21.1** con **NeoForge**.

> **Estado actual:** Fases 2, 3 y 4 en curso (`0.1.0`, `0.2.0` y `0.3.0`). El proyecto compila con 37 pruebas automáticas. Hay tres familias con definición JSON (Bastión del Alba, Nido de la Hilandera y La Presa Dorada), enemigos y jefes propios, Núcleo de Expedición, Sello de Cacao, Cuaderno de Expedición, Llave y Puerta de Sello, estado por instancia, escalado por grupo, Campamento de Expedición, Mesa de Planos con comercio de suministros y desbloqueo de planos.
>
> **Próximo hito:** pasar la lista de pruebas manuales en un mundo/servidor real (`DCC-011`) y corregir lo que aparezca; después, cerrar `0.3.0` (zona segura del campamento y comerciante) y seguir con la Fase 4 (`0.4.0`).

## Qué es este proyecto

DubaiChocolate-Craft quiere recuperar lo que hacía especial a Chocolate Quest:

- Estructuras grandes que apetece encontrar y explorar.
- Dungeons con tema propio, no solo habitaciones con mobs.
- Jefes con personalidad y recompensas que dan ganas de volver.
- Objetos de exploración que cambian la forma de moverse por una dungeon.
- Un mundo que sigue pareciendo Minecraft, con construcciones integradas en su bioma.

Y quiere darle un toque propio:

- **Expediciones con progreso:** cada dungeon tiene un nivel, un jefe y un sello que demuestra que la has completado.
- **Combate legible:** menos spam de mobs, más oleadas controladas, ataques avisados y jefes con fases.
- **Botín con mala suerte controlada:** el sello y los planos del campamento permiten avanzar aunque una tirada no te dé la reliquia.
- **Mundos limpios y configurables:** generación con separación, filtros de bioma y opciones para desactivar familias concretas.
- **Contenido basado en datos:** las definiciones de dungeon, botín y encuentros se pueden leer y ajustar sin tocar código.

El cacao no convierte esto en un mod de comida. Es la identidad visual y de progreso del remake: los **Sellos de Cacao** y el **Cuaderno de Expedición**.

## Aclaración importante

**Chocolate Quest** es el mod de dungeons de Chocolatin. **Chocolate Craft** es otro mod de 1.7.10, centrado en chocolate, herramientas y dimensiones. Este proyecto toma como referencia el primero.

Este es un proyecto independiente y no oficial. El mod original figura como *All Rights Reserved* en CurseForge, así que **no se reutilizan su código, texturas, modelos, sonidos, plantillas ni nombres propios**. El proyecto parte de cero, usa contenido propio y todos los derechos quedan reservados (ver [Licencia](#licencia)).

## Estado del proyecto

| Fase | Resultado | Estado |
| --- | --- | --- |
| Fase 0 | Documentación, visión, diseño y seguimiento | Completada |
| Fase 1 | Base NeoForge para 1.21.1 | Completada |
| Fase 2 | Primera dungeon jugable (`0.1.0`) | En curso |
| Fase 3 | Sistema de expediciones y datos (`0.2.0`) | En curso |
| Fase 4 | Más familias de dungeon y campamento (`0.3.0` / `0.4.0`) | Pendiente |
| Fase 5 | Reliquias, jefes y botín (`0.5.0`) | Pendiente |
| Fase 6 | Dungeons propias y multijugador (`0.6.0`) | Pendiente |
| Fase 7 | Pulido, rendimiento y compatibilidad (`0.9.0`) | Pendiente |
| Fase 8 | Versión estable (`1.0.0`) | Pendiente |

El detalle está en [ROADMAP.md](ROADMAP.md). El estado vivo y el registro de sesiones están en [docs/04-seguimiento.md](docs/04-seguimiento.md).

## Documentación

| Documento | Para qué sirve |
| --- | --- |
| [docs/README.md](docs/README.md) | Índice y orden de lectura |
| [docs/00-vision.md](docs/00-vision.md) | Identidad, pilares y límites del proyecto |
| [docs/01-referencia-original.md](docs/01-referencia-original.md) | Qué hacía Chocolate Quest y qué aprendemos de él |
| [docs/02-diseno-dungeons.md](docs/02-diseno-dungeons.md) | Diseño de familias, niveles, jefes, botín y encuentros |
| [docs/03-arquitectura-tecnica.md](docs/03-arquitectura-tecnica.md) | Cómo se construirá en NeoForge 1.21.1 |
| [docs/04-seguimiento.md](docs/04-seguimiento.md) | Tablero, sesiones, bloqueos y definición de terminado |
| [docs/05-decisiones.md](docs/05-decisiones.md) | Decisiones cerradas, propuestas y pendientes |
| [ROADMAP.md](ROADMAP.md) | Fases, versiones y objetivos |
| [CHANGELOG.md](CHANGELOG.md) | Qué cambió en cada versión |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Cómo trabajar y mantener el seguimiento al día |

## Requisitos

- Minecraft **1.21.1**.
- **NeoForge 21.1.269** (última versión de la línea 21.1.x; ver `ADR-014`).
- **Java 21** (Temurin 21 LTS recomendado).
- Lado cliente y servidor: el mod añadirá bloques, entidades y objetos, así que no será solo de servidor.

Todavía no hay descarga ni instrucciones de instalación para jugadores porque no existe un artefacto jugable. Se añadirán cuando salga la primera versión de prueba.

## Cómo compilar y probar (desarrollo)

Herramientas del proyecto: Gradle 9.2.1 (wrapper), ModDevGradle 2.0.152, NeoForge 21.1.269, Parchment 2024.11.17 y Minecraft 1.21.1. Decisiones en [docs/05-decisiones.md](docs/05-decisiones.md) (ADR-014).

En este equipo, Java 21 está en `~/.jdks/temurin-21` y no está en el `PATH`. Desde la raíz del repositorio:

```bash
export JAVA_HOME="$HOME/.jdks/temurin-21"
export PATH="$JAVA_HOME/bin:$PATH"

./gradlew build        # compila y empaqueta el mod en build/libs/
./gradlew test         # ejecuta las pruebas automáticas
./gradlew runClient    # abre el cliente de desarrollo
./gradlew runServer    # arranca el servidor dedicado de desarrollo
```

La primera ejecución descarga Gradle, NeoForge, Minecraft y las librerías de desarrollo; puede tardar varios minutos. Las carpetas `run/`, `build/` y `.gradle/` están ignoradas por Git. Más detalle en [docs/03-arquitectura-tecnica.md](docs/03-arquitectura-tecnica.md).

La plantilla del Bastión del Alba se regenera con `node tools/generate_bastion.mjs`, las texturas de los enemigos de ceniza con `node tools/generate_ash_textures.mjs` y la de la Placa de Ceniza con `node tools/generate_item_textures.mjs`.

## Cómo se juega la idea (resumen)

1. Encuentras un **Campamento de Expedición** o una dungeon en el mundo.
2. Consultas su nivel y su familia en el **Cuaderno de Expedición**.
3. Te preparas y entras. La dungeon tiene salas, llaves, encuentros y un jefe.
4. Si ganas, recibes botín y un **Sello de Cacao**.
5. Con sellos, materiales y planos, el campamento te permite fabricar reliquias y desbloquear expediciones mejores.

El detalle de esta propuesta está en [docs/02-diseno-dungeons.md](docs/02-diseno-dungeons.md).

## Seguimiento constante

Cada sesión de trabajo debe terminar con estos pasos:

1. Marcar lo hecho en [ROADMAP.md](ROADMAP.md).
2. Anotar el cambio en [CHANGELOG.md](CHANGELOG.md) bajo `Unreleased`.
3. Actualizar el estado y la sesión en [docs/04-seguimiento.md](docs/04-seguimiento.md).
4. Anotar cualquier decisión nueva en [docs/05-decisiones.md](docs/05-decisiones.md).

El procedimiento completo está en [CONTRIBUTING.md](CONTRIBUTING.md).

## Licencia

**Todos los derechos reservados** (`All Rights Reserved`), ver `ADR-012` en [docs/05-decisiones.md](docs/05-decisiones.md). El código y los recursos propios no se pueden copiar, modificar ni redistribuir sin permiso escrito. No se aceptan contribuciones externas sin un acuerdo previo. No se copia contenido del mod original.
