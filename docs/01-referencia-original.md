# Referencia: Chocolate Quest en 1.7.10

Este documento resume qué era el mod original y qué lecciones nos llevamos. No es una copia de su contenido ni una guía de instalación. Las fuentes son comunitarias en su mayoría; los datos concretos pueden variar entre versiones.

## Identidad y cronología

- **Nombre actual:** Chocolate Quest.
- **Nombre anterior:** Better Dungeons, hasta las primeras versiones de 1.7.x.
- **Autor:** Chocolatin.
- **Plataforma original:** Minecraft Forge, principalmente 1.7.10.
- **Publicación en CurseForge:** la página del proyecto se llama *Better Dungeons*. La versión `1.0` para 1.7.10 es del 12 de febrero de 2015. Hay una beta `1.1` posterior, del 31 de agosto de 2015.
- **Licencia en CurseForge:** *All Rights Reserved*.
- **Relación con el chocolate:** ninguna. El nombre viene del autor; el mod no trata sobre chocolate ni comida.
- **Legado:** fue muy popular y apareció en modpacks de la época, como Hexxit y Yogbox. Más tarde hubo un remake comunitario para 1.12.2 llamado Chocolate Quest Repoured.

**No confundir** con *Chocolate Craft*, el mod de MCSuperBoss centrado en chocolate, herramientas, armaduras y dimensiones. Ese no es nuestra referencia principal.

## Qué ofrecía

### Estructuras y dungeons

El mod añadía estructuras grandes repartidas por el mundo, construidas con materiales de Minecraft y adaptadas al entorno. Entre las que se citan en la documentación comunitaria están:

- Castillos y fortalezas.
- Barcos piratas.
- Castillos de nieve.
- Ciudades del Nether.
- Aldeas o zonas con NPC.
- Fortalezas subterráneas.
- Dungeons creadas por jugadores.

No todas estaban en todas las versiones. La lista sirve para entender la variedad, no como inventario cerrado.

Las estructuras tenían cofres con botín, mobs hostiles, a veces NPC y, en las más grandes, un jefe. La distribución se podía ajustar. El changelog de la beta `1.1c` menciona un nuevo constructor de dungeons para reducir lag, una nueva fortaleza y un cambio en la distribución.

### Mobs y jefes

Los mobs no eran solo variantes de los vanilla. Había enemigos con equipo, roles y comportamiento más elaborado. El changelog de las betas `1.1a` a `1.1d` menciona mejoras como:

- Mobs que oyen sonidos, abren puertas, saltan del lava o se paniquean si les atacan desde lejos.
- Arqueros con mejor puntería.
- Mobs que pueden usar pociones o equipo.
- Facciones y grupos que luchan entre sí o cooperan.

Los jefes tenían identidad propia. La wiki menciona, entre otros, al **Bull**, la **Spider Boss**, el **Slime Boss**, el **Necromancer**, el **Liche**, el **Walker King** y el **King Pirate**. Algunos tenían ataques especiales, invocaciones, escudos o cambios de tamaño. Su vida era alta para la época: hay cifras de 450 a más de 1000 puntos en varias fuentes.

### Objetos y reliquias

El mod tenía objetos pensados para recorrer dungeons:

- **Hookshot / gancho:** se lanza y sirve para desplazarse o alcanzar zonas.
- **Cloud Boots:** botas relacionadas con saltar o planear.
- **Armaduras pesadas y temáticas:** pesada, tortuga, araña, toro, mago.
- **Armas elementales:** fuego, rayo, luz, oscuridad, magia, naturaleza.
- **Bastones y magia:** hechizos con maná, coste y enfriamiento.
- **Armas de fuego:** pistolas, mosquetes, escopetas y munición en las betas.
- **Utensilios de utilidad:** piedra de teletransporte, cristal de minería, botellas para guardar NPC.

En la versión 1.7.10 más conocida **no había recetas de fabricación** para la mayoría de objetos. Se obtenían sobre todo de cuatro formas: comerciando con NPC, venciendo ciertos mobs, abriendo cofres o usando comandos. Algunas versiones anteriores sí tenían recetas.

### NPC y comercio

Los NPC podían tener diálogos, equipo, inventario, tareas y comercio. Se podían encontrar en zonas concretas y servían como forma de conseguir objetos. El sistema llegó a ser bastante complejo, con acciones configurables y diálogos avanzados.

### Generación, configuración y dungeons propias

- La generación se podía configurar: separación entre dungeons, si aparecían en mundos planos, distancia para despawnear mobs y otros ajustes.
- Los spawners de las dungeons eran de un solo uso y no se activaban en creativo. Así, quien construía una dungeon podía probarla sin que los mobs se lanzaran encima.
- Había un bloque exportador para convertir una construcción en una dungeon del mod.
- Las dungeons exportadas se podían compartir e instalar como archivos de configuración.
- Las plantillas y definiciones vivían en una carpeta de configuración del mod, no dentro del código.

## Problemas que conviene no repetir

- **Mobs por todas partes.** Un pasillo con diez enemigos a la vez cansa más que divierte.
- **Jefes con demasiada vida.** Una pelea larga no es difícil si se repite el mismo ataque.
- **Botín que depende de la suerte.** Sin recetas, la única forma de conseguir un objeto podía ser una tirada baja o un comerciante concreto.
- **Recorridos sin pistas.** Laberintos enormes sin señalización ni atajos hacen que volver sea un castigo.
- **Dependencia de archivos frágiles.** Un error en una definición podía fallar en silencio o hacer crashear el mundo.
- **Generación costosa.** El propio changelog menciona un constructor nuevo para reducir lag. El rendimiento era un problema real.
- **Compatibilidad frágil.** En 1.7.10 era común mezclar código con otros mods; nosotros preferimos etiquetas y datos.
- **Contenido disperso.** Armas de fuego, magia, facciones, NPC, jefes, armaduras y dungeons en un solo mod hacen difícil mantener la calidad.

## Qué tomamos y qué cambiamos

| Idea del original | Qué tomamos | Cómo la adaptamos |
| --- | --- | --- |
| Estructuras grandes con tema | Sí | Seis familias más un campamento, cada una con nivel, bioma y jefe propio |
| Mobs armados y con roles | Sí | Dos o tres roles por familia, con oleadas limitadas y ataques legibles |
| Jefes con personalidad | Sí | Dos o tres fases como máximo, ataques avisados y ventana de castigo |
| Objetos de exploración | Sí | Reliquias propias: gancho, botas, armadura pesada y armas elementales |
| Comercio con NPC | Sí, más adelante | Campamento con suministros y mesa de planos, sin diálogos ramificados al principio |
| Sin recetas y botín por suerte | No | Sello garantizado, planos y fabricación en el campamento; el botín directo se mantiene |
| Dungeons de jugadores | Sí | Paquetes de datos con validación y guía |
| Configuración de generación | Sí | Configuración del mod más etiquetas de bioma y estructura |
| Spawners de un solo uso | Sí | Spawners por oleadas con presupuesto y estado guardado |
| Armas de fuego | No por ahora | Fuera de alcance; módulo opcional solo tras cerrar el núcleo |
| Magia compleja con maná y hechizos | No al principio | Armas elementales sencillas; sin sistema de hechizos hasta nueva decisión |
| Facciones complejas | No | Enemigos de una misma familia coordinados de forma simple |
| Nombres y recursos originales | No | Nombres, modelos, texturas, sonidos y código propios |

## Lecciones para nuestro diseño

1. **La variedad de lugares es el corazón.** La gente recuerda el barco pirata o el castillo de nieve, no la estadística de daño de un mob.
2. **El jefe representa a su familia.** Su aspecto, su arena y su recompensa deben hablar del mismo tema.
3. **Los objetos de exploración cambian el recorrido.** Un gancho no es solo un arma: cambia cómo se lee una pared o un hueco.
4. **La configuración importa.** Un mod de estructuras debe poder convivir con otros mods y con mundos ya creados.
5. **La creación de dungeons da vida al mod.** Permitir que otros construyan es bueno, pero necesita validación y documentación.
6. **El equilibrio envejece rápido.** Es mejor empezar con números modestos y probarlos que copiar cifras de 2015.

## Política de contenido

El proyecto original figura como *All Rights Reserved*. Por eso:

- No se copia código, aunque sea visible en repositorios antiguos.
- No se copian texturas, modelos, sonidos, música, traducciones ni plantillas.
- No se usan sus nombres propios para jefes u objetos nuevos. "Bull", "Shelob", "Hookshot" o "Cloud Boots" se quedan fuera como nombres.
- Las mecánicas generales no son propiedad de nadie: un gancho, botas que amortiguan una caída o una armadura pesada son ideas de juego. La expresión concreta sí debe ser propia.
- Las ideas de diseño se estudian y se reescriben con nuestro propio sistema de niveles, sellos y campamento.

## Fuentes consultadas

Consultadas el 2026-12-28. Las páginas comunitarias pueden cambiar o contener errores.

- CurseForge, *Better Dungeons*: https://www.curseforge.com/minecraft/mc-mods/better-dungeons
- Fandom, *Chocolate Quest FAQ*: https://chocolatequest.fandom.com/wiki/Chocolate_Quest_FAQ
- Fandom, *Changelog*: https://chocolatequest.fandom.com/wiki/Changelog
- Fandom, *Chocolatin*: https://chocolatequest.fandom.com/wiki/Chocolatin
- Fandom, *The Chocolate Quest Wiki* (índice de jefes): https://chocolatequest.fandom.com/wiki/The_Chocolate_Quest_Wiki
- Fandom, *Bull*, *Spider Boss*, *Slime Boss*: páginas de la misma wiki.
- Minecraft Japan Wiki, *Better Dungeons*: https://minecraftjapan.miraheze.org/wiki/MOD%E8%A7%A3%E8%AA%AC/Better_Dungeons
- Minecraft XL, *Chocolate Quest Mod for Minecraft 1.7.10*: https://www.minecraftxl.com/chocolate-quest-mod (fuente secundaria, usada solo para ejemplos de estructuras y jefes).
- Fandom, *Chocolate Craft* no se usa como referencia; se menciona solo para evitar la confusión de nombres.
