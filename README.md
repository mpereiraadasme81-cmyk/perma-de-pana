# Perma De Pana

Mod de Fabric para el servidor Hardcore Perma De Pana. Va en el servidor y en el cliente de cada jugador, junto con Fabric API.

- Minecraft 26.4.1, Fabric Loader 0.20.1 o superior, Java 25
- Compilar: `./gradlew build` (el mod queda en `build/libs/`)
- Prueba con un cliente real y capturas: `./gradlew runClientGameTest`

## Spawn: Yggdrasil

`execute positioned X Y Z run function perma_de_pana:spawn` levanta el spawn con el centro en esas coordenadas y deja ahí el punto de aparición. Y es la altura de los pies de quien pisa el suelo. Reemplaza el terreno en unos 45 bloques a la redonda, así que conviene un lugar plano y usarlo antes de que entren jugadores.

Las piezas se generan con `python3 herramientas/yggdrasil.py src/main/resources/data/perma_de_pana/structure bloques.txt`, donde `bloques.txt` es la lista de ids de bloques del juego.

## Cambios base

- **Muertes:** todos ven un valknut, el símbolo nórdico de los caídos, con el nombre del jugador y la causa de muerte debajo, en letras con forma de runas.
- **Tótems:** cuando un jugador usa un tótem, el chat anuncia quién fue, las coordenadas y la dimensión.
- **Tormenta:** cada muerte suma 1 hora de Hræsvelgr, una tormenta eléctrica con el nombre del gigante águila que crea el viento. Dormir pasa la noche, pero no quita la tormenta. El tiempo corre mientras el servidor está activo y se conserva al reiniciar. Un texto sobre la hotbar muestra cuánto queda.
- **Aldeanos:** no tradean; al hacerles clic niegan con la cabeza. El comerciante errante sigue vendiendo.

## Nidavellir

Dimensión subterránea aparte: cavernas enormes sobre un mar de lava, con minerales en las paredes y ruinas de salones enanos.

**Cómo se entra.** Los jugadores construyen un portal en el mundo normal: un marco de ladrillos de pizarra profunda con un hueco de 2×3 como mínimo (21×21 como máximo) y se usa un lingote de oro sobre el marco. El lingote se gasta. Al llegar se crea un portal de regreso. Solo une el mundo normal con Nidavellir, y se apaga si se rompe el marco.

**Qué hay.**

- Minerales comunes, geodas de amatista, piedra luminosa y manantiales de lava. Los ítems nuevos aún no existen.
- Un pueblo enano, único y cerca del centro de la dimensión (coordenadas 0, 0). Tiene muralla con tres puertas y caminos que bajan a las cavernas, plaza con la estatua de un rey enano, gran salón, forja, taberna, almacén, nueve casas de dos pisos (de cocineros, mineros y estudiosos), huerto de hongos y una mina. Viven ahí 2 herreros y 12 mineros, y dentro no aparecen monstruos. Se encuentra con `/locate structure perma_de_pana:pueblo_enano`.
- Salones enanos en ruinas, cada uno con una forja, dos cofres y un enano herrero que no se aleja.
- Enanos mineros repartidos por las cavernas y elfos oscuros en los lugares sin luz.
- Las camas no sirven para dormir ni para fijar el punto de reaparición.

Para ir directo en modo creativo: `/execute in perma_de_pana:nidavellir run tp @s ~ 80 ~`. Para buscar un salón: `/locate structure perma_de_pana:salon_enano`.

Los habitantes también se generan con sus huevos o con `/summon perma_de_pana:<nombre>`.

- **Enano herrero** (`enano_herrero`): no ataca. Es el único que trabaja la netherita. Con la mano vacía ofrece fundir un lingote (4 fragmentos y 4 lingotes de oro). Con el equipo de diamante o la plantilla en la mano abre su forja, donde se mejora a netherita y se conservan los encantamientos. La receta del lingote y la mejora en mesas de herrería normales están desactivadas.
- **Enano minero** (`enano_minero`): no ataca. Intercambia minerales y repone sus ofertas cada día de juego.
- Si golpean a un enano, los que estén a 16 bloques también se defienden, durante unos 30 segundos.
- **Elfo oscuro guerrero** (`elfo_guerrero`): hostil, pelea cuerpo a cuerpo.
- **Elfo oscuro hechicero** (`elfo_hechicero`): hostil, lanza orbes a distancia. No rompen bloques.

Las texturas y los modelos se generan con `python3 herramientas/npcs/gen.py`.
