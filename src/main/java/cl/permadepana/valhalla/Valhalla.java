package cl.permadepana.valhalla;

import cl.permadepana.PermaDePana;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/** La dimensión de los muertos: quien muere sigue jugando ahí hasta que vence al guerrero de Odín. */
public final class Valhalla {
	public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, PermaDePana.id("valhalla"));

	private static final int ALTURA_DE_CAIDA = 35;
	private static final int TICKS_ENTRE_BANQUETES = 60 * 20;

	private static final Map<UUID, Duelo> DUELOS = new HashMap<>();
	/** Muertos que cayeron en combate y vuelven al salón en el próximo tick. */
	private static final Set<UUID> CAIDOS = new HashSet<>();

	private Valhalla() {
	}

	public static void registrar() {
		GeneradorDelSalon.registrar();
		ServerLifecycleEvents.SERVER_STARTING.register(Construccion::apartarAnterior);
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			DUELOS.clear();
			CAIDOS.clear();
			if (!existe(server)) {
				PermaDePana.LOGGER.warn("Este mundo no tiene la dimensión {}: los muertos quedan como en el juego normal", DIMENSION.identifier());
				return;
			}
			Construccion.construir(server);
		});
		ServerTickEvents.END_SERVER_TICK.register(Valhalla::tick);
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entidad, fuente, cantidad) -> permiteDano(entidad, fuente));
		ServerLivingEntityEvents.ALLOW_DEATH.register((entidad, fuente, cantidad) -> permiteMuerte(entidad));
		ServerPlayerEvents.AFTER_RESPAWN.register((anterior, jugador, conservaTodo) -> {
			if (esMuerto(jugador)) {
				recibir(jugador);
			}
		});
		ServerPlayConnectionEvents.JOIN.register((conexion, emisor, server) -> alEntrar(conexion.getPlayer()));
		// ServerPlayConnectionEvents.DISCONNECT puede llegar desde el hilo de red, y terminar un duelo saca al guerrero del mundo.
		ServerPlayerEvents.LEAVE.register(jugador -> alSalir(jugador, jugador.level().getServer()));
		UseBlockCallback.EVENT.register((jugador, level, mano, golpe) -> {
			if (level.dimension() != DIMENSION || !level.getBlockState(golpe.getBlockPos()).is(Blocks.BELL)) {
				return InteractionResult.PASS;
			}
			if (mano == InteractionHand.MAIN_HAND && jugador instanceof ServerPlayer retador) {
				retar(retador);
			}
			return InteractionResult.PASS;
		});
	}

	/** El servidor de pruebas automáticas del juego arma su propio mundo, sin las dimensiones de los mods. */
	private static boolean existe(MinecraftServer server) {
		return server.getLevel(DIMENSION) != null;
	}

	public static ServerLevel nivel(MinecraftServer server) {
		ServerLevel level = server.getLevel(DIMENSION);
		if (level == null) {
			throw new IllegalStateException("Falta la dimensión " + DIMENSION.identifier());
		}
		return level;
	}

	public static boolean esMuerto(ServerPlayer jugador) {
		return Muertos.de(jugador.level().getServer()).contiene(jugador.getUUID());
	}

	public static void alMorir(ServerPlayer jugador) {
		MinecraftServer server = jugador.level().getServer();
		if (existe(server)) {
			Muertos.de(server).agregar(jugador.getUUID());
		}
	}

	/** Dónde aparece un muerto. */
	public static TeleportTransition llegada(MinecraftServer server) {
		return new TeleportTransition(nivel(server), Construccion.LLEGADA, Vec3.ZERO, 180.0F, 0.0F, TeleportTransition.DO_NOTHING);
	}

	private static boolean enValhalla(LivingEntity entidad) {
		return entidad.level().dimension() == DIMENSION;
	}

	private static void recibir(ServerPlayer jugador) {
		jugador.setGameMode(GameType.ADVENTURE);
		Equipo.entregar(jugador);
		jugador.sendSystemMessage(Component.literal("Has llegado a Valhalla.").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		jugador.sendSystemMessage(Component.literal(
			"Festeja en el salón y pelea en la arena: aquí caer no es morir. Para volver a la vida, toca la campana frente al trono y vence a solas al guerrero de Odín."
		).withStyle(ChatFormatting.YELLOW));
	}

	/** Solo se pelea en la arena y en los duelos; el salón es para festejar. */
	private static boolean permiteDano(LivingEntity entidad, DamageSource fuente) {
		if (!(entidad instanceof ServerPlayer jugador) || !enValhalla(jugador) || fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return true;
		}
		return DUELOS.containsKey(jugador.getUUID()) || Construccion.enArena(jugador.position());
	}

	private static boolean permiteMuerte(LivingEntity entidad) {
		if (!(entidad instanceof ServerPlayer jugador) || !enValhalla(jugador) || !esMuerto(jugador)) {
			return true;
		}
		jugador.setHealth(jugador.getMaxHealth());
		CAIDOS.add(jugador.getUUID());
		return false;
	}

	private static void tick(MinecraftServer server) {
		if (!existe(server)) {
			return;
		}
		for (Duelo duelo : new ArrayList<>(DUELOS.values())) {
			Duelo.Resultado resultado = duelo.tick();
			if (resultado == Duelo.Resultado.EN_CURSO) {
				continue;
			}
			terminar(duelo);
			if (resultado == Duelo.Resultado.VICTORIA) {
				CAIDOS.remove(duelo.jugador().getUUID());
				revivir(duelo.jugador());
			} else {
				alSalon(duelo.jugador());
			}
		}

		ServerLevel valhalla = nivel(server);
		for (ServerPlayer jugador : List.copyOf(valhalla.players())) {
			if (!esMuerto(jugador)) {
				continue;
			}
			if (CAIDOS.remove(jugador.getUUID()) || jugador.getY() < ALTURA_DE_CAIDA) {
				Duelo duelo = DUELOS.get(jugador.getUUID());
				if (duelo != null) {
					terminar(duelo);
					perder(jugador);
				}
				alSalon(jugador);
			}
		}

		if (valhalla.getGameTime() % TICKS_ENTRE_BANQUETES == 0) {
			valhalla.players().forEach(jugador -> Construccion.servirBanquete(valhalla, jugador.blockPosition()));
		}
	}

	private static void terminar(Duelo duelo) {
		DUELOS.remove(duelo.jugador().getUUID());
		duelo.cerrar();
	}

	private static void perder(ServerPlayer jugador) {
		Muertos.de(jugador.level().getServer()).castigar(jugador.getUUID(), jugador.level().getGameTime());
		jugador.sendSystemMessage(Component.literal(
			"El guerrero de Odín te venció. Podrás retarlo de nuevo en " + Muertos.ESPERA / 1200 + " minutos."
		).withStyle(ChatFormatting.RED));
	}

	private static void alSalon(ServerPlayer jugador) {
		restaurar(jugador);
		Equipo.entregar(jugador);
		jugador.teleport(llegada(jugador.level().getServer()));
	}

	private static void restaurar(ServerPlayer jugador) {
		jugador.removeAllEffects();
		jugador.clearFire();
		jugador.resetFallDistance();
		jugador.setHealth(jugador.getMaxHealth());
		jugador.getFoodData().setFoodLevel(20);
		jugador.getFoodData().setSaturation(5.0F);
	}

	static void retar(ServerPlayer jugador) {
		if (!esMuerto(jugador) || DUELOS.containsKey(jugador.getUUID())) {
			return;
		}
		MinecraftServer server = jugador.level().getServer();
		long espera = Muertos.de(server).espera(jugador.getUUID(), jugador.level().getGameTime());
		if (espera > 0) {
			jugador.sendSystemMessage(Component.literal(
				"El guerrero de Odín no acepta tu reto todavía. Faltan " + (espera + 1199) / 1200 + " min."
			).withStyle(ChatFormatting.RED));
			return;
		}

		int arena = 0;
		while (arenaOcupada(arena)) {
			arena++;
		}
		if (arena >= Salon.ARENAS_DE_DUELO) {
			jugador.sendSystemMessage(Component.literal("Todas las arenas de duelo están ocupadas. Espera a que termine alguno.").withStyle(ChatFormatting.RED));
			return;
		}

		restaurar(jugador);
		Equipo.entregar(jugador);
		Vec3 centro = Construccion.centroDeDuelo(arena);
		jugador.teleport(new TeleportTransition(nivel(server), centro.add(0.0, 0.0, 9.0), Vec3.ZERO, 180.0F, 0.0F, TeleportTransition.DO_NOTHING));
		DUELOS.put(jugador.getUUID(), new Duelo(jugador, arena));
	}

	private static boolean arenaOcupada(int arena) {
		return DUELOS.values().stream().anyMatch(duelo -> duelo.arena() == arena);
	}

	static void revivir(ServerPlayer jugador) {
		MinecraftServer server = jugador.level().getServer();
		Muertos.de(server).quitar(jugador.getUUID());
		Equipo.quitar(jugador);
		restaurar(jugador);
		jugador.teleport(jugador.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING));
		jugador.setGameMode(GameType.SURVIVAL);
		server.getPlayerList().broadcastSystemMessage(Component.empty().withStyle(ChatFormatting.GOLD)
			.append(jugador.getDisplayName())
			.append(" venció al guerrero de Odín y volvió de Valhalla"), false);
	}

	private static void alEntrar(ServerPlayer jugador) {
		if (!esMuerto(jugador) || !enValhalla(jugador) || !jugador.isAlive()) {
			return;
		}
		// Un duelo no sobrevive a una desconexión ni a un reinicio, y el salón pudo cambiar mientras no estaba.
		if (Construccion.enZonaDeDuelos(jugador.position()) || !jugador.level().noCollision(jugador)) {
			alSalon(jugador);
		}
	}

	private static void alSalir(ServerPlayer jugador, MinecraftServer server) {
		CAIDOS.remove(jugador.getUUID());
		Duelo duelo = DUELOS.get(jugador.getUUID());
		if (duelo == null) {
			return;
		}
		terminar(duelo);
		// Salirse a mitad del duelo cuenta como derrota, salvo que se esté apagando el servidor.
		if (server.isRunning()) {
			Muertos.de(server).castigar(jugador.getUUID(), jugador.level().getGameTime());
		}
	}
}
