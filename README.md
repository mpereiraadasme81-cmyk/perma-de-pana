# Perma De Pana

Mod de Fabric para el servidor Hardcore Perma De Pana. Va instalado en el servidor y en el cliente de cada jugador, junto con Fabric API.

- Minecraft 26.4.1, Fabric Loader 0.20.1 o superior, Java 25
- Compilar: `./gradlew build` (el mod queda en `build/libs/`)
- Pruebas del servidor: `./gradlew runGameTest`
- Prueba con un cliente real y capturas: `./gradlew runClientGameTest`

## Etapas programadas

**Calma (días 0 a 4).** Hardcore vanilla, sin cambios.

**Hambre (día 5 en adelante).**

- El hambre baja 25 % más rápido.
- Los mobs hostiles tienen ×1,15 de vida y hacen ×1,1 de daño a los jugadores.
- 35 % de los zombis y husks que aparecen de forma natural traen de 2 a 4 más.
- Famélico: zombi rápido que roba de 1 a 3 comidas por golpe y las suelta al morir. Acompaña al 8 % de los zombis y husks del overworld.
- Ración: pan + papa cocida + carne cocida. Quita 8 de hambre y la hace bajar a la mitad de velocidad por 10 minutos. No se puede fabricar antes del día 5.
- Cada comida que suelta un mob tiene 50 % de probabilidad de venir con una más.
- Luna de sangre: una de cada 5 noches del juego. Doble límite de mobs hostiles, doble botín y experiencia, y nadie puede dormir.
- Tregua: el día siguiente a una muerte, 30 minutos sin apariciones de mobs hostiles. Nunca coincide con una luna de sangre.

## Comandos

| Comando | Quién | Qué hace |
| --- | --- | --- |
| `/perma estado` | todos | Muestra el día, la etapa y el próximo evento |
| `/perma iniciar` | admin | Empieza el día 0 |
| `/perma dia <0-30>` | admin | Salta a un día |
| `/perma evento luna`, `tregua` o `terminar` | admin | Controla los eventos |
| `/perma recargar` | admin | Vuelve a leer la configuración |

## Configuración

Los números están en `config/perma_de_pana.json`, que se crea al iniciar el servidor. Con `diasReales` en `true` cada día dura 24 horas reales desde `/perma iniciar`; en `false`, un día del juego.
