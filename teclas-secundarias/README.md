# Teclas Secundarias

Mod de Fabric solo para el cliente (**Minecraft 26.2**, Fabric Loader 0.20.1+, Java 25). Permite asignarle una segunda tecla, o un botón del mouse, a cada acción del juego. No necesita Fabric API.

- **Dónde se configura:** Opciones → Controles → **Teclas secundarias...**. Haz clic en el botón de una acción y aprieta la tecla o el botón del mouse que quieres usar. Con Escape o con ✕ la acción queda sin segunda tecla.
- **Cómo funciona:** la segunda tecla hace exactamente lo mismo que la principal: mantener apretado, clics, slots de la hotbar y teclas dentro del inventario. Si una tecla ya la usa otra acción, aparece en amarillo y el tooltip te dice cuál.
- **Configuración:** se guarda en `config/teclas_secundarias.json`.

Compilar: `./gradlew build`. Prueba con un cliente real: `./gradlew runClientGameTest` (asigna teclas, las usa en un mundo y saca capturas).
