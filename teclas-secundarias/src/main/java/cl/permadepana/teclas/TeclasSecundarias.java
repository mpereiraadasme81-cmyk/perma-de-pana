package cl.permadepana.teclas;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Guarda las teclas secundarias (nombre de la acción → tecla) y responde quién usa cada tecla. */
public final class TeclasSecundarias implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("Teclas Secundarias");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** Acción (nombre de la KeyMapping, por ejemplo "key.attack") → tecla secundaria. */
	private static final Map<String, InputConstants.Key> SECUNDARIAS = new HashMap<>();
	/** Tecla → acciones que la usan como secundaria. */
	private static final Map<InputConstants.Key, List<String>> POR_TECLA = new HashMap<>();

	@Override
	public void onInitializeClient() {
		cargar();
	}

	private static Path archivo() {
		return FabricLoader.getInstance().getConfigDir().resolve("teclas_secundarias.json");
	}

	public static InputConstants.@Nullable Key secundaria(KeyMapping accion) {
		return SECUNDARIAS.get(accion.getName());
	}

	public static void asignar(KeyMapping accion, InputConstants.Key tecla) {
		if (tecla.equals(InputConstants.UNKNOWN)) {
			SECUNDARIAS.remove(accion.getName());
		} else {
			SECUNDARIAS.put(accion.getName(), tecla);
		}
		reconstruir();
		guardar();
	}

	public static void borrarTodas() {
		SECUNDARIAS.clear();
		reconstruir();
		guardar();
	}

	public static boolean hayAlguna() {
		return !SECUNDARIAS.isEmpty();
	}

	/** Acciones que tienen esta tecla como secundaria. */
	public static List<KeyMapping> accionesCon(InputConstants.Key tecla) {
		List<String> nombres = POR_TECLA.get(tecla);
		if (nombres == null || nombres.isEmpty()) {
			return List.of();
		}
		List<KeyMapping> acciones = new ArrayList<>(nombres.size());
		for (String nombre : nombres) {
			KeyMapping accion = KeyMapping.get(nombre);
			if (accion != null) {
				acciones.add(accion);
			}
		}
		return acciones;
	}

	/** Todas las acciones con tecla secundaria. */
	public static List<KeyMapping> todas() {
		List<KeyMapping> acciones = new ArrayList<>();
		for (String nombre : SECUNDARIAS.keySet()) {
			KeyMapping accion = KeyMapping.get(nombre);
			if (accion != null) {
				acciones.add(accion);
			}
		}
		return acciones;
	}

	/** Si la tecla (del teclado o del mouse) está físicamente apretada ahora. */
	public static boolean apretada(InputConstants.@Nullable Key tecla) {
		if (tecla == null || tecla.equals(InputConstants.UNKNOWN)) {
			return false;
		}
		Window ventana = Minecraft.getInstance().getWindow();
		return switch (tecla.getType()) {
			case KEYSYM -> InputConstants.isKeyDown(ventana, tecla.getValue());
			case MOUSE -> GLFW.glfwGetMouseButton(ventana.handle(), tecla.getValue()) == GLFW.GLFW_PRESS;
			default -> false;
		};
	}

	private static void reconstruir() {
		POR_TECLA.clear();
		SECUNDARIAS.forEach((nombre, tecla) -> POR_TECLA.computeIfAbsent(tecla, k -> new ArrayList<>()).add(nombre));
	}

	private static void cargar() {
		Path ruta = archivo();
		if (!Files.exists(ruta)) {
			return;
		}
		try {
			JsonObject json = GSON.fromJson(Files.readString(ruta, StandardCharsets.UTF_8), JsonObject.class);
			if (json != null) {
				for (String nombre : json.keySet()) {
					try {
						SECUNDARIAS.put(nombre, InputConstants.getKey(json.get(nombre).getAsString()));
					} catch (RuntimeException e) {
						LOGGER.warn("No se pudo leer la tecla secundaria de {}", nombre, e);
					}
				}
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.error("No se pudo leer {}", ruta, e);
		}
		reconstruir();
		LOGGER.info("{} teclas secundarias cargadas", SECUNDARIAS.size());
	}

	private static void guardar() {
		JsonObject json = new JsonObject();
		SECUNDARIAS.entrySet().stream()
			.sorted(Map.Entry.comparingByKey())
			.forEach(e -> json.addProperty(e.getKey(), e.getValue().getName()));
		try {
			Files.createDirectories(archivo().getParent());
			Files.writeString(archivo(), GSON.toJson(json), StandardCharsets.UTF_8);
		} catch (IOException e) {
			LOGGER.error("No se pudo guardar {}", archivo(), e);
		}
	}
}
