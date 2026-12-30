package cl.permadepana.valhalla;

import cl.permadepana.PermaDePana;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Quiénes están en Valhalla y desde cuándo pueden volver a retar al guerrero de Odín. Se guarda con el mundo. */
public class Muertos extends SavedData {
	/** 30 minutos. */
	public static final int ESPERA = 30 * 60 * 20;

	private static final Codec<Muertos> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.LONG).fieldOf("muertos").forGetter(m -> m.retoDesde),
		Codec.BOOL.fieldOf("construido").forGetter(m -> m.construido)
	).apply(i, Muertos::new));
	private static final SavedDataType<Muertos> TYPE = new SavedDataType<>(
		PermaDePana.id("valhalla"), () -> new Muertos(Map.of(), false), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE
	);

	private final Map<UUID, Long> retoDesde;
	private boolean construido;

	private Muertos(Map<UUID, Long> retoDesde, boolean construido) {
		this.retoDesde = new HashMap<>(retoDesde);
		this.construido = construido;
	}

	public static Muertos de(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public boolean contiene(UUID jugador) {
		return this.retoDesde.containsKey(jugador);
	}

	void agregar(UUID jugador) {
		this.retoDesde.putIfAbsent(jugador, 0L);
		this.setDirty();
	}

	void quitar(UUID jugador) {
		this.retoDesde.remove(jugador);
		this.setDirty();
	}

	void castigar(UUID jugador, long ahora) {
		this.retoDesde.put(jugador, ahora + ESPERA);
		this.setDirty();
	}

	/** Ticks que faltan para poder retar al guerrero. */
	public long espera(UUID jugador, long ahora) {
		return Math.max(0L, this.retoDesde.getOrDefault(jugador, 0L) - ahora);
	}

	boolean construido() {
		return this.construido;
	}

	void marcarConstruido() {
		this.construido = true;
		this.setDirty();
	}
}
