# Perma De Pana

Mod de Fabric para el servidor Hardcore Perma De Pana. Va en el servidor y en el cliente de cada jugador, junto con Fabric API.

- Minecraft 26.4.1, Fabric Loader 0.20.1 o superior, Java 25
- Compilar: `./gradlew build` (el mod queda en `build/libs/`)
- Prueba con un cliente real y capturas: `./gradlew runClientGameTest`

## Cambios base

- **Muertes:** todos ven un valknut, el símbolo nórdico de los caídos, con el nombre del jugador y la causa de muerte debajo, en letras con forma de runas.
- **Tótems:** cuando un jugador usa un tótem, el chat anuncia quién fue, las coordenadas y la dimensión.
- **Tormenta:** cada muerte suma 1 hora de Hræsvelgr, una tormenta eléctrica con el nombre del gigante águila que crea el viento. Dormir pasa la noche, pero no quita la tormenta. El tiempo corre mientras el servidor está activo y se conserva al reiniciar. Un texto sobre la hotbar muestra cuánto queda.
- **Aldeanos:** no tradean; al hacerles clic niegan con la cabeza. El comerciante errante sigue vendiendo.

## Nidavellir

La dimensión todavía no existe; por ahora están sus habitantes, que se generan con sus huevos (modo creativo) o con `/summon perma_de_pana:<nombre>`.

- **Enano herrero** (`enano_herrero`): no ataca. Es el único que trabaja la netherita. Con la mano vacía ofrece fundir un lingote (4 fragmentos y 4 lingotes de oro). Con el equipo de diamante o la plantilla en la mano abre su forja, donde se mejora a netherita y se conservan los encantamientos. La receta del lingote y la mejora en mesas de herrería normales están desactivadas.
- **Enano minero** (`enano_minero`): no ataca. Intercambia minerales y repone sus ofertas cada día de juego.
- Si golpean a un enano, los que estén a 16 bloques también se defienden, durante unos 30 segundos.
- **Elfo oscuro guerrero** (`elfo_guerrero`): hostil, pelea cuerpo a cuerpo.
- **Elfo oscuro hechicero** (`elfo_hechicero`): hostil, lanza orbes a distancia. No rompen bloques.

Las texturas y los modelos se generan con `python3 herramientas/npcs/gen.py`.
