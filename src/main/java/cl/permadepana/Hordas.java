package cl.permadepana;

import cl.permadepana.contenido.Contenido;
import java.util.ArrayDeque;
import java.util.Queue;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.Level;

/** Desde la etapa Hambre, algunos zombis llegan acompañados. */
public final class Hordas {
	private static final int INTENTOS_POR_MOB = 8;
	private static final int DISTANCIA_MINIMA_JUGADOR = 24;

	private record Pendiente(ServerLevel level, BlockPos pos, EntityType<? extends Mob> tipo, int cantidad) {
	}

	private static final Queue<Pendiente> PENDIENTES = new ArrayDeque<>();

	private Hordas() {
	}

	static void registrar() {
		ServerEntityEvents.ENTITY_LOAD.register(Hordas::alCargar);
	}

	static void reiniciar() {
		PENDIENTES.clear();
	}

	private static void alCargar(Entity entidad, ServerLevel level) {
		if (!Calendario.etapa().alMenos(Etapa.HAMBRE) || entidad.isLoadedFromDisk() || entidad.spawnReason() != EntitySpawnReason.NATURAL) {
			return;
		}

		boolean zombi = entidad.getType() == EntityTypes.ZOMBIE;
		boolean husk = entidad.getType() == EntityTypes.HUSK;
		if (!zombi && !husk) {
			return;
		}

		// Los acompañantes se crean al final del tick: agregarlos aquí modificaría el mundo mientras se carga este mob.
		Config config = Config.get();
		RandomSource azar = level.getRandom();
		if (azar.nextDouble() < config.probabilidadHorda) {
			int cantidad = config.hordaMinima + azar.nextInt(config.hordaMaxima - config.hordaMinima + 1);
			PENDIENTES.add(new Pendiente(level, entidad.blockPosition(), zombi ? EntityTypes.ZOMBIE : EntityTypes.HUSK, cantidad));
		}
		if (level.dimension() == Level.OVERWORLD && azar.nextDouble() < config.probabilidadFamelico) {
			PENDIENTES.add(new Pendiente(level, entidad.blockPosition(), Contenido.FAMELICO, 1));
		}
	}

	static void tick() {
		Pendiente pendiente;
		while ((pendiente = PENDIENTES.poll()) != null) {
			crearGrupo(pendiente.level, pendiente.pos, pendiente.tipo, pendiente.cantidad);
		}
	}

	/** Crea hasta la cantidad pedida cerca del punto, en lugares donde ese mob podría aparecer. Devuelve cuántos creó. */
	public static int crearGrupo(ServerLevel level, BlockPos centro, EntityType<? extends Mob> tipo, int cantidad) {
		RandomSource azar = level.getRandom();
		int creados = 0;
		for (int intento = 0; intento < cantidad * INTENTOS_POR_MOB && creados < cantidad; intento++) {
			BlockPos pos = centro.offset(azar.nextInt(9) - 4, azar.nextInt(3) - 1, azar.nextInt(9) - 4);
			if (level.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, DISTANCIA_MINIMA_JUGADOR)
					|| !SpawnPlacements.isSpawnPositionOk(tipo, level, pos)
					|| !SpawnPlacements.checkSpawnRules(tipo, level, EntitySpawnReason.EVENT, pos, azar)
					|| !level.noCollision(tipo.getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5))) {
				continue;
			}

			Mob mob = tipo.create(level, EntitySpawnReason.EVENT);
			if (mob == null) {
				return creados;
			}
			mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, azar.nextFloat() * 360, 0);
			mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.EVENT, null);
			level.addFreshEntityWithPassengers(mob);
			creados++;
		}
		return creados;
	}
}
