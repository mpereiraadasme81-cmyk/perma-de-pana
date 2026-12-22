package cl.permadepana;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Valores ajustables sin recompilar, en config/perma_de_pana.json. Solo cuentan los del servidor. */
public class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Config actual = new Config();

	/** true: cada día dura 24 horas reales. false: cada día es un día del juego (20 minutos). */
	public boolean diasReales = true;

	// Etapa 2, Hambre (día 5 en adelante)
	public double vidaMobs = 1.15;
	public double danoMobs = 1.10;
	public double velocidadHambre = 1.25;
	public double probabilidadHorda = 0.35;
	public int hordaMinima = 2;
	public int hordaMaxima = 4;
	public double probabilidadFamelico = 0.08;
	public double probabilidadComidaExtra = 0.5;

	/** Con la Ración activa, el hambre se multiplica por este valor. */
	public double hambreConRacion = 0.5;

	// Eventos
	public int lunaDeSangreCadaNoches = 5;
	public double mobsLunaDeSangre = 2.0;
	public int minutosTregua = 30;
	public int minutosAviso = 10;

	public static Config get() {
		return actual;
	}

	public static void cargar() {
		Path archivo = FabricLoader.getInstance().getConfigDir().resolve(PermaDePana.MOD_ID + ".json");
		Config leida = new Config();
		if (Files.exists(archivo)) {
			try {
				Config desdeArchivo = GSON.fromJson(Files.readString(archivo), Config.class);
				if (desdeArchivo != null) {
					leida = desdeArchivo;
				}
			} catch (IOException | JsonParseException e) {
				// No se sobrescribe el archivo, para no perder lo que haya escrito el administrador.
				PermaDePana.LOGGER.error("No se pudo leer {}; se usan los valores por defecto", archivo, e);
				actual = leida;
				return;
			}
		}

		leida.lunaDeSangreCadaNoches = Math.max(1, leida.lunaDeSangreCadaNoches);
		leida.hordaMinima = Math.max(0, leida.hordaMinima);
		leida.hordaMaxima = Math.max(leida.hordaMinima, leida.hordaMaxima);
		actual = leida;
		try {
			Files.createDirectories(archivo.getParent());
			Files.writeString(archivo, GSON.toJson(leida));
		} catch (IOException e) {
			PermaDePana.LOGGER.error("No se pudo guardar {}", archivo, e);
		}
	}
}
