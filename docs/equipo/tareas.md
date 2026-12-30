# Tareas

Estados: `libre`, `en curso`, `hecha`. Al terminar, mueve la tarea a Hechas y anota el commit.

## Libres

| Id | Tarea | Fase | Ficheros que toca | Notas |
| --- | --- | --- | --- | --- |
| T-08 | Fase 6: exportar una zona construida a una plantilla `.nbt` válida para el mod, con guía paso a paso | 6 | `DccCommands`, `TemplateExportRules`, `lang/es_es.json`, `lang/en_us.json`, `docs/` | Empezar por `DccCommands` |

## En curso

| Id | Tarea | Agente | Rama | Inicio |
| --- | --- | --- | --- | --- |
| T-08 | Fase 6: exportar una zona construida a una plantilla válida | Buffy | `agente/buffy/exportar-plantilla` | S-026 |

## Hechas

| Id | Tarea | Agente | Commit |
| --- | --- | --- | --- |
| T-01 | Efecto de los braseros de la Fortaleza de Escarcha (`FrostComfort`) | Buffy | ver `git log` |
| T-00 | Cierre de `0.3.0` (zona segura y comerciante del campamento) | Buffy | `4f45e55`, `05142f9` |
| T-00b | Fortaleza de Escarcha (T3) | Buffy | `0aba7b5`, `324b1e8`, `8d02339` |
| T-02 | Ciudad de Obsidiana (T3) | agente-2 | `fa06962`, `990698b`, `eef6cd4`, `225fce0` (integrada en `main` en `2b83e7a`) |
| T-03 | Fortaleza Olvidada (T4): familia completa integrada (parte no compartida `eeb11f8`; definición, `DungeonFamilies`, traducciones y pestaña en `main`) | Buffy | `eeb11f8` + commit de integración |
| T-04 | Fase 5: reliquias y progreso. Gancho de Expedición, Botas de Niebla, catálogo `RelicCatalog` y fabricación en el campamento (botón y `/dcc camp craft`) | Buffy | ver `git log` (`S-019`) |
| T-05 | Fase 5: botín de jefe por familia con protección contra duplicados (`BossRewardCatalog`, `BossRewardRules`, `ExpeditionRewards`) y comercio con materiales T3/T4 en la Mesa de Planos | agente-2 | `fd602da` (integrada en `main` en `47cddf5`) |
| T-06 | Fase 5: Armadura Pesada (`heavy_armor`), Hoja Elemental (`elemental_blade`) y Amuleto del Umbral (`threshold_amulet`): objetos, planos, compras, botín de jefe, texturas y pruebas | Buffy | `5d00fed` (integrada en `main` en `5d5303d`) |
| T-07 | Fase 5: revisión de jefes (reinicio tras 10 s sin jugadores a 32 bloques en los jefes de T2 a T4, aviso previo de las telarañas de La Hilandera, recolocación si se atascan y mensaje de material del jefe) | Buffy | `4b83b59` (`S-024`) + rama `agente/buffy/jefes-atasco` (`S-025`) |
