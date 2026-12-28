# Visión del proyecto

## En una frase

DubaiChocolate-Craft es un remake independiente de las dungeons de **Chocolate Quest** para Minecraft 1.21.1 con NeoForge: conserva la emoción de encontrar una fortaleza, un barco pirata o una ciudad del Nether y entrar a explorarla, pero con combate más legible, botín menos dependiente de la suerte y un sistema de expediciones que da sentido a cada incursión.

## El problema que queremos resolver

Minecraft moderno tiene estructuras, pero muchas se recorren una vez y se olvidan. Las dungeons de Chocolate Quest destacaban por varias razones:

- Se veían como lugares construidos, no como plantillas repetidas sin intención.
- Cada una tenía un tema y un jefe que la representaba.
- Los mobs estaban armados y organizados, no eran solo sacos de vida.
- Había objetos que solo se conseguían explorando y que cambiaban la forma de jugar.
- El mundo seguía siendo reconocible: las estructuras encajaban con su bioma.

También tenían problemas propios de su época:

- Exceso de mobs y jefes con mucha vida.
- Botín importante que dependía de tiradas poco generosas.
- Recorridos largos sin suficientes descansos ni pistas.
- Dependencia de la configuración y de archivos externos para crear dungeons.
- Limitaciones técnicas de 1.7.10 y de Forge.

Nuestro remake ataca esas dos caras: recuperar lo bueno y corregir lo que envejeció mal.

## Para quién es

- Personas que jugaron Chocolate Quest o Better Dungeons y quieren volver a sentir esa exploración.
- Personas que nunca lo jugaron y buscan dungeons con más intención que las estructuras vanilla.
- Grupos pequeños de una a cuatro personas que quieren una expedición cooperativa sin necesidad de un servidor dedicado enorme.
- Creadores de modpacks que quieren activar, desactivar o ajustar familias de dungeon sin pelear con el código.

No es un mod competitivo de PvP, ni un mod tecnológico, ni un mod de comida de chocolate.

## Pilares de diseño

### 1. La dungeon es un lugar, no un pasillo

Cada familia tiene una silueta reconocible, un tema visual, un jefe y una razón para existir. La entrada se ve desde lejos. El recorrido tiene decisiones: ruta principal, salas opcionales, atajos y secretos. La salida no obliga a deshacer todo el camino.

### 2. Explorar, prepararse y volver

El bucle es: descubrir, preparar, entrar, superar, cobrar y planificar la siguiente expedición. El campamento es el punto de retorno. Las reliquias no son solo premios: abren nuevas formas de recorrer una dungeon.

### 3. Combate legible antes que combate masivo

Preferimos pocos enemigos con roles claros y ataques que se pueden leer. Las oleadas tienen un límite. Los jefes tienen fases, avisos y ventanas para devolver el golpe. La dificultad viene de entender la pelea, no de aguantar diez minutos golpeando una barra de vida enorme.

### 4. La suerte ayuda, pero no bloquea

El jefe garantiza un **Sello de Cacao** la primera vez que cada jugador lo vence. Con sellos, materiales y planos del campamento se desbloquean reliquias. El botín directo sigue existiendo y puede adelantar el proceso, pero ninguna reliquia depende de repetir la misma dungeon cincuenta veces.

### 5. El mundo sigue siendo de todos

La generación respeta biomas, dimensiones, separación y configuración. Las estructuras se integran en el terreno. El mod no reemplaza mobs vanilla de forma global ni necesita mezclarse con el código de otros mods salvo que sea imprescindible. Todo lo que se pueda ajustar por etiquetas o datos, se ajusta por etiquetas o datos.

### 6. El seguimiento es parte del trabajo

Un cambio no está terminado hasta que el roadmap, el changelog y el estado de la sesión lo reflejan. Esto evita proyectos que crecen en la cabeza pero no en un plan comprobable.

## Identidad propia

El nombre del repositorio es **DubaiChocolate-Craft**. El mod original no tenía nada que ver con el chocolate; nosotros usamos el cacao como símbolo de progreso y de identidad, no como tema de comida.

- **Sellos de Cacao:** prueba de haber vencido al jefe de una familia. Se usan en el campamento.
- **Cuaderno de Expedición:** registro de dungeons descubiertas, niveles, jefes y sellos.
- **Campamento de Expedición:** refugio, comercio y mesa de planos. Es el "hogar" del explorador.
- **Ruta del Cacao:** representación visual del progreso por niveles en el cuaderno.

El tono visual y sonoro será propio: construcciones con materiales de Minecraft, pero con detalles, colores y sonidos nuevos que no copian los del mod original.

## Qué conservamos, adaptamos y dejamos fuera

| Aspecto | Chocolate Quest (1.7.10) | Nuestro enfoque |
| --- | --- | --- |
| Estructuras | Castillos, barcos, ciudades del Nether, fortalezas y más | Familias con tema, nivel y bioma claro |
| Mobs | Muchos mobs armados y facciones | Roles legibles y oleadas con presupuesto |
| Jefes | Jefes con ataques propios y mucha vida | Dos o tres fases, ataques avisados y ventana de castigo |
| Botín | Cofres, jefes y comerciantes; sin recetas en la versión 1.7.10 | Cofres, jefes, sello garantizado, planos y campamento |
| Reliquias | Gancho, botas, armaduras y armas elementales | Mecánicas equivalentes rediseñadas y con nombres propios |
| Creación de dungeons | Exportador y archivos de configuración | Paquetes de datos con validación y guía (Fase 6) |
| Configuración | Separación, distancia y archivos de dungeon | Configuración y etiquetas de bioma desde el inicio |
| Armas de fuego | Presentes en el original | Fuera del alcance inicial; módulo opcional solo si se justifica |

El detalle está en [01-referencia-original.md](01-referencia-original.md) y [02-diseno-dungeons.md](02-diseno-dungeons.md).

## Principios para resolver dudas

Cuando dos ideas chocan, decidimos en este orden:

1. **¿Hace que la expedición sea más divertida y comprensible?**
2. **¿Respeta el mundo, el rendimiento y el trabajo de otros mods?**
3. **¿Se puede probar y ajustar sin rehacer todo?**
4. **¿Cabe en la versión actual?** Si no, va a una idea futura.
5. **¿Es contenido propio?** Si no, se descarta.

## Límites

- Minecraft 1.21.1 y NeoForge. Nada de soportar otros cargadores o versiones por ahora.
- Sin contenido, código, nombres, texturas, modelos, sonidos ni plantillas copiadas del original.
- Sin armas de fuego, dimensiones propias ni motor de misiones en la primera versión estable.
- Sin mundo infinito de dungeons una al lado de otra: la separación y la configuración son parte del diseño.
- Sin descargas ni publicación hasta que exista una versión probada y una licencia clara.

## Criterios de éxito para `1.0.0`

No son métricas de marketing. Son condiciones que podemos comprobar:

- Existen seis familias de dungeon más el campamento, y cada familia se puede completar de principio a fin.
- Cada jefe se puede vencer en solitario con equipo razonable y su arena no deja al jugador atrapado.
- El sistema de sellos, planos y reliquias funciona sin depender de una tirada afortunada.
- Las definiciones de expedición se pueden ajustar por datos y el juego avisa de errores con claridad.
- Un mundo nuevo y uno existente cargan sin errores; retirar el mod no corrompe el mundo.
- El multijugador comparte el estado de la dungeon y no duplica jefes ni recompensas.
- La documentación de jugador explica instalación, configuración y problemas conocidos.
- No hay recursos del mod original.
- El roadmap, el changelog y el estado están al día.

## Preguntas abiertas

- ¿Se queda "DubaiChocolate-Craft" como nombre final? Es el nombre de trabajo.
- ¿Qué licencia tendrá el proyecto y los recursos?
- ¿El gancho y las botas se parecen demasiado a los del original o ya son mecánicas propias suficientes?
- ¿La Ruta del Cacao se muestra solo en el cuaderno o también como logros del juego?

Estas preguntas se cerrarán en [05-decisiones.md](05-decisiones.md) cuando llegue su momento. Ninguna bloquea la Fase 1.
