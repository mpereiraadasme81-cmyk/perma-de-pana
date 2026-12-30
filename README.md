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

## Valhalla

Quien muere no queda como espectador: aparece en Valhalla, una dimensión propia, en modo aventura y con equipo de hierro. Sus cosas quedan donde murió.

- **Salón:** sin daño, una gran nave de oro y cuarzo con trono, tesoros y un banquete que se repone cada minuto.
- **Arena:** los muertos pelean entre ellos. Quien cae reaparece en el salón, sin anuncio de muerte ni tormenta.
- **Volver a la vida:** la campana frente al trono reta al guerrero de Odín, a solas y en una arena aparte. Quien lo vence vuelve al mundo en supervivencia. Quien pierde, o se desconecta a mitad del duelo, espera 30 minutos para reintentar.
- El equipo de Valhalla no sale de ahí, y la tormenta no llega.
