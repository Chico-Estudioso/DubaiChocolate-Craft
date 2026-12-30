# Documentación de DubaiChocolate-Craft

Este directorio guarda el diseño y el seguimiento del proyecto. Los documentos no son decoración: cada uno tiene una función y se actualiza cuando cambia aquello que describe.

## Orden de lectura

| Orden | Documento | Qué responde | Se actualiza cuando... |
| --- | --- | --- | --- |
| 1 | [00-vision.md](00-vision.md) | Qué queremos hacer, para quién y con qué límites | Cambia la identidad o un pilar |
| 2 | [01-referencia-original.md](01-referencia-original.md) | Qué hacía Chocolate Quest y qué tomamos de él | Se añade o corrige un dato del original |
| 3 | [02-diseno-dungeons.md](02-diseno-dungeons.md) | Cómo son las dungeons, los jefes, el botín y la progresión | Cambia el diseño jugable |
| 4 | [03-arquitectura-tecnica.md](03-arquitectura-tecnica.md) | Cómo se implementa en NeoForge 1.21.1 | Cambia la estructura del código, los datos o las pruebas |
| 5 | [04-seguimiento.md](04-seguimiento.md) | Qué se está haciendo, qué falta y qué pasó en cada sesión | Al final de cada sesión |
| 6 | [05-decisiones.md](05-decisiones.md) | Qué está decidido, qué es solo una propuesta y por qué | Se toma, cambia o rechaza una decisión |
| 7 | [06-guia-dungeons-propias.md](06-guia-dungeons-propias.md) | Cómo exportar una zona construida a una plantilla válida para el mod | Cambia el comando de exportación o los límites de la plantilla |

Fuera de esta carpeta están los documentos de entrada:

- [README principal](../README.md): portada y estado.
- [ROADMAP](../ROADMAP.md): fases, versiones y tareas de alto nivel.
- [CHANGELOG](../CHANGELOG.md): cambios visibles para quien juega.
- [CONTRIBUTING](../CONTRIBUTING.md): reglas de trabajo y cierre de sesión.

## Qué documento manda en cada caso

- Si hay duda sobre **qué queremos ser**, manda `00-vision.md`.
- Si hay duda sobre **qué hacía el original**, manda `01-referencia-original.md`, con la advertencia de que las fuentes comunitarias pueden tener errores.
- Si hay duda sobre **cómo se juega**, manda `02-diseno-dungeons.md`.
- Si hay duda sobre **cómo se programa**, manda `03-arquitectura-tecnica.md`.
- Si hay duda sobre **qué toca ahora**, manda `04-seguimiento.md`.
- Si hay duda sobre **por qué algo es así**, manda `05-decisiones.md`.

Si dos documentos se contradicen, se corrige uno de los dos en la misma sesión. No se deja la contradicción para "más adelante".

## Convenciones de escritura

- Español claro, frases cortas y voz activa.
- Los términos técnicos se explican la primera vez que aparecen.
- Los nombres de dungeon, jefes y objetos son **propuestas iniciales** hasta que una decisión los cierre.
- Las cifras de equilibrio son puntos de partida para probar, no verdades.
- Las fuentes externas se citan con enlace y fecha de consulta.
- Las tareas llevan id `DCC-NNN` y no se reutilizan ids.

## Estado de esta documentación

- Versión: `0.0.0`.
- Fecha de la primera revisión: 2026-12-28.
- Estado: base inicial creada. Las decisiones marcadas como "Propuesta" todavía se pueden discutir antes de escribir código que dependa de ellas.
