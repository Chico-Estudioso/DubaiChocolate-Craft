# Tareas

Estados: `libre`, `en curso`, `hecha`. Al terminar, mueve la tarea a Hechas y anota el commit.

## Libres

| Id | Tarea | Fase | Ficheros que toca | Notas |
| --- | --- | --- | --- | --- |
| — | Sin tareas libres de `0.4.0` | — | — | T-01, T-02 y T-00b están hechas; T-03 en curso |

## En curso

| Id | Tarea | Agente | Rama | Inicio |
| --- | --- | --- | --- | --- |
| T-05 | Botín de jefe (sello garantizado, materiales siempre, reliquia con probabilidad) y protección contra duplicados; comercio de Fase 5 con materiales de las familias T3 y T4 | agente-2 | `agente/agente-2/botin-comercio` | S-020 |

## Hechas

| Id | Tarea | Agente | Commit |
| --- | --- | --- | --- |
| T-01 | Efecto de los braseros de la Fortaleza de Escarcha (`FrostComfort`) | Buffy | ver `git log` |
| T-00 | Cierre de `0.3.0` (zona segura y comerciante del campamento) | Buffy | `4f45e55`, `05142f9` |
| T-00b | Fortaleza de Escarcha (T3) | Buffy | `0aba7b5`, `324b1e8`, `8d02339` |
| T-02 | Ciudad de Obsidiana (T3) | agente-2 | `fa06962`, `990698b`, `eef6cd4`, `225fce0` (integrada en `main` en `2b83e7a`) |
| T-03 | Fortaleza Olvidada (T4): familia completa integrada (parte no compartida `eeb11f8`; definición, `DungeonFamilies`, traducciones y pestaña en `main`) | Buffy | `eeb11f8` + commit de integración |
| T-04 | Fase 5: reliquias y progreso. Gancho de Expedición, Botas de Niebla, catálogo `RelicCatalog` y fabricación en el campamento (botón y `/dcc camp craft`) | Buffy | ver `git log` (`S-019`) |
