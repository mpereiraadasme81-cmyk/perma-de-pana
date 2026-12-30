package cl.permadepana;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.saveddata.WeatherData;

/** Tormenta eléctrica que empieza con cada muerte. Se guarda con el mundo, así que sobrevive a un reinicio. */
public class Tormenta extends SavedData {
	public static final int TICKS_POR_MUERTE = 60 * 60 * 20;

	private static final Codec<Tormenta> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.INT.fieldOf("restante").forGetter(t -> t.restante),
		// La 0.3.0 no guardaba el total.
		Codec.INT.optionalFieldOf("total").forGetter(t -> Optional.of(t.total))
	).apply(i, (restante, total) -> new Tormenta(restante, total.orElse(restante))));
	private static final SavedDataType<Tormenta> TYPE = new SavedDataType<>(
		PermaDePana.id("tormenta"), () -> new Tormenta(0, 0), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE
	);

	private final ServerBossEvent barra = new ServerBossEvent(
		UUID.randomUUID(), Component.empty(), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS
	);
	private int restante;
	/** Duración acumulada desde que empezó la tormenta; es la barra llena. */
	private int total;

	private Tormenta(int restante, int total) {
		this.restante = restante;
		this.total = total;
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
		this.total = this.restante == 0 ? TICKS_POR_MUERTE : this.total + TICKS_POR_MUERTE;
		this.fijarRestante(this.restante + TICKS_POR_MUERTE);
	}

	private void tick(MinecraftServer server) {
		if (this.restante <= 0) {
			return;
		}

		this.fijarRestante(this.restante - 1);
		if (this.restante == 0) {
			this.barra.removeAllPlayers();
			server.overworld().resetWeatherCycle();
			return;
		}

		this.actualizarBarra(server.getPlayerList().getPlayers());

		// Se repone en cada tick, antes de que avance el clima: así ni dormir ni /weather la quitan.
		WeatherData clima = server.getWeatherData();
		clima.setClearWeatherTime(0);
		clima.setRaining(true);
		clima.setRainTime(this.restante + 1);
		clima.setThundering(true);
		clima.setThunderTime(this.restante + 1);
	}

	private void actualizarBarra(List<ServerPlayer> conectados) {
		for (ServerPlayer jugador : List.copyOf(this.barra.getPlayers())) {
			if (!conectados.contains(jugador)) {
				this.barra.removePlayer(jugador);
			}
		}

		int segundos = (this.restante + 19) / 20;
		this.barra.setName(Component.literal("Tormenta: %d:%02d:%02d".formatted(segundos / 3600, segundos / 60 % 60, segundos % 60)));
		this.barra.setProgress(Math.clamp(segundos * 20.0F / this.total, 0.0F, 1.0F));
		conectados.forEach(this.barra::addPlayer);
	}
}
