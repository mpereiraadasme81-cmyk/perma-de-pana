package cl.permadepana.test;

import cl.permadepana.Calendario;
import cl.permadepana.Config;
import cl.permadepana.Dificultad;
import cl.permadepana.EstadoGuardado;
import cl.permadepana.Etapa;
import cl.permadepana.Hordas;
import cl.permadepana.contenido.Contenido;
import cl.permadepana.contenido.Famelico;
import cl.permadepana.eventos.Eventos;
import cl.permadepana.eventos.LimiteDeMobs;
import java.util.List;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Cada prueba termina en el mismo tick en que empieza, porque todas comparten el calendario del servidor. */
public class PruebasServidor {
	private static final BlockPos CENTRO = new BlockPos(3, 2, 3);

	private static void igual(GameTestHelper h, double real, double esperado, String que) {
		h.assertTrue(Math.abs(real - esperado) < 0.01, que + ": esperado " + esperado + ", fue " + real);
	}

	private static void piso(GameTestHelper h) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				h.setBlock(x, 1, z, Blocks.STONE);
			}
		}
	}

	@GameTest
	public void etapasPorDia(GameTestHelper h) {
		MinecraftServer server = h.getLevel().getServer();
		for (int dia = 0; dia < 5; dia++) {
			Calendario.fijarDia(server, dia);
			h.assertTrue(Calendario.dia(server) == dia && Calendario.etapa() == Etapa.CALMA, "El día " + dia + " debe ser Calma");
		}
		Calendario.fijarDia(server, 5);
		h.assertTrue(Calendario.etapa() == Etapa.HAMBRE, "El día 5 debe ser Hambre");
		// Un segundo antes de que se cumplan 5 días sigue siendo el día 4.
		EstadoGuardado.de(server).inicioMs += 1000;
		h.assertTrue(Calendario.dia(server) == 4, "El cambio no debe adelantarse");
		h.succeed();
	}

	@GameTest
	public void vidaYDano(GameTestHelper h) {
		piso(h);
		MinecraftServer server = h.getLevel().getServer();
		Calendario.fijarDia(server, 0);
		Zombie zombi = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, CENTRO);
		double base = zombi.getMaxHealth();
		ServerPlayer jugador = h.makeMockServerPlayerInLevel();
		igual(h, Dificultad.ajustarDano(zombi.damageSources().mobAttack(zombi), 10), 10, "daño en Calma");

		Calendario.fijarDia(server, 5);
		igual(h, zombi.getMaxHealth(), base * 1.15, "vida máxima de un mob ya cargado");
		igual(h, zombi.getHealth(), base * 1.15, "vida de un mob ya cargado");
		igual(h, Dificultad.ajustarDano(zombi.damageSources().mobAttack(zombi), 10), 11, "daño en Hambre");
		igual(h, Dificultad.ajustarDano(zombi.damageSources().fall(), 10), 10, "daño que no viene de un mob");
		igual(h, h.spawnWithNoFreeWill(EntityTypes.CREEPER, CENTRO).getMaxHealth(), 23, "vida de un creeper nuevo");
		igual(h, h.spawnWithNoFreeWill(EntityTypes.COW, CENTRO).getMaxHealth(), 10, "vida de una vaca");

		Calendario.fijarDia(server, 0);
		igual(h, zombi.getMaxHealth(), base, "vida al volver a Calma");
		jugador.discard();
		h.succeed();
	}

	@GameTest
	public void hambreYRacion(GameTestHelper h) {
		MinecraftServer server = h.getLevel().getServer();
		ServerPlayer jugador = h.makeMockServerPlayerInLevel();
		Calendario.fijarDia(server, 4);
		igual(h, Dificultad.ajustarHambre(jugador, 1), 1, "hambre en Calma");
		Calendario.fijarDia(server, 5);
		igual(h, Dificultad.ajustarHambre(jugador, 1), 1.25, "hambre en Hambre");
		ItemStack racion = new ItemStack(Contenido.RACION);
		racion.finishUsingItem(h.getLevel(), jugador);
		MobEffectInstance efecto = jugador.getEffect(Contenido.SACIEDAD);
		h.assertTrue(efecto != null && efecto.getDuration() == 12000, "La Ración debe dar 10 minutos de Saciedad");
		igual(h, Dificultad.ajustarHambre(jugador, 1), 0.625, "hambre con Ración");
		jugador.discard();
		h.succeed();
	}

	@GameTest
	public void recetaDesdeElDia5(GameTestHelper h) {
		ServerLevel level = h.getLevel();
		CraftingInput mesa = CraftingInput.of(3, 1, List.of(new ItemStack(Items.BREAD), new ItemStack(Items.BAKED_POTATO), new ItemStack(Items.COOKED_BEEF)));
		Calendario.fijarDia(level.getServer(), 4);
		h.assertTrue(level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, mesa, level).isEmpty(), "La Ración no se fabrica el día 4");
		Calendario.fijarDia(level.getServer(), 5);
		h.assertTrue(level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, mesa, level)
			.filter(r -> r.value().assemble(mesa).is(Contenido.RACION)).isPresent(), "La Ración se fabrica el día 5");
		h.succeed();
	}

	@GameTest
	public void famelicoRobaYSuelta(GameTestHelper h) {
		piso(h);
		ServerLevel level = h.getLevel();
		Calendario.fijarDia(level.getServer(), 5);
		Famelico famelico = h.spawnWithNoFreeWill(Contenido.FAMELICO, CENTRO);
		h.assertFalse(famelico.isBaby(), "El Famélico siempre es adulto");
		igual(h, famelico.getMaxHealth(), 16 * 1.15, "vida del Famélico");

		ServerPlayer jugador = h.makeMockServerPlayerInLevel();
		jugador.setGameMode(GameType.SURVIVAL);
		jugador.snapTo(famelico.position());
		jugador.getInventory().setItem(4, new ItemStack(Items.BREAD, 10));
		jugador.getInventory().setItem(5, new ItemStack(Items.DIAMOND, 10));
		// Un jugador recién creado es invulnerable por unos segundos.
		for (int i = 0; i < 100; i++) {
			jugador.tick();
		}
		h.assertTrue(famelico.doHurtTarget(level, jugador), "El golpe debe acertar");
		int pan = jugador.getInventory().getItem(4).getCount();
		h.assertTrue(pan >= 7 && pan <= 9, "Debe robar de 1 a 3 panes, quedaron " + pan);
		h.assertTrue(jugador.getInventory().getItem(5).getCount() == 10, "No roba cosas que no son comida");
		h.assertTrue(famelico.robado().getFirst().getCount() == 10 - pan, "Guarda lo robado");

		famelico.hurtServer(level, level.damageSources().genericKill(), 1000);
		int soltado = h.getEntities(EntityTypes.ITEM, CENTRO, 4).stream().map(ItemEntity::getItem).filter(s -> s.is(Items.BREAD)).mapToInt(ItemStack::getCount).sum();
		h.assertTrue(soltado == 10 - pan, "Suelta lo robado: " + soltado);
		jugador.discard();
		h.succeed();
	}

	private static void cajaOscura(GameTestHelper h) {
		for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 7, 5, 7)) {
			boolean borde = pos.getX() % 7 == 0 || pos.getZ() % 7 == 0 || pos.getY() == 1 || pos.getY() == 5;
			h.setBlock(pos, borde ? Blocks.STONE : Blocks.AIR);
		}
	}

	@GameTest(maxTicks = 100)
	public void hordaCreaGrupo(GameTestHelper h) {
		cajaOscura(h);
		h.runAfterDelay(40, () -> {
			Calendario.fijarDia(h.getLevel().getServer(), 5);
			int creados = Hordas.crearGrupo(h.getLevel(), h.absolutePos(CENTRO), EntityTypes.ZOMBIE, 3);
			h.assertTrue(creados == 3, "Debe crear 3 zombis en un lugar oscuro, creó " + creados);
			h.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void zombiNaturalTraeHorda(GameTestHelper h) {
		cajaOscura(h);
		h.runAfterDelay(40, () -> {
			Config config = Config.get();
			double horda = config.probabilidadHorda;
			double famelico = config.probabilidadFamelico;
			ServerLevel level = h.getLevel();
			Calendario.fijarDia(level.getServer(), 5);
			try {
				config.probabilidadHorda = 1;
				config.probabilidadFamelico = 1;
				Zombie zombi = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.NATURAL);
				zombi.snapTo(Vec3.atBottomCenterOf(h.absolutePos(CENTRO)));
				level.addFreshEntity(zombi);
			} finally {
				config.probabilidadHorda = horda;
				config.probabilidadFamelico = famelico;
			}
		});
		h.runAfterDelay(43, () -> {
			int zombis = h.getEntities(EntityTypes.ZOMBIE, CENTRO, 7).size();
			h.assertTrue(zombis >= 3 && zombis <= 5, "El zombi debe traer de 2 a 4 más; hay " + zombis);
			h.assertTrue(h.getEntities(Contenido.FAMELICO, CENTRO, 7).size() == 1, "Debe venir un Famélico");
			h.succeed();
		});
	}

	@GameTest
	public void lunaDeSangre(GameTestHelper h) {
		ServerLevel level = h.getLevel();
		MinecraftServer server = level.getServer();
		ServerPlayer jugador = h.makeMockServerPlayerInLevel();
		Calendario.fijarDia(server, 5);
		Eventos.forzarLuna(server);
		Eventos.tick(server);
		h.assertTrue(Eventos.lunaDeSangreActiva(), "La luna forzada debe empezar");
		h.assertTrue(EntitySleepEvents.ALLOW_SLEEPING.invoker().allowSleep(jugador, jugador.blockPosition()) != null, "No se puede dormir");

		int normal = MobCategory.MONSTER.getMaxInstancesPerChunk();
		LimiteDeMobs.aumentar(true);
		igual(h, MobCategory.MONSTER.getMaxInstancesPerChunk(), normal * 2, "límite de mobs");
		LimiteDeMobs.aumentar(false);

		Zombie zombi = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, CENTRO);
		igual(h, zombi.getExperienceReward(level, jugador), 10, "experiencia doble");

		Eventos.terminar(server);
		Eventos.tick(server);
		h.assertFalse(Eventos.lunaDeSangreActiva(), "La luna debe terminar");
		igual(h, zombi.getExperienceReward(level, jugador), 5, "experiencia normal");

		Calendario.fijarDia(server, 0);
		jugador.discard();
		h.succeed();
	}

	@GameTest
	public void treguaTrasMuerte(GameTestHelper h) {
		ServerLevel level = h.getLevel();
		MinecraftServer server = level.getServer();
		EstadoGuardado estado = EstadoGuardado.de(server);
		Calendario.fijarDia(server, 5);
		ServerPlayer jugador = h.makeMockServerPlayerInLevel();
		jugador.setGameMode(GameType.SURVIVAL);
		jugador.die(level.damageSources().generic());
		h.assertTrue(estado.treguaDesdeDia == 6, "La tregua queda para el día 6, no " + estado.treguaDesdeDia);

		Eventos.empezarTregua(server);
		h.assertFalse(level.addFreshEntity(EntityTypes.ZOMBIE.create(level, EntitySpawnReason.NATURAL)), "En tregua no aparecen mobs hostiles");
		h.assertTrue(level.addFreshEntity(EntityTypes.COW.create(level, EntitySpawnReason.NATURAL)), "En tregua aparecen animales");
		h.assertTrue(estado.treguaRestante == Config.get().minutosTregua * 1200, "Duración de la tregua");

		Eventos.terminar(server);
		Eventos.tick(server);
		h.assertFalse(Eventos.treguaActiva(), "La tregua debe terminar");
		h.assertTrue(level.addFreshEntity(EntityTypes.ZOMBIE.create(level, EntitySpawnReason.NATURAL)), "Después de la tregua vuelven");
		Calendario.fijarDia(server, 0);
		jugador.discard();
		h.succeed();
	}
}
