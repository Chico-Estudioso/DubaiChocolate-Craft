# Tareas

Estados: `libre`, `en curso`, `hecha`. Al terminar, mueve la tarea a Hechas y anota el commit.

## Libres

| Id | Tarea | Fase | Ficheros que toca | Notas |
| --- | --- | --- | --- | --- |
| T-01 | Efecto de los braseros de la Fortaleza de Escarcha (dar respiro al jugador cerca de un brasero; p. ej. quitar congelación o dar un pequeño alivio) | `0.4.0` | `entity/GlacialCustodian` o clase nueva en `expedition/`; `docs/` | Independiente de T-02. Evitar tocar registros compartidos si se puede. |
| T-03 | Familia Fortaleza Olvidada (T4, subterránea): autómatas y guardián final | `0.4.0` | Igual que T-02 | Empezar cuando T-02 esté integrada, para no coincidir en los registros compartidos. |

## En curso

| Id | Tarea | Agente | Rama | Inicio |
| --- | --- | --- | --- | --- |
| T-02 | Familia Ciudad de Obsidiana (T3, Nether): plantilla, estructura, enemigos, jefe cónsul, objeto propio, botín, texturas y traducciones | agente-2 | `agente/agente-2/ciudad-obsidiana` | 2026-12-30 |

## Hechas

| Id | Tarea | Agente | Commit |
| --- | --- | --- | --- |
| T-00 | Cierre de `0.3.0` (zona segura y comerciante del campamento) | Buffy | `4f45e55`, `05142f9` |
| T-00b | Fortaleza de Escarcha (T3) | Buffy | `0aba7b5`, `324b1e8`, `8d02339` |
