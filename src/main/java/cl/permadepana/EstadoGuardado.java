package cl.permadepana;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Lo que debe sobrevivir a un reinicio del servidor. */
public class EstadoGuardado extends SavedData {
	public static final long SIN_VALOR = -1;

	private static final Codec<EstadoGuardado> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.BOOL.optionalFieldOf("iniciado", false).forGetter(e -> e.iniciado),
		Codec.LONG.optionalFieldOf("inicio_ms", 0L).forGetter(e -> e.inicioMs),
		Codec.LONG.optionalFieldOf("inicio_reloj", 0L).forGetter(e -> e.inicioReloj),
		Codec.INT.optionalFieldOf("ultimo_dia", -1).forGetter(e -> e.ultimoDia),
		Codec.LONG.optionalFieldOf("luna_forzada", SIN_VALOR).forGetter(e -> e.lunaForzada),
		Codec.LONG.optionalFieldOf("luna_avisada", SIN_VALOR).forGetter(e -> e.lunaAvisada),
		Codec.INT.optionalFieldOf("tregua_desde_dia", -1).forGetter(e -> e.treguaDesdeDia),
		Codec.INT.optionalFieldOf("tregua_espera", 0).forGetter(e -> e.treguaEspera),
		Codec.INT.optionalFieldOf("tregua_restante", 0).forGetter(e -> e.treguaRestante)
	).apply(i, EstadoGuardado::new));

	private static final SavedDataType<EstadoGuardado> TYPE = new SavedDataType<>(
		PermaDePana.id("estado"), EstadoGuardado::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE
	);

	public boolean iniciado;
	public long inicioMs;
	public long inicioReloj;
	/** Último día anunciado, para no repetir el anuncio al reiniciar. */
	public int ultimoDia = -1;
	/** Noche (día del juego) con luna de sangre pedida por comando. */
	public long lunaForzada = SIN_VALOR;
	/** Noche cuyo aviso ya se envió. */
	public long lunaAvisada = SIN_VALOR;
	/** Día del servidor desde el que corresponde una tregua, o -1. */
	public int treguaDesdeDia = -1;
	/** Ticks que faltan para que empiece una tregua ya anunciada. */
	public int treguaEspera;
	/** Ticks que le quedan a la tregua en curso. */
	public int treguaRestante;

	public EstadoGuardado() {
	}

	private EstadoGuardado(boolean iniciado, long inicioMs, long inicioReloj, int ultimoDia, long lunaForzada, long lunaAvisada,
			int treguaDesdeDia, int treguaEspera, int treguaRestante) {
		this.iniciado = iniciado;
		this.inicioMs = inicioMs;
		this.inicioReloj = inicioReloj;
		this.ultimoDia = ultimoDia;
		this.lunaForzada = lunaForzada;
		this.lunaAvisada = lunaAvisada;
		this.treguaDesdeDia = treguaDesdeDia;
		this.treguaEspera = treguaEspera;
		this.treguaRestante = treguaRestante;
	}

	public static EstadoGuardado de(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}
}
