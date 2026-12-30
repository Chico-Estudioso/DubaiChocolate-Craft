# Guía: exportar una zona construida a una plantilla

Esta guía explica cómo convertir una zona construida en el mundo en una plantilla `.nbt` válida para el mod. La importación como paquete de datos con su definición de expedición llega en la tarea siguiente de la Fase 6.

## 1. Construye la zona

- Usa un mundo de pruebas en creativo.
- Construye la dungeon entera: entrada, salas, arena del jefe y salida.
- Decide dos esquinas opuestas que encierren todo lo que quieres exportar. El comando las toma como posiciones incluidas.
- Límites de la zona: como máximo 128 bloques por lado (X, Y y Z) y 1 000 000 de bloques en total.

## 2. Coloca los bloques propios del mod

- Coloca al menos un **Núcleo de Expedición** (`dubaichocolate_craft:expedition_core`) dentro de la zona. El comando escribe en él la familia que indiques.
- Si quieres cofres con botín, colócalos con su tabla de botín; la plantilla guarda el bloque y su entidad.
- Los bloques de oleada (`dubaichocolate_craft:wave_spawner`) y la puerta de sello (`dubaichocolate_craft:seal_door`) se exportan como cualquier otro bloque.

## 3. Ejecuta el comando

Con nivel de permiso 2 (operador) y con todos los chunks de la zona cargados:

```text
/dcc dungeon export <familia> <desde> <hasta>
```

- `<familia>`: id de la familia nueva, en minúsculas, números y guion bajo (por ejemplo `mi_dungeon`). No puede ser una familia que ya exista en el mod ni `campamento`.
- `<desde>` y `<hasta>`: las dos esquinas opuestas, por ejemplo `10 60 10 42 75 54`.

El comando comprueba:
- que el nombre sea válido;
- que la zona cumpla los límites de tamaño;
- que los chunks estén cargados;
- que la zona tenga al menos un Núcleo de Expedición;
- que no exista ya una plantilla con el id `dubaichocolate_craft:<familia>/start`.

## 4. Recoge el archivo

Si todo va bien, el juego guarda la plantilla en:

```text
<tu mundo>/generated/dubaichocolate_craft/structures/<familia>/start.nbt
```

La ruta relativa aparece en el mensaje de confirmación. Para que el mod (y otros mundos) la usen, copia el archivo a un paquete de datos en:

```text
data/dubaichocolate_craft/structure/<familia>/start.nbt
```

o, para probar dentro del repo, a `src/main/resources/data/dubaichocolate_craft/structure/<familia>/start.nbt`.

Se exportan también las entidades de la zona, salvo los jugadores.

## 5. Volver a exportar

Si necesitas exportar otra vez con la misma familia, borra el archivo de `generated/` y ejecuta `/reload`; si no, el comando avisa de que la plantilla ya existe. También puedes usar otro nombre de familia.

## 6. Siguiente paso

La plantilla sola no crea una dungeon jugable. Falta crear su definición (`data/dubaichocolate_craft/dungeon/<familia>.json`), su estructura, su conjunto de plantillas y su etiqueta de biomas. La importación como paquete de datos se trabaja en la tarea siguiente de la Fase 6.
