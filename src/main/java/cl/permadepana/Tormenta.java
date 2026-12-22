package cl.permadepana;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.saveddata.WeatherData;

/** Tormenta eléctrica que empieza con cada muerte. Se guarda con el mundo, así que sobrevive a un reinicio. */
public class Tormenta extends SavedData {
	public static final int TICKS_POR_MUERTE = 60 * 60 * 20;

	private static final Codec<Tormenta> CODEC = Codec.INT.fieldOf("restante").xmap(Tormenta::new, t -> t.restante).codec();
	private static final SavedDataType<Tormenta> TYPE = new SavedDataType<>(
		PermaDePana.id("tormenta"), () -> new Tormenta(0), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE
	);

	private int restante;

	private Tormenta(int restante) {
		this.restante = restante;
	}

	public static Tormenta de(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	static void registrar() {
		ServerTickEvents.START_SERVER_TICK.register(server -> de(server).tick(server));
	}

	public int restante() {
		return this.restante;
	}

	public void fijarRestante(int ticks) {
		this.restante = ticks;
		this.setDirty();
	}

	public void sumarMuerte() {
		this.fijarRestante(this.restante + TICKS_POR_MUERTE);
	}

	private void tick(MinecraftServer server) {
		if (this.restante <= 0) {
			return;
		}

		this.fijarRestante(this.restante - 1);
		if (this.restante == 0) {
			server.overworld().resetWeatherCycle();
			return;
		}

		// Se repone en cada tick, antes de que avance el clima: así ni dormir ni /weather la quitan.
		WeatherData clima = server.getWeatherData();
		clima.setClearWeatherTime(0);
		clima.setRaining(true);
		clima.setRainTime(this.restante + 1);
		clima.setThundering(true);
		clima.setThunderTime(this.restante + 1);
	}
}
