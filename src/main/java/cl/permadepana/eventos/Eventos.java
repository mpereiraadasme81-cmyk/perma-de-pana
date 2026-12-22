package cl.permadepana.eventos;

import cl.permadepana.Avisos;
import cl.permadepana.Calendario;
import cl.permadepana.Config;
import cl.permadepana.EstadoGuardado;
import cl.permadepana.Etapa;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Luna de sangre y tregua. Nunca ocurren a la vez. */
public final class Eventos {
	private static final int TICKS_POR_MINUTO = 20 * 60;
	private static final int NOCHE_EMPIEZA = 13000;
	private static final int NOCHE_TERMINA = 23000;
	/** Desde esta hora se puede dormir en una cama. */
	private static final int HORA_DE_DORMIR = 12000;

	private static boolean lunaActiva;
	private static boolean treguaActiva;

	private Eventos() {
	}

	public static void registrar() {
		EntitySleepEvents.ALLOW_SLEEPING.register((jugador, pos) -> {
			if (jugador.level() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD && nocheSinDormir(level.getServer())) {
				return new Player.BedSleepingProblem(Component.literal("No puedes dormir con luna de sangre"));
			}
			return null;
		});

		ServerEntityEvents.ALLOW_LOAD.register((entidad, level, motivo, desdeDisco) ->
			!treguaActiva || desdeDisco || !(entidad instanceof Enemy) || !esAparicionNormal(motivo));

		ServerLivingEntityEvents.AFTER_DEATH.register((entidad, fuente) -> {
			if (entidad instanceof ServerPlayer jugador && Calendario.etapa().alMenos(Etapa.HAMBRE)) {
				MinecraftServer server = jugador.level().getServer();
				EstadoGuardado estado = EstadoGuardado.de(server);
				if (estado.treguaDesdeDia < 0) {
					estado.treguaDesdeDia = Calendario.dia(server) + 1;
					estado.setDirty();
				}
			}
		});
	}

	private static boolean esAparicionNormal(EntitySpawnReason motivo) {
		return motivo == EntitySpawnReason.NATURAL
			|| motivo == EntitySpawnReason.SPAWNER
			|| motivo == EntitySpawnReason.REINFORCEMENT
			|| motivo == EntitySpawnReason.PATROL
			|| motivo == EntitySpawnReason.JOCKEY;
	}

	public static boolean lunaDeSangreActiva() {
		return lunaActiva;
	}

	public static boolean lunaDeSangreActiva(Level level) {
		return lunaActiva && level.dimension() == Level.OVERWORLD;
	}

	public static boolean treguaActiva() {
		return treguaActiva;
	}

	public static void reiniciar() {
		lunaActiva = false;
		treguaActiva = false;
	}

	public static void tick(MinecraftServer server) {
		EstadoGuardado estado = EstadoGuardado.de(server);
		if (!Calendario.etapa().alMenos(Etapa.HAMBRE)) {
			if (lunaActiva) {
				cambiarLuna(server, false);
			}
			treguaActiva = false;
			return;
		}

		tickTregua(server, estado);
		tickLuna(server, estado);
	}

	// Luna de sangre

	private static long nocheActual(MinecraftServer server) {
		return Math.floorDiv(server.overworld().getOverworldClockTime(), (long)Calendario.TICKS_POR_DIA);
	}

	private static int hora(MinecraftServer server) {
		return (int)Math.floorMod(server.overworld().getOverworldClockTime(), (long)Calendario.TICKS_POR_DIA);
	}

	private static boolean esNocheDeLuna(EstadoGuardado estado, long noche) {
		int cada = Config.get().lunaDeSangreCadaNoches;
		return noche == estado.lunaForzada || Math.floorMod(noche, (long)cada) == cada - 1;
	}

	private static boolean nocheSinDormir(MinecraftServer server) {
		return lunaActiva
			|| Calendario.etapa().alMenos(Etapa.HAMBRE)
				&& !treguaActiva
				&& hora(server) >= HORA_DE_DORMIR
				&& hora(server) < NOCHE_TERMINA
				&& esNocheDeLuna(EstadoGuardado.de(server), nocheActual(server));
	}

	/** Ticks del juego que faltan para la próxima luna de sangre; 0 si está en curso. */
	private static long ticksHastaLuna(MinecraftServer server, EstadoGuardado estado) {
		long noche = nocheActual(server);
		int hora = hora(server);
		if (esNocheDeLuna(estado, noche) && hora < NOCHE_TERMINA) {
			return Math.max(0, NOCHE_EMPIEZA - hora);
		}
		long siguiente = noche + 1;
		while (!esNocheDeLuna(estado, siguiente)) {
			siguiente++;
		}
		return (siguiente - noche) * Calendario.TICKS_POR_DIA + NOCHE_EMPIEZA - hora;
	}

	private static void tickLuna(MinecraftServer server, EstadoGuardado estado) {
		long noche = nocheActual(server);
		int hora = hora(server);
		boolean toca = esNocheDeLuna(estado, noche) && !treguaActiva;
		int falta = NOCHE_EMPIEZA - hora;
		if (toca && falta > 0 && falta <= Config.get().minutosAviso * TICKS_POR_MINUTO && estado.lunaAvisada != noche) {
			estado.lunaAvisada = noche;
			estado.setDirty();
			Avisos.chat(server, "Esta noche hay luna de sangre: empieza en " + minutos(falta) + ". Nadie podrá dormir.", ChatFormatting.RED);
		}

		boolean ahora = toca && hora >= NOCHE_EMPIEZA && hora < NOCHE_TERMINA;
		if (ahora != lunaActiva) {
			cambiarLuna(server, ahora);
		}
	}

	private static void cambiarLuna(MinecraftServer server, boolean activa) {
		lunaActiva = activa;
		if (activa) {
			Avisos.titulo(server, "Luna de sangre", "El doble de mobs, el doble de botín", ChatFormatting.DARK_RED);
			Avisos.sonido(server, SoundEvents.RAID_HORN, 0.6F);
			for (ServerPlayer jugador : server.overworld().players()) {
				if (jugador.isSleeping()) {
					jugador.stopSleepInBed(true, true);
				}
			}
		} else {
			Avisos.chat(server, "La luna de sangre terminó.", ChatFormatting.GREEN);
		}
		Calendario.sincronizarTodos(server);
	}

	/** Adelanta el reloj hasta la próxima noche y la convierte en luna de sangre. */
	public static void forzarLuna(MinecraftServer server) {
		ServerLevel overworld = server.overworld();
		int hora = hora(server);
		if (hora < NOCHE_EMPIEZA || hora >= NOCHE_TERMINA) {
			overworld.dimensionType().defaultClock().ifPresent(reloj -> server.clockManager().moveToTimeMarker(reloj, ClockTimeMarkers.NIGHT));
		}
		EstadoGuardado estado = EstadoGuardado.de(server);
		estado.lunaForzada = nocheActual(server);
		estado.setDirty();
	}

	// Tregua

	private static void tickTregua(MinecraftServer server, EstadoGuardado estado) {
		treguaActiva = estado.treguaRestante > 0;
		if (treguaActiva) {
			estado.treguaRestante--;
			estado.setDirty();
			if (estado.treguaRestante == 0) {
				treguaActiva = false;
				Avisos.chat(server, "La tregua terminó. Los mobs vuelven a aparecer.", ChatFormatting.RED);
			}
			return;
		}

		if (estado.treguaEspera > 0) {
			estado.treguaEspera--;
			estado.setDirty();
			if (estado.treguaEspera == 0) {
				empezarTregua(server);
			}
			return;
		}

		if (estado.treguaDesdeDia < 0 || Calendario.dia(server) < estado.treguaDesdeDia || server.getPlayerCount() == 0) {
			return;
		}

		// Espera a que el aviso y la tregua completa quepan antes de la próxima luna de sangre.
		int aviso = Config.get().minutosAviso * TICKS_POR_MINUTO;
		long necesario = (long)aviso + (long)Config.get().minutosTregua * TICKS_POR_MINUTO;
		if (lunaActiva || ticksHastaLuna(server, estado) < Math.min(necesario, ticksEntreLunas() / 2)) {
			return;
		}

		estado.treguaDesdeDia = -1;
		estado.treguaEspera = Math.max(1, aviso);
		estado.setDirty();
		Avisos.chat(server, "Por la muerte de ayer habrá una tregua. Empieza en " + minutos(aviso) + ".", ChatFormatting.AQUA);
	}

	private static long ticksEntreLunas() {
		return (long)Config.get().lunaDeSangreCadaNoches * Calendario.TICKS_POR_DIA;
	}

	public static void empezarTregua(MinecraftServer server) {
		EstadoGuardado estado = EstadoGuardado.de(server);
		estado.treguaEspera = 0;
		estado.treguaRestante = Math.max(1, Config.get().minutosTregua * TICKS_POR_MINUTO);
		estado.setDirty();
		treguaActiva = true;
		Avisos.titulo(server, "Tregua", "No aparecen mobs hostiles por " + minutos(estado.treguaRestante), ChatFormatting.AQUA);
		Avisos.sonido(server, SoundEvents.NOTE_BLOCK_CHIME, 1.0F);
	}

	/** Termina el evento en curso, sea cual sea. */
	public static void terminar(MinecraftServer server) {
		EstadoGuardado estado = EstadoGuardado.de(server);
		if (treguaActiva) {
			estado.treguaRestante = 1;
		} else if (lunaActiva) {
			server.overworld().dimensionType().defaultClock().ifPresent(reloj -> server.clockManager().moveToTimeMarker(reloj, ClockTimeMarkers.DAY));
		}
		estado.setDirty();
	}

	public static String describir(MinecraftServer server) {
		EstadoGuardado estado = EstadoGuardado.de(server);
		if (!Calendario.etapa().alMenos(Etapa.HAMBRE)) {
			return "Sin eventos por ahora.";
		} else if (treguaActiva) {
			return "Hay tregua: quedan " + minutos(estado.treguaRestante) + ".";
		} else if (lunaActiva) {
			return "Hay luna de sangre.";
		}
		return "Próxima luna de sangre en " + minutos(ticksHastaLuna(server, estado)) + " de juego.";
	}

	private static String minutos(long ticks) {
		long minutos = Math.max(1, Math.round(ticks / (double)TICKS_POR_MINUTO));
		return minutos == 1 ? "1 minuto" : minutos + " minutos";
	}
}
