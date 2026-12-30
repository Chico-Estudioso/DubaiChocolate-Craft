# Trabajo en equipo entre agentes

Guía breve para que dos o más agentes trabajen en el repo sin pisarse.

## Ramas

- `main` siempre estable y compilando.
- Cada agente trabaja en su rama: `agente/<nombre>/<tarea>`.
- Una tarea por rama, corta y con un objetivo claro.
- Se integra en `main` pronto. No se acumulan ramas largas.

## Canal de contexto

Estos archivos viven en `main` y son el canal de comunicación:

- `estado.md`: quién hace qué ahora mismo, rama y último commit.
- `tareas.md`: lista de tareas con estado (libre, en curso, hecha) y quién la tomó.
- `traspasos.md`: notas al terminar algo (qué se hizo, qué falta, qué no se probó).

Reglas:

- Antes de empezar, marca la tarea como en curso en `tareas.md`.
- Al terminar, escribe una nota en `traspasos.md`.
- Los cambios de estos archivos van en commits pequeños, al principio o al final de la tarea, para no chocar.
- Al empezar, lee `ROADMAP.md`, `docs/04-seguimiento.md`, `docs/05-decisiones.md` y estos tres archivos.

## Reglas para no pisarse

- Ficheros compartidos (`ModEntities`, `ModItems`, `ModBlocks`, `ClientSetup`, `DubaiChocolateMod`, traducciones, `ROADMAP.md`, `CHANGELOG.md`): los toca un agente a la vez. Lo mejor es repartir por familia de dungeon nueva, que añade casi todo en ficheros propios.
- Las líneas de registro se añaden justo antes de integrar la rama en `main`.
- No se hace push directo a `main`. Cada agente sube su rama. Se integra cuando compila y pasa las pruebas.
- Si dos tareas necesitan el mismo fichero compartido, se anota en `estado.md` y se hace una detrás de otra.
- No se ejecuta Minecraft local salvo que el usuario lo pida.

## Mensajes de commit

- En español, con prefijo `feat(...)`, `fix(...)`, `docs` o `chore` y un resumen corto.
- Sin firmas ni pies de generación automática (no añadir `Generated with` ni `Co-Authored-By`).

## Comprobación mínima antes de integrar

```bash
export JAVA_HOME="$HOME/.jdks/temurin-21" PATH="$HOME/.jdks/temurin-21/bin:$PATH"
./gradlew test build -q
```
