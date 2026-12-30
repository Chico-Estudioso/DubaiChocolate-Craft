# Tareas

Estados: `libre`, `en curso`, `hecha`. Al terminar, mueve la tarea a Hechas y anota el commit.

## Libres

| Id | Tarea | Fase | Ficheros que toca | Notas |
| --- | --- | --- | --- | --- |
| T-02 | Familia Ciudad de Obsidiana (T3/T4, Nether): plantilla, estructura, enemigos, jefe cónsul, objeto propio, botín, texturas y traducciones | `0.4.0` | Ficheros nuevos de la familia + registros compartidos (`ModEntities`, `ModItems`, `ClientSetup`, `DungeonFamilies`, traducciones) | Seguir el patrón de `fortaleza_escarcha` (ver `S-015` en `docs/04-seguimiento.md`). Reservar los registros compartidos en `estado.md` antes de tocarlos. |

## En curso

| Id | Tarea | Agente | Rama | Inicio |
| --- | --- | --- | --- | --- |
| T-03 | Fortaleza Olvidada (T4): parte no compartida hecha (plantilla, datos, entidades con registro propio `ModForgotten`, renderizadores, texturas, modelos); falta al integrar: definición, `DungeonFamilies`, traducciones y pestaña de creativo | Buffy | integrada en `main` (`eeb11f8`) | S-016 |

## Hechas

| Id | Tarea | Agente | Commit |
| --- | --- | --- | --- |
| T-01 | Efecto de los braseros de la Fortaleza de Escarcha (`FrostComfort`) | Buffy | ver `git log` |
| T-00 | Cierre de `0.3.0` (zona segura y comerciante del campamento) | Buffy | `4f45e55`, `05142f9` |
| T-00b | Fortaleza de Escarcha (T3) | Buffy | `0aba7b5`, `324b1e8`, `8d02339` |
