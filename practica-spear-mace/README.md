# Práctica Spear Mace

Mod de Fabric para practicar spear mace y elytra mace en **Minecraft 26.2** (Fabric Loader 0.20.1+, Fabric API, Java 25). Funciona en singleplayer y LAN; en un servidor dedicado los comandos no hacen nada.

Compila solo en GitHub Actions (workflow "Compilar Práctica Spear Mace"): el .jar queda en los artefactos del run. A mano: `cd practica-spear-mace && ./gradlew build`.

## Qué hace

- **HUD en la action bar:** altura sobre el suelo, velocidad (bloques/s), tiempo en el aire y altura máxima del último vuelo. Muestra ✈ cuando planeas con elytra.
- **Medidor de swaps:** en cada golpe muestra con qué arma pegaste, si cambiaste de slot en el mismo tick (attribute swap) o cuántos ticks antes, la carga del ataque, el daño, la vida y los tótems que le quedan al objetivo, cuántos bloques caíste y tu velocidad si ibas en elytra.
- **Objetivos:** maniquí de 1024 de vida, objetivo con 2 tótems y corredor que te persigue sin hacer daño.
- **Entrenador de elytra:** te sube 60 bloques con el kit de elytra mace, pone 6 blancos brillando en el suelo y al terminar te da golpes, daño promedio y máximo, y velocidad máxima al golpear.

## Comandos

`/practica` muestra la ayuda. Subcomandos: `arena`, `kit spearmace`, `kit elytra`, `objetivo quieto|totem|movil`, `limpiar`, `elytra empezar`, `elytra fin`, `hud`, `registro`, `hambre infinita|normal`, `caida off|on`.
