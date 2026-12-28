# Cómo trabajar en DubaiChocolate-Craft

Este documento define cómo hacemos los cambios y cómo mantenemos el seguimiento al día. Está pensado para una persona o un equipo pequeño.

## Idioma

- La documentación principal y los mensajes de commit se escriben en español.
- Los identificadores del código y de los datos usan inglés: `dungeon`, `tier`, `seal`, `boss`, `loot`.
- Los textos que ve el jugador se traducen al menos a español e inglés.

## Antes de empezar una sesión

1. Lee [docs/04-seguimiento.md](docs/04-seguimiento.md): estado actual, siguiente paso y bloqueos.
2. Mira la fase activa en [ROADMAP.md](ROADMAP.md).
3. Elige una sola tarea pequeña con resultado comprobable.
4. Si la tarea necesita una decisión nueva, anótala primero en [docs/05-decisiones.md](docs/05-decisiones.md).

## Durante la sesión

- Haz el cambio más pequeño que cumpla la tarea.
- No mezcles una refactorización grande con una función nueva.
- Si aparece un problema nuevo, anótalo en el tablero en vez de resolverlo todo en el momento.
- Si cambias un formato de datos, actualiza su documentación y su prueba.

## Al terminar una sesión

Marca estas casillas. Sin ellas, la sesión no está cerrada.

- [ ] El cambio cumple la tarea y se comprobó con la prueba más pequeña que corresponda.
- [ ] [CHANGELOG.md](CHANGELOG.md) tiene una entrada bajo `Unreleased`.
- [ ] [ROADMAP.md](ROADMAP.md) refleja lo hecho y lo movido.
- [ ] [docs/04-seguimiento.md](docs/04-seguimiento.md) tiene el estado nuevo, la sesión y el siguiente paso.
- [ ] [docs/05-decisiones.md](docs/05-decisiones.md) incluye cualquier decisión nueva.
- [ ] Los documentos afectados no se contradicen.

## Tablero y tareas

- Cada tarea del tablero tiene un id: `DCC-001`, `DCC-002`, etc.
- Los ids no se reutilizan.
- Estados posibles: `Backlog`, `Lista`, `En curso`, `Bloqueada`, `Hecha`.
- Una tarea está `Hecha` cuando cumple la definición de terminado de [docs/04-seguimiento.md](docs/04-seguimiento.md).
- Una tarea bloqueada dice qué la bloquea y desde qué fecha.

## Commits

Formato recomendado:

```text
tipo(alcance): resumen en imperativo

Por qué se hace el cambio, en una o dos frases.
```

Tipos: `docs`, `feat`, `fix`, `refactor`, `test`, `build`, `chore`, `data`.

Ejemplos:

```text
docs(roadmap): separar la fase de reliquias de la de familias
feat(dungeon): añadir el núcleo de expedición
fix(boss): reabrir la arena cuando no queda ningún jugador dentro
```

Reglas:

- Un commit, un cambio con sentido propio.
- No dejar archivos generados, mundos de prueba ni credenciales dentro del repositorio.
- No reescribir la historia de una rama compartida.
- Las etiquetas de versión solo se crean cuando la versión se prueba y se anuncia.

## Contenido y legalidad

- No copiar código, texturas, modelos, sonidos, plantillas `.nbt`, traducciones ni nombres propios del mod original.
- Inspirarse en una idea es válido: por ejemplo, "un objeto que sirve para tirar y acercarse a una pared".
- Copiar la expresión concreta no lo es: nombre, aspecto, sonido o archivo.
- Cada recurso nuevo debe ser propio, encargado con licencia compatible o de dominio público con crédito.
- Los recursos de terceros se anotan en una lista de créditos con autor, origen y licencia.

## Reglas para el changelog

- Se escribe para quien juega, no para quien programa.
- `Añadido` para funciones nuevas; `Cambiado` para ajustes de comportamiento; `Corregido` para errores; `Eliminado` para quitar algo.
- Los cambios internos que no afectan al jugador solo se anotan si cambian el desarrollo o la compatibilidad.
- Cada versión publicada mueve su contenido de `Unreleased` a una sección con número y fecha.
- No se borra historial ya publicado.

## Ramas y versiones

- `main` debe poder compilarse siempre que exista código.
- Las funciones grandes pueden ir en ramas cortas: `feat/expediciones`, `fix/arena-jefe`.
- Una versión de prueba se identifica con `0.x.0`; un arreglo, con `0.x.y`.
- Antes de `1.0.0`, los formatos de datos pueden cambiar. Después, cualquier cambio incompatible necesita migración y aviso en el changelog.

## Qué no se hace sin pedirlo

- Publicar en CurseForge, Modrinth u otra plataforma.
- Cambiar la licencia.
- Subir una versión a producción.
- Borrar datos de mundos ajenos.
- Añadir dependencias pesadas sin justificarlo en una decisión.
