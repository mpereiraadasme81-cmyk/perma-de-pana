package cl.permadepana;

import cl.permadepana.eventos.Eventos;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

/** Lleva el día del servidor y decide en qué etapa está. */
public final class Calendario {
	private static final long MS_POR_DIA = 24L * 60 * 60 * 1000;
	public static final int TICKS_POR_DIA = 24000;

	private static Etapa etapa = Etapa.CALMA;

	private Calendario() {
	}

	/** Etapa vigente. Se recalcula una vez por segundo y vuelve a Calma cuando no hay servidor. */
	public static Etapa etapa() {
		return etapa;
	}

	/** Día actual del servidor, o -1 si todavía no se inicia. */
	public static int dia(MinecraftServer server) {
		EstadoGuardado estado = EstadoGuardado.de(server);
		if (!estado.iniciado) {
			return -1;
		}

		long dias = Config.get().diasReales
			? Math.floorDiv(System.currentTimeMillis() - estado.inicioMs, MS_POR_DIA)
			: Math.floorDiv(server.overworld().getOverworldClockTime() - estado.inicioReloj, (long)TICKS_POR_DIA);
		return (int)Math.max(0, dias);
	}

	/** Hace que ahora mismo empiece el día indicado. */
	public static void fijarDia(MinecraftServer server, int dia) {
		EstadoGuardado estado = EstadoGuardado.de(server);
		estado.iniciado = true;
		estado.inicioMs = System.currentTimeMillis() - dia * MS_POR_DIA;
		estado.inicioReloj = server.overworld().getOverworldClockTime() - (long)dia * TICKS_POR_DIA;
		estado.ultimoDia = -1;
		// Una tregua pendiente se contaba con el calendario anterior.
		estado.treguaDesdeDia = -1;
		estado.setDirty();
		actualizar(server);
	}

	static void alIniciarServidor(MinecraftServer server) {
		etapa = Etapa.delDia(dia(server));
		if (!EstadoGuardado.de(server).iniciado) {
			PermaDePana.LOGGER.info("El calendario no ha empezado. Usa /perma iniciar para empezar el día 0.");
		}
	}

	static void alDetenerServidor() {
		etapa = Etapa.CALMA;
		Eventos.reiniciar();
		Hordas.reiniciar();
	}

	static void tick(MinecraftServer server) {
		if (server.getTickCount() % 20 == 0) {
			actualizar(server);
		}
	}

	private static void actualizar(MinecraftServer server) {
		EstadoGuardado estado = EstadoGuardado.de(server);
		int dia = dia(server);
		Etapa nueva = Etapa.delDia(dia);
		if (nueva != etapa) {
			etapa = nueva;
			Dificultad.aplicarATodos(server);
		}

		if (dia < 0 || dia == estado.ultimoDia) {
			return;
		}

		boolean etapaNueva = estado.ultimoDia < 0 || Etapa.delDia(estado.ultimoDia) != nueva;
		estado.ultimoDia = dia;
		estado.setDirty();
		if (etapaNueva) {
			Avisos.titulo(server, "Día " + dia + ": " + nueva.nombre, nueva.lema, nueva == Etapa.CALMA ? ChatFormatting.GREEN : ChatFormatting.RED);
			Avisos.sonido(server, SoundEvents.RAID_HORN, 1.0F);
			Avisos.chat(server, "Comienza la etapa " + nueva.nombre + ". " + nueva.lema + ".", ChatFormatting.YELLOW);
		} else {
			Avisos.chat(server, "Comienza el día " + dia + ".", ChatFormatting.YELLOW);
		}
	}

	static void alEntrar(ServerPlayer jugador) {
		sincronizar(jugador);
	}

	public static void sincronizarTodos(MinecraftServer server) {
		server.getPlayerList().getPlayers().forEach(Calendario::sincronizar);
	}

	private static void sincronizar(ServerPlayer jugador) {
		if (ServerPlayNetworking.canSend(jugador, EstadoPayload.TYPE)) {
			ServerPlayNetworking.send(jugador, new EstadoPayload(Eventos.lunaDeSangreActiva()));
		}
	}
}
