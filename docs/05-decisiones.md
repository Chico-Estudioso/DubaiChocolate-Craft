# Registro de decisiones

Cada decisión importante se anota aquí. Una decisión no se cambia en silencio: se sustituye por otra y se explica por qué.

## Estados

- **Aceptada:** se puede usar como base de trabajo.
- **Propuesta:** es la opción prevista, pero se puede discutir o cambiar antes de que el código dependa de ella.
- **Pendiente:** hay que decidirla antes de una fecha o tarea concreta.
- **Sustituida:** ya no vale; se indica la decisión nueva.
- **Rechazada:** se consideró y no se eligió.

## Plantilla

```markdown
## ADR-NNN: Título

- Fecha:
- Estado:
- Sustituye a:

### Contexto

Qué problema hay que resolver.

### Decisión

Qué se elige.

### Consecuencias

Qué se vuelve más fácil, qué se vuelve más difícil y qué habrá que comprobar.
```

---

## ADR-001: Referencia Chocolate Quest y plataforma NeoForge 1.21.1

- Fecha: 2026-12-28
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

El repositorio empezó como "remake de Chocolate Craft", pero el mod famoso de 1.7.10 con dungeons es **Chocolate Quest** (antes Better Dungeons), de Chocolatin. Chocolate Craft es otro mod, centrado en chocolate. Además, el proyecto ya indicaba Minecraft 1.21.1 y el usuario confirmó NeoForge.

### Decisión

- La referencia principal es **Chocolate Quest**, en su versión de 1.7.10.
- El cargador es **NeoForge** para **Minecraft 1.21.1**.
- No se incluye contenido de Chocolate Craft como base. Cualquier idea de chocolate será solo identidad propia, no una mezcla de mods.

### Consecuencias

- Todas las funciones se diseñan para NeoForge 1.21.1 y Java 21.
- No hay que mantener compatibilidad con Forge 1.7.10 ni con otros cargadores.
- La referencia de diseño está en [01-referencia-original.md](01-referencia-original.md).

---

## ADR-002: Contenido propio y sin recursos del original

- Fecha: 2026-12-28
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

El mod original figura como *All Rights Reserved* en CurseForge. Aunque las ideas de juego se pueden estudiar, copiar su expresión concreta puede causar problemas legales y además nos impide tener una identidad propia.

### Decisión

- No se copia código, texturas, modelos, sonidos, música, traducciones, plantillas ni nombres propios del original.
- Los jefes, objetos y lugares llevan nombres nuevos.
- Las mecánicas generales se rediseñan con nuestro sistema de niveles, sellos y campamento.
- Cada recurso de terceros debe tener licencia compatible y crédito.

### Consecuencias

- Hay que crear todos los recursos desde cero o encargarlos con licencia clara.
- "Gancho", "botas de salto" o "armadura pesada" son mecánicas genéricas; "Hookshot", "Cloud Boots" o "Shelob" no se usan como nombres.
- Antes de publicar se hará una revisión de nombres, recursos y créditos.

---

## ADR-003: Versionado y cierre de fases

- Fecha: 2026-12-28
- Estado: **Aceptada**
- Sustituye a: —

### Contexto

El proyecto necesita un seguimiento constante y una forma sencilla de saber qué está terminado.

### Decisión

- Se usa versionado semántico: `0.0.0` para documentación, `0.x.0` para pruebas y `1.0.0` para la primera versión estable.
- El trabajo se organiza en fases con tareas y criterios de hecho.
- Una sesión no se cierra sin actualizar changelog, roadmap, estado y decisiones.
- `1.0.0` no añade contenido nuevo: solo cierra y corrige lo que ya existe.

### Consecuencias

- El roadmap puede cambiar, pero cada cambio queda anotado.
- Las versiones de prueba pueden cambiar formatos de datos sin migración; después de `1.0.0`, no sin aviso.

---

## ADR-004: Generación con estructuras y piezas conectadas

- Fecha: 2026-12-28
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

Las dungeons necesitan plantillas grandes, variaciones de salas, integración con biomas y compatibilidad con paquetes de datos. Escribir un generador propio de chunks desde cero añade riesgo y mantenimiento.

### Decisión

- Usar el sistema de estructuras de Minecraft con piezas conectadas (*jigsaw*), plantillas `.nbt`, procesadores y conjuntos de estructura.
- Usar JSON de generación de la versión 1.21.1, verificados contra ejemplos reales del entorno de desarrollo.
- Las puertas, arenas y spawners con lógica viven en bloques con entidad de bloque y en el estado de la instancia, no en procesadores.
- Un tipo propio de colocación solo se añade si hace falta que la configuración del mod controle la generación.

### Consecuencias

- La Fase 1 debe confirmar el esquema exacto de 1.21.1.
- La generación se puede sobrescribir con paquetes de datos.
- La configuración de generación desde el mod puede llegar más tarde que el resto.

---

## ADR-005: Definiciones de expedición como datos del servidor

- Fecha: 2026-12-28
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

Las familias, niveles, jefes y mesas de botín deben poder ajustarse sin recompilar. También deben poder recargarse y validarse sin tumbar el servidor.

### Decisión

- Las definiciones viven en `data/dubaichocolate/dungeon/<familia>.json`.
- El servidor las carga con un listener de recarga y las recarga con `/reload`.
- No se usa un registro dinámico de datos en la primera implementación.
- El cliente recibe por red solo lo necesario para el cuaderno y la interfaz.
- Una definición inválida se marca como inválida y se informa del error; no se cae el servidor.

### Consecuencias

- Hay que documentar el formato y escribir pruebas de validación.
- Los cambios de definición se aplican a instancias existentes solo en la parte de juego que se lea en vivo; la generación del mundo no cambia en chunks ya creados.

---

## ADR-006: Identidad y estado de una instancia

- Fecha: 2026-12-28
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

El mod debe saber qué dungeon es cada estructura generada, qué jefe está muerto, qué cofres se abrieron y qué jugadores ya obtuvieron el sello.

### Decisión

- Cada dungeon tiene un bloque **Núcleo de Expedición**.
- La identidad de la instancia es `dimensión + posición del núcleo`.
- El estado de la instancia se guarda en `SavedData` por dimensión.
- El progreso del jugador se guarda con datos adjuntos de NeoForge; si la API da problemas, se usa `SavedData` por UUID con una decisión nueva.
- El núcleo no se puede romper en supervivencia.

### Consecuencias

- Romper el núcleo en creativo deja estado huérfano; se puede añadir un comando de recuperación.
- Las pruebas deben cubrir descarga de chunks, muerte, cambio de dimensión y reconexión.

---

## ADR-007: Toque propio con Sellos de Cacao, planos y campamento

- Fecha: 2026-12-28
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

En el original, muchos objetos solo se conseguían por comercio, cofres o tiradas. Queremos conservar la emoción del botín sin que una racha mala bloquee el progreso.

### Decisión

- El jefe entrega un **Sello de Cacao** garantizado la primera vez que cada jugador lo vence.
- El sello, los materiales de familia y los planos permiten fabricar reliquias en el campamento.
- Las victorias siguientes dan materiales y una tirada de reliquia.
- Si la reliquia ya está desbloqueada, la tirada se convierte en materiales.
- Los sellos no ocupan inventario ni se pierden al morir.

### Consecuencias

- Hay que implementar progreso por jugador y protección contra duplicados.
- Las reliquias dejan de depender de una sola tirada, pero el campamento se vuelve una parada importante del bucle.
- El campamento y los planos entran en `0.3.0`, no en `0.1.0`.

---

## ADR-008: Alcance de contenido para `1.0.0`

- Fecha: 2026-12-28
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

El original tenía muchas capas: estructuras, mobs, jefes, NPC, magia, armas de fuego, armaduras y más. Repetir todo a la vez multiplicaría el tiempo y bajaría la calidad.

### Decisión

El contenido principal de `1.0.0` será:

- Seis familias de dungeon: Bastión del Alba (`T1`), Nido de la Hilandera (`T2`), La Presa Dorada (`T2`), Fortaleza de Escarcha (`T3`), Ciudad de Obsidiana (`T3`) y Fortaleza Olvidada (`T4`).
- Un Campamento de Expedición, como estructura aparte.
- Cinco reliquias: Gancho de Expedición, Botas de Niebla, Armadura Pesada, Hoja Elemental y Amuleto del Umbral.
- Dos o tres enemigos por familia y un jefe por familia.
- Cuaderno, sellos, planos, comercio básico y botín por niveles.

Queda fuera de `1.0.0`: armas de fuego, dimensiones propias, facciones complejas, magia con maná, motor de misiones, PvP competitivo y más de 200 objetos.

### Consecuencias

- El conteo de familias debe ser siempre seis más el campamento en todos los documentos.
- Las ideas fuera de alcance pueden volver como módulo opcional con una decisión nueva.

---

## ADR-009: Sin armas de fuego en el núcleo

- Fecha: 2026-12-28
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

Las armas de fuego existen en las betas del original, pero añaden munición, recarga, puntería, sonido y equilibrio de combate a distancia. Ya tenemos arcos, ballestas y armas elementales.

### Decisión

- No hay armas de fuego en `1.0.0`.
- Se pueden estudiar como módulo opcional después de `1.0.0`, desactivado por defecto.
- Los enemigos piratas usan ballesta, no pistola.

### Consecuencias

- Menos objetos y menos equilibrio que mantener.
- Si el módulo se añade, necesita decisión propia y no puede romper el equilibrio base.

---

## ADR-010: Idioma de documentación e identificadores

- Fecha: 2026-12-28
- Estado: **Aceptada**
- Sustituye a: —

### Decisión

- Documentación, changelog y mensajes de commit en español.
- Identificadores de código, datos y recursos en inglés.
- Textos visibles para el jugador traducidos al menos a español e inglés.

### Consecuencias

- Los nombres de archivo y código son consistentes con Minecraft.
- La documentación puede ser leída por el equipo sin traducir términos técnicos.

---

## ADR-011: Nombre, id de mod y comandos de trabajo

- Fecha: 2026-12-28
- Estado: **Pendiente**
- Sustituye a: —

### Contexto

El repositorio se llama DubaiChocolate-Craft y el README ya usa ese nombre. El id de mod y el grupo de paquetes deben fijarse antes de crear el proyecto, porque cambiarlos después afecta a mundos y recursos.

### Propuesta

- Nombre visible: **DubaiChocolate-Craft**.
- Id de mod y espacio de nombres: `dubaichocolate`.
- Grupo y paquete raíz: `com.dubaichocolate`.
- Clase principal: `DubaiChocolateMod`.
- Comando de administración y pruebas: `/dcc`.

### Consecuencias si se acepta

- Todos los ids de registro empiezan por `dubaichocolate:`.
- El comando `/dcc` queda reservado por el mod.
- Cambiar el nombre visible más adelante es posible, pero el id de mod no debería cambiar después de publicar.

---

## ADR-012: Licencia del proyecto

- Fecha: 2026-12-28
- Estado: **Pendiente**
- Sustituye a: —

### Contexto

El repositorio no tiene licencia. Sin licencia no se puede publicar con claridad ni aceptar contribuciones externas.

### Opciones

- Código abierto con una licencia permisiva o copyleft.
- Código visible pero con todos los derechos reservados.
- Licencia separada para código y recursos.

### Decisión

Pendiente. No bloquea el desarrollo, sí cualquier publicación o contribución externa.

---

## ADR-013: Presentación visual sin dependencias pesadas al principio

- Fecha: 2026-12-28
- Estado: **Propuesta**
- Sustituye a: —

### Contexto

Los jefes y mobs propios necesitan modelos y animaciones. Añadir una librería de animación desde el primer día aumenta dependencias y trabajo de integración.

### Decisión

- Empezar con modelos y animaciones de estilo vanilla y renderizadores propios solo donde aporten.
- Evaluar una librería de animación si un jefe no se puede animar bien sin ella.
- Cualquier dependencia nueva se anota como decisión y se justifica.

### Consecuencias

- Menos riesgo en la Fase 1 y la Fase 2.
- Los jefes pueden verse más sencillos al principio; se mejora cuando el bucle sea divertido.

---

## Decisiones que se cerrarán al empezar a programar

| Decisión | Cuándo | Tarea |
| --- | --- | --- |
| Versión exacta de NeoForge y del complemento de Gradle | Fase 1 | `DCC-002` |
| Nombre, id de mod y paquetes (`ADR-011`) | Antes de `DCC-003` | `DCC-002` |
| Esquema exacto de estructuras 1.21.1 | Inicio de Fase 2 | `DCC-006` |
| Formato de definiciones y carga (`ADR-005`) | Inicio de Fase 3 | Tareas de `0.2.0` |
| Datos adjuntos frente a `SavedData` por UUID | Inicio de Fase 3 | Tareas de `0.2.0` |
| Licencia (`ADR-012`) | Antes de publicar | Revisión de `0.9.0` |
