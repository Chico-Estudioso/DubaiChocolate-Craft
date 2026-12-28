# Diseño de dungeons y expediciones

Este documento describe cómo se juega. Los nombres, cifras y ataques son **propuestas iniciales** para probar. Se pueden cambiar, pero cada cambio importante se anota en [05-decisiones.md](05-decisiones.md).

## 1. El bucle de juego

1. **Descubrir:** el jugador encuentra un campamento o una dungeon mientras explora.
2. **Registrar:** el Cuaderno de Expedición anota la familia y el nivel. No hace falta una misión previa.
3. **Preparar:** el campamento vende suministros y permite fabricar reliquias con sellos, materiales y planos.
4. **Entrar:** la dungeon tiene una entrada clara, un recorrido principal, salas opcionales y una arena de jefe.
5. **Superar:** se limpian salas, se usan llaves de sello y se vence al jefe.
6. **Cobrar:** cofre del jefe, materiales y Sello de Cacao la primera vez que cada jugador vence a ese jefe.
7. **Volver:** la salida rápida se abre al terminar. El jugador decide si repite, sube de nivel o vuelve al campamento.

El juego no obliga a volver al campamento para guardar el progreso. Solo las reliquias y los suministros pasan por allí.

## 2. Vocabulario

| Término | Significado |
| --- | --- |
| **Familia** | Tipo de dungeon: Bastión del Alba, Nido de la Hilandera, etc. |
| **Nivel (`T0`–`T4`)** | Dificultad y franja de progresión prevista. |
| **Instancia** | Una dungeon concreta colocada en el mundo, con su propio estado. |
| **Núcleo de expedición** | Bloque que identifica la instancia y guarda su estado. |
| **Sello de Cacao** | Premio garantizado por vencer al jefe de una familia por primera vez. |
| **Plano** | Desbloqueo que permite fabricar una reliquia en el campamento. |
| **Reliquia** | Objeto especial de exploración o combate: gancho, botas, armadura, armas. |
| **Llave de sello** | Llave reutilizable dentro de su dungeon. No se gasta al usarla. |
| **Presupuesto de combate** | Número máximo de enemigos activos y enemigos totales que puede generar una zona. |

## 3. Familias de dungeon

| Nivel | Familia | Entorno | Duración objetivo | Papel |
| --- | --- | --- | --- | --- |
| `T0` | Campamento de Expedición | Llanuras o bosque templado | 5–10 min | Refugio, comercio y planos. No es una dungeon de combate. |
| `T1` | Bastión del Alba | Biomas templados, superficie | 10–15 min | Primera dungeon. Enseña el bucle completo. |
| `T2` | Nido de la Hilandera | Subterráneo, cuevas y roca | 15–25 min | Introduce verticalidad, telas y jefe que castiga la prisa. |
| `T2` | La Presa Dorada | Costa u océano | 15–25 min | Barco pirata. Introduce cubiertas, bodega y botín escondido. |
| `T3` | Fortaleza de Escarcha | Biomas nevados | 25–40 min | Introduce braseros de respiro y un jefe con armadura que se rompe. |
| `T3` | Ciudad de Obsidiana | Nether | 25–40 min | Distritos, lava y un jefe que divide la arena. |
| `T4` | Fortaleza Olvidada | Subterráneo profundo | 35–50 min | Desafío final. Combina llaves, oleadas y un jefe de tres fases. |

Las duraciones son objetivos de diseño. Se medirán en las pruebas de la Fase 4 y se ajustarán.

### Campamento de Expedición (`T0`)

- **Qué es:** una pequeña estructura segura con tienda, mesa de planos, cofre de suministros y una piedra de retorno.
- **Qué no es:** no tiene jefe ni oleadas. Los mobs hostiles no deben aparecer dentro.
- **Para qué sirve:** enseñar el sistema, dar un punto de referencia y permitir fabricar reliquias sin obligar a construir una base.
- **Toque propio:** el jugador puede registrar un campamento como "hogar de expedición". Solo se puede tener uno activo por mundo. Si se rompe o se pierde, se puede volver a registrar otro.
- **Riesgo:** que se convierta en una aldea automática que compita con las vanilla. Se mantiene pequeño y con funciones concretas.

### Bastión del Alba (`T1`)

- **Imagen:** fortaleza de piedra y madera, con estandartes desgastados y un patio interior. Se ve desde lejos.
- **Recorrido:** entrada, patio, dos salas laterales opcionales, cocina o armería, pasillo de llave y arena del jefe.
- **Enemigos:** Guardia de Ceniza (cuerpo a cuerpo, lento, avisa el golpe) y Ballestero de Ceniza (a distancia, se cubre y recarga).
- **Jefe:** Alcaide de Ceniza.
- **Recompensa característica:** Placa de Ceniza, material para planos y reliquias de nivel 1.
- **Qué enseña:** leer un ataque, usar cobertura y encontrar una llave sin perderse.

### Nido de la Hilandera (`T2`)

- **Imagen:** cueva transformada en nido, con telas, capullos, madrigueras y pasarelas de piedra. La entrada es una grieta visible en una ladera.
- **Recorrido:** descenso, sala de capullos, pasarelas sobre un vacío, cámara de huevos y arena colgante.
- **Enemigos:** Acechador (emboscada desde la tela) y Tejedor (ralentiza con telarañas, no hace daño alto).
- **Jefe:** La Hilandera.
- **Recompensa característica:** Seda Reforzada, útil para botas y armaduras ligeras.
- **Qué enseña:** mirar hacia arriba y hacia abajo, no solo hacia delante.

### La Presa Dorada (`T2`)

- **Imagen:** barco pirata encallado o fondeado cerca de la costa, con cubierta, castillo de popa y bodega.
- **Recorrido:** muelle o plancha de abordaje, cubierta, camarotes, bodega con cofres trampa y arena en la cubierta superior.
- **Enemigos:** Corsario (cuerpo a cuerpo, empuja) y Ballestero de Abordaje (dispara desde lo alto; usa ballesta, no armas de fuego).
- **Jefe:** Capitana Marea Negra.
- **Recompensa característica:** Tela de Vela Encantada, material para el gancho y armas.
- **Qué enseña:** luchar en espacios estrechos y usar el gancho para subir cubiertas.
- **Riesgo:** que el barco parezca una estructura decorativa. Debe tener al menos dos rutas y una bodega con decisión.

### Fortaleza de Escarcha (`T3`)

- **Imagen:** castillo de hielo y piedra en un bioma nevado, con braseros azules y puentes de hielo.
- **Recorrido:** puente, muralla, torre de braseros, salón congelado, prisión y arena.
- **Enemigos:** Centinela de Escarcha (lento, resistente, ataque de área) y Cazador de Niebla (rápido, hostiga de lejos).
- **Jefe:** El Custodio Glacial.
- **Mecánica propia:** los braseros de la arena dan "respiro" (reducen el daño de escarcha y derriten la armadura del jefe). No hay barra de temperatura ni sistema de frío general.
- **Recompensa característica:** Núcleo de Escarcha.
- **Qué enseña:** controlar el espacio y usar el entorno durante la pelea.

### Ciudad de Obsidiana (`T3`)

- **Imagen:** ciudad del Nether con distritos de ladrillo negro, puentes sobre lava y torres de basalto.
- **Recorrido:** puerta, plaza, dos distritos opcionales, puente de lava, sala del consejo y arena.
- **Enemigos:** Legionario Ígneo (escudo, cuerpo a cuerpo) y Brujo de Brasas (ataques a distancia con aviso en el suelo).
- **Jefe:** Cónsul de Obsidiana.
- **Recompensa característica:** Obsidiana Forjada, material para armadura pesada y armas de fuego elemental.
- **Qué enseña:** pelear cerca de peligros ambientales sin que la lava sea la única amenaza.
- **Riesgo:** el Nether ya es peligroso. La estructura no debe añadir caídas inevitables al vacío ni caminos de un solo bloque.

### Fortaleza Olvidada (`T4`)

- **Imagen:** fortaleza subterránea cubierta de raíces y metal oxidado, con autómatas y luz de cristal.
- **Recorrido:** tres sellos de puerta, dos alas opcionales, biblioteca, taller y arena final.
- **Enemigos:** Autómata de Guardia (lento, mucha vida, golpe telegrafiado) y Espectro de Sala (aparece y desaparece, obliga a moverse).
- **Jefe:** El Guardián del Umbral.
- **Recompensa característica:** Material de Umbral, usado en la reliquia más avanzada.
- **Qué enseña:** todo lo anterior junto. Es la dungeon que más se acerca a una "prueba final" sin convertirse en una esponja de vida.

## 4. Reglas de construcción

Todas las familias deben cumplir estas reglas:

1. **Silueta reconocible.** La entrada o la parte principal se distingue a unos 48 bloques en condiciones normales de visión.
2. **Integración con el terreno.** Nada de estructuras flotando ni cimientos gigantes que se vean desde lejos. Se permiten muros de contención y relleno si quedan naturales.
3. **Entrada clara.** La puerta principal se distingue de las decorativas. Un cartel, una luz o una forma distinta debe guiar sin texto.
4. **Ruta principal y rutas opcionales.** La principal se puede completar en solitario. Las opcionales dan botín, historia o atajos.
5. **Sin laberintos sin pistas.** Si hay una bifurcación importante, algo en el entorno debe indicar cuál es el camino principal.
6. **Atajos de vuelta.** Al menos uno por dungeon, que se abre desde el lado del jefe o al terminar.
7. **Arena de jefe justa.** Espacio para esquivar, al menos dos coberturas o pilares, sin esquinas donde el jugador quede atrapado, sin caídas mortales inevitables.
8. **Sin bloqueos permanentes.** Ninguna llave se consume. Si se pierde, se puede recuperar en la entrada.
9. **Secretos con recompensa justa.** Un secreto da materiales, un cofre extra o una pista, nunca una reliquia obligatoria.
10. **Luz suficiente para pelear.** Las zonas oscuras son una elección, no la norma. Un jugador debe distinguir enemigos y ataques.
11. **Materiales del bioma.** La paleta principal debe parecer del lugar, con un acento propio de la familia.
12. **Nada de copiar plantillas del original.** Las construcciones se diseñan desde cero.

### Tamaños orientativos

| Nivel | Huella aproximada | Altura | Salas principales | Salas opcionales |
| --- | --- | --- | --- | --- |
| Campamento | 24 × 24 | 12 | 1 zona | 0 |
| `T1` | 48 × 48 | 28 | 5–6 | 1–2 |
| `T2` | 64 × 64 | 36 | 6–8 | 2 |
| `T3` | 80 × 80 | 48 | 8–10 | 2–3 |
| `T4` | 96 × 96 | 56 | 10–12 | 3 |

Son medidas para planificar plantillas, no límites rígidos. Si una sala necesita más altura, se ajusta la plantilla antes que comprimirla.

## 5. Encuentros y spawners

### Reglas generales

- Cada zona tiene un **presupuesto de combate**: máximo de enemigos activos y máximo de enemigos totales.
- Un spawner genera oleadas cortas. La siguiente oleada aparece cuando quedan pocos enemigos de la anterior o pasa un tiempo máximo.
- El spawner se apaga cuando se agota su presupuesto. No se puede farmear para siempre.
- Los spawners no se activan si el jugador más cercano está en creativo o espectador.
- Los enemigos generados por una dungeon se desvanecen si no hay ningún jugador en 48 bloques durante 30 segundos.
- Los enemigos no deben aparecer encima del jugador ni detrás de una pared sin aviso. Cada punto de aparición tiene una marca visible o un sonido previo.
- Al morir el jefe, todos los spawners de la instancia se apagan.
- Los mobs de la dungeon no se mezclan con los mobs vanilla de la zona. Si un mob de la dungeon sale de su radio, vuelve o se desvanece.

### Presupuesto inicial propuesto

| Nivel | Activos en solitario | Extra por jugador | Tope de activos | Total por spawner |
| --- | --- | --- | --- | --- |
| `T1` | 4 | +2 | 9 | 6 |
| `T2` | 6 | +2 | 12 | 8 |
| `T3` | 8 | +3 | 15 | 10 |
| `T4` | 10 | +3 | 18 | 12 |

Los invocados por el jefe cuentan dentro del tope de activos. Si el tope está lleno, el jefe no invoca hasta que haya hueco.

Estos números se prueban en la Fase 3. Si una sala se resuelve demasiado rápido o demasiado despacio, se ajusta el presupuesto antes que la vida de los mobs.

### Roles de enemigo

Cada familia usa como máximo tres roles:

- **Cuerpo a cuerpo:** acerca, presiona y obliga a moverse. Ataque con aviso corto.
- **A distancia:** obliga a usar cobertura o a acercarse. Tiene recarga visible.
- **Apoyo o control:** telarañas, empujones, escudos, invocaciones limitadas. No debe alargar la pelea sin aportar decisiones.

Los enemigos de una misma familia se coordinan de forma sencilla: el cuerpo a cuerpo entra primero, el de lejos busca línea de tiro y el de apoyo espera su recarga. No hace falta una IA de facciones compleja.

## 6. Jefes

### Plantilla mínima de un jefe

- **Dos fases** como mínimo para `T1`–`T3`; tres para `T4`. Nunca más de tres.
- **Dos o tres ataques por fase**, cada uno con una señal clara: sonido, partículas, cambio de postura o luz en el suelo.
- **Tiempo de aviso mínimo:** 0,6 segundos para ataques fuertes; 1 segundo o más para ataques de área grandes.
- **Ventana de castigo:** después de un ataque fuerte, el jefe queda vulnerable o se queda quieto el tiempo suficiente para devolver dos o tres golpes.
- **Sin daño inevitable.** Todo ataque se puede esquivar, bloquear o evitar con posición.
- **Sin romper equipo.** Nada de armas o armaduras destruidas para siempre.
- **Sin invocaciones infinitas.** Los invocados respetan el tope y desaparecen al morir el jefe.
- **Reinicio limpio.** Si no queda ningún jugador en la arena durante 10 segundos, el jefe vuelve a su posición, recupera su vida y la puerta se abre. No se pierde botín porque todavía no se ha soltado.
- **Barra de jefe vanilla.** Nombre visible, sin interfaz nueva obligatoria.
- **Recompensa clara.** Cofre o entrega directa, sello la primera vez y materiales siempre.

### Propuestas de jefe

| Familia | Jefe | Fase 1 | Fase 2 | Ventana de castigo |
| --- | --- | --- | --- | --- |
| Bastión del Alba | Alcaide de Ceniza | Espadazo amplio y embestida con aviso | Dos guardias como máximo y golpe al suelo en área | Después del golpe al suelo, tarda en recuperarse |
| Nido de la Hilandera | La Hilandera | Lanza telarañas y muerde si te acercas | Trepa y cae sobre una zona marcada; invoca acechadores con límite | Queda enredada un momento tras la caída |
| La Presa Dorada | Capitana Marea Negra | Ballesta y corte de sable | Llama a corsarios y lanza un barril con mecha | Recarga la ballesta y se queda quieta |
| Fortaleza de Escarcha | El Custodio Glacial | Golpe de escarcha y onda lenta | Se cubre de hielo; los braseros encendidos lo derriten y lo aturden | Al perder la armadura, se arrodilla unos segundos |
| Ciudad de Obsidiana | Cónsul de Obsidiana | Abanico de fuego y puñetazo ígneo | Se divide en dos efigies; hay que derribar ambas para dañarlo | Después de cada división, las efigies tardan en volver |
| Fortaleza Olvidada | El Guardián del Umbral | Autómatas limitados y golpe de brazo | Haces de luz marcados en el suelo y escudos que hay que rodear | Al fallar un haz, el escudo desaparece un momento |

Los nombres y ataques son borradores. La prioridad es que cada jefe se sienta distinto aunque comparta reglas.

## 7. Llaves, puertas y arenas

- **Llave de sello:** objeto reutilizable de la familia. Abre una puerta concreta de su dungeon. No se gasta.
- **Puerta de sello:** solo se abre con la llave de su familia. Se puede abrir desde el lado del jefe cuando la sala está limpia, para crear un atajo.
- **Recuperación:** si el jugador pierde la llave, la entrada de la dungeon puede entregar otra. Solo ocurre si la puerta correspondiente sigue cerrada y el jefe sigue vivo.
- **Arena de jefe:** al entrar un jugador en survival, se cierra la puerta y empieza la pelea. Al morir el jefe, se abre.
- **Si todos mueren:** la arena se reinicia y la puerta se abre para que el grupo pueda volver a intentarlo.
- **Si alguien sale a mitad de pelea:** no se le impide huir. El jefe se reinicia solo si no queda nadie dentro.

## 8. Botín, sellos, planos y reliquias

### Tres capas de recompensa

1. **Suministros:** comida, flechas, bloques, pociones y materiales vanilla. Ayudan a seguir explorando.
2. **Materiales de familia:** Placa de Ceniza, Seda Reforzada, Tela de Vela Encantada, Núcleo de Escarcha, Obsidiana Forjada, Material de Umbral. Caen de mobs y del jefe.
3. **Reliquias y planos:** el premio que cambia la forma de jugar. No depende solo de una tirada.

### Primera victoria y victorias siguientes

| Momento | Recompensa |
| --- | --- |
| Primera vez que un jugador vence al jefe de una familia | Sello de Cacao de esa familia, materiales y un fragmento de plano |
| Victorias siguientes del mismo jugador | Materiales, botín normal y una tirada de reliquia |
| Reliquia ya desbloqueada o ya obtenida | La tirada se convierte en materiales de esa familia |
| Cofres de la dungeon | Botín aleatorio con mesa propia del nivel; nunca una reliquia obligatoria para avanzar |
| Campamento | Suministros a cambio de materiales; fabricación de reliquias con sello, materiales y plano |

El sello se guarda en el Cuaderno de Expedición. No ocupa inventario ni se puede perder al morir. La primera victoria es por jugador, no por grupo: si dos personas vencen juntas al jefe por primera vez, las dos reciben su sello.

### Reliquias iniciales

| Reliquia | Qué hace | Límite para que no rompa el juego | Se desbloquea con |
| --- | --- | --- | --- |
| Gancho de Expedición | Se lanza a una pared o borde, engancha y tira del jugador hacia ese punto | No atraviesa bloques; alcance máximo; enfriamiento; no funciona en algunas zonas marcadas | Sello del Bastión + Tela de Vela Encantada |
| Botas de Niebla | Salto extra en el aire y caída lenta mientras se mantiene pulsado | Carga limitada que se recarga en el suelo; no es vuelo libre; enfriamiento tras usarlas | Sello del Nido + Seda Reforzada |
| Armadura Pesada | Más protección y resistencia al empuje; menos velocidad y peor salto | Set completo para el bonus; no inmune a caídas ni a daño de entorno | Sello de la Fortaleza de Escarcha + Obsidiana Forjada |
| Hoja Elemental | Añade fuego, escarcha o rayo según el núcleo elegido | Un elemento por arma; se cambia en el campamento; daño extra modesto y efecto visible | Sello de la Ciudad de Obsidiana + materiales de dos familias |
| Amuleto del Umbral | Reduce el daño de un ataque fuerte una vez cada cierto tiempo | Carga larga; no se activa con daño continuo; aviso visual y sonoro | Sello de la Fortaleza Olvidada + Material de Umbral |

Los nombres son propuestas. Las cifras exactas se fijan en la Fase 5 después de probar las reliquias en las dungeons.

### Lo que no hacemos con el botín

- No ponemos reliquias en cofres al azar sin forma de conseguirlas después.
- No hacemos que un jefe suelte siempre lo mismo para todos: cada jugador participante tiene su propia tirada.
- No obligamos a repetir una dungeon más de tres veces para desbloquear una reliquia básica. Con el sello y los materiales, el camino debe ser claro.
- No usamos reliquias como llave obligatoria de una dungeon de su mismo nivel.

## 9. Dificultad y grupo

- El nivel de la dungeon marca la franja prevista: `T1` en solitario, `T2` en solitario o pareja, `T3` en pareja o trío, `T4` en trío o cuatro.
- Nada impide entrar solo a una dungeon alta. El jugador decide.
- La dificultad escala con el número de jugadores **dentro de los límites de la instancia**, no con todo el servidor.
- Escalado inicial: vida del jefe y presupuesto de oleada. El daño de los mobs sube poco para evitar muertes injustas.
- El escalado se puede desactivar en la configuración.
- Si un jugador entra a mitad de una pelea, cuenta para el escalado y para el botín si participa. El criterio exacto se prueba en la Fase 3.
- No hay niveles de personaje, experiencia de expedición ni estadísticas permanentes en la primera versión. El progreso es horizontal: sellos, planos y reliquias.

## 10. Multijugador

- El estado de la instancia es compartido: puertas, spawners, jefe, cofres y arena.
- El jefe no se duplica si dos jugadores entran a la vez.
- La primera victoria y el sello son por jugador.
- El cofre del jefe puede ser compartido; el botín de jefe por jugador se entrega aparte. La configuración permite usar solo cofre compartido.
- Si un jugador se desconecta durante la pelea, no bloquea el reinicio ni la apertura de la puerta.
- Las salas ya limpiadas no vuelven a generar oleadas, salvo que se reinicie la instancia con un comando de administrador.

## 11. Cuaderno de Expedición y experiencias de uso

- **Descubrir:** al acercarse a una dungeon o a su núcleo, se registra la familia y el nivel. También se registra al usar un mapa de expedición si se añade más adelante.
- **Ver:** el cuaderno muestra familias conocidas, nivel, jefe, sello obtenido, planos y materiales relevantes.
- **Ruta del Cacao:** una línea visual por nivel que se llena al obtener los sellos de ese nivel. No es una barra de experiencia.
- **Sin mapas externos obligatorios:** el mod no necesita un mod de mapas para funcionar. Los comandos `/dcc dungeon locate` y `/dcc dungeon place` son para pruebas y administración.
- **Accesibilidad:** los avisos de ataque de jefe no dependen solo del color. Usan sonido, forma y movimiento además de partículas.

## 12. Valores iniciales de generación

Estos valores se aplican a la configuración del mundo y se validan en la Fase 4. No son definitivos.

| Familia | Separación entre estructuras | Separación mínima desde otra del mismo tipo | Bioma o dimensión |
| --- | --- | --- | --- |
| Campamento | 40 chunks | 16 chunks | Llanuras y bosques templados |
| Bastión del Alba | 32 chunks | 12 chunks | Biomas templados de superficie |
| Nido de la Hilandera | 36 chunks | 14 chunks | Montaña, ladera o cueva subterránea |
| La Presa Dorada | 36 chunks | 14 chunks | Costa, playa u océano |
| Fortaleza de Escarcha | 40 chunks | 16 chunks | Nieve y picos helados |
| Ciudad de Obsidiana | 40 chunks | 16 chunks | Nether |
| Fortaleza Olvidada | 48 chunks | 20 chunks | Subterráneo profundo |

Cada familia usa su propio conjunto de estructura y su propia sal aleatoria. Así, desactivar una no cambia la posición de las demás.

## 13. Preguntas de diseño abiertas

- ¿El Campamento debe aparecer solo una vez por mundo o varias veces? Propuesta: varias, pero solo uno puede ser hogar activo.
- ¿La llave de sello es un objeto físico o un estado del Cuaderno? Propuesta: objeto físico reutilizable, con recuperación en la entrada.
- ¿Las reliquias se pueden perder al morir? Propuesta: no, salvo que el jugador las deje en un cofre; el sello nunca se pierde.
- ¿Los jefes sueltan su reliquia directamente o solo materiales y planos? Propuesta: ambas cosas, con la garantía puesta en el sello y el plano.
- ¿Cuántas familias más se pueden añadir después de `1.0.0`? Se decidirá con el sistema estable; no antes.

Cada respuesta cerrada se mueve a [05-decisiones.md](05-decisiones.md).
