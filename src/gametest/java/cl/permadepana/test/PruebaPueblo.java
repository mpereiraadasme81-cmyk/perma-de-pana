package cl.permadepana.test;

import cl.permadepana.PermaDePana;
import cl.permadepana.nidavellir.EnanoHerrero;
import cl.permadepana.nidavellir.EnanoMinero;
import cl.permadepana.nidavellir.Nidavellir;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;

/** Visita el pueblo enano: revisa que exista, sus habitantes, sus cofres y que dentro no aparezcan monstruos. */
public class PruebaPueblo implements FabricClientGameTest {
	/** x, y, z, giro e inclinación de cada captura, desde el centro del pueblo. */
	private static final double[][] VISTAS = {
		{0, 21, 30, 180, 35}, {16, 3, -5, 0, 0}, {27, 3, -3, 0, 0}, {-16, 3, -5, 0, 0}, {21, 4, -2, 25, 5}, {-22, 4, -2, 0, 0}, {-30, 16, 18, 215, 30}, {5, 14, -4, 215, 25},
		{14, 2.6, 5.2, -35, 12}, {18.3, 2, 8.6, 55, 15}, {25, 2.6, 5.2, -35, 12}, {29.3, 2, 8.6, 55, 15}, {-14, 2.6, 5.2, 35, 12}, {-18.3, 2, 8.6, -55, 15}, {16, 6, 7.5, 0, 20}, {-21, 5, 2, 180, 5},
		{0, 4, 33, 0, 0}, {0, 8, 60, 180, 10}, {-12, 2, 24, 180, 0}, {23, 3, 14, 100, 0}, {-14, 5, -17, 180, 0}
	};

	private static void comprobar(boolean condicion, String mensaje) {
		if (!condicion) {
			throw new AssertionError(mensaje);
		}
	}

	private static void capturar(ClientGameTestContext contexto, TestSingleplayerContext partida, BlockPos centro, int i, String prefijo) {
		double[] v = VISTAS[i];
		partida.getServer().runCommand("execute in perma_de_pana:nidavellir run tp @p " + (centro.getX() + 0.5 + v[0]) + " " + (centro.getY() + v[1]) + " " + (centro.getZ() + 0.5 + v[2]) + " " + v[3] + " " + v[4]);
		contexto.waitTicks(15);
		partida.getConnection().waitForChunksRender();
		contexto.takeScreenshot(prefijo + (char)('a' + i));
	}

	@Override
	public void runTest(ClientGameTestContext contexto) {
		this.visitar(contexto, "1", "pueblo_", true);
		this.visitar(contexto, "2026", "pueblo2_", false);
	}

	private void visitar(ClientGameTestContext contexto, String semilla, String prefijo, boolean completa) {
		try (TestSingleplayerContext partida = contexto.worldBuilder().adjustSettings(ajustes -> {
			ajustes.setGenerateStructures(true);
			ajustes.setSeed(semilla);
		}).create()) {
			TestServerContext servidor = partida.getServer();
			servidor.runCommand("gamerule spawn_mobs true");
			servidor.runCommand("difficulty hard");
			servidor.runCommand("gamemode spectator @p");
			BlockPos centro = servidor.computeOnServer(s -> {
				ServerLevel mundo = s.getLevel(Nidavellir.DIMENSION);
				var pueblo = mundo.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, PermaDePana.id("pueblo_enano")));
				var hallado = mundo.getChunkSource().getGenerator().findNearestMapStructure(mundo, HolderSet.direct(pueblo), BlockPos.ZERO, 50, false);
				comprobar(hallado != null, "No hay pueblo enano");
				mundo.getChunk(hallado.getFirst());
				var inicio = mundo.structureManager().startsForStructure(hallado.getFirst().getX() >> 4, hallado.getFirst().getZ() >> 4, pueblo.value()).getFirst();
				inicio.getPieces().forEach(pieza -> System.out.println("ALTURA pieza " + pieza.getBoundingBox()));
				var caja = inicio.getPieces().getFirst().getBoundingBox();
				// Ni el pueblo ni sus caminos pueden tener lava encima.
				inicio.getPieces().forEach(pieza -> BlockPos.betweenClosedStream(pieza.getBoundingBox()).forEach(pos ->
					comprobar(!mundo.getBlockState(pos).is(Blocks.LAVA), "Hay lava en " + pos)));
				return caja.getCenter().atY(caja.minY());
			});
			System.out.println("SALON pueblo en " + centro);
			servidor.runCommand("execute in perma_de_pana:nidavellir run tp @p " + centro.getX() + " " + (centro.getY() + 20) + " " + centro.getZ());
			contexto.waitTicks(80);
			AABB dentro = new AABB(centro).inflate(37, 0, 37).expandTowards(0, 20, 0);
			servidor.runOnServer(s -> {
				ServerLevel mundo = s.getLevel(Nidavellir.DIMENSION);
				int herreros = mundo.getEntitiesOfClass(EnanoHerrero.class, dentro).size();
				int mineros = mundo.getEntitiesOfClass(EnanoMinero.class, dentro).size();
				int cofres = 0;
				for (BlockPos pos : BlockPos.betweenClosed(centro.offset(-37, 1, -37), centro.offset(37, 8, 37))) {
					cofres += mundo.getBlockEntity(pos) instanceof ChestBlockEntity cofre && cofre.getLootTable() != null ? 1 : 0;
				}
				System.out.println("CRIATURAS herreros " + herreros + " mineros " + mineros + " cofres " + cofres);
				comprobar(herreros == 2 && mineros == 12, "Faltan enanos: " + herreros + " y " + mineros);
				comprobar(cofres == 7, "Cofres con botín: " + cofres);
			});

			servidor.runCommand("effect give @p minecraft:night_vision infinite 0 true");
			for (int i = 0; i < VISTAS.length; i++) {
				if (completa || i == 0 || i == 17) {
					capturar(contexto, partida, centro, i, prefijo);
				}
			}
			if (!completa) {
				return;
			}
			servidor.runCommand("effect clear @p minecraft:night_vision");
			for (int i : new int[] {0, 2, 4, 8}) {
				capturar(contexto, partida, centro, i, "pueblo_real_");
			}

			// Un minero encerrado en una casa abre la puerta y sale.
			BlockPos adentro = centro.offset(16, 1, 6);
			BlockPos calle = centro.offset(16, 1, 1);
			servidor.runCommand("execute in perma_de_pana:nidavellir run summon perma_de_pana:enano_minero " + adentro.getX() + " " + adentro.getY() + " " + adentro.getZ() + " {Tags:[\"puerta\"]}");
			boolean salio = false;
			for (int i = 0; i < 20 && !salio; i++) {
				salio = servidor.computeOnServer(s -> {
					ServerLevel mundo = s.getLevel(Nidavellir.DIMENSION);
					EnanoMinero enano = mundo.getEntitiesOfClass(EnanoMinero.class, dentro).stream().filter(e -> e.entityTags().contains("puerta")).findFirst().orElseThrow();
					if (enano.blockPosition().getZ() < centro.getZ() + 4) {
						enano.discard();
						return true;
					}
					enano.getNavigation().moveTo(calle.getX() + 0.5, calle.getY(), calle.getZ() + 0.5, 0.8);
					return false;
				});
				contexto.waitTicks(20);
			}
			comprobar(salio, "Los enanos no abren las puertas");

			// Con un jugador cerca aparecen elfos en las cavernas, pero no dentro del pueblo, y los enanos siguen vivos.
			servidor.runCommand("gamemode creative @p");
			servidor.runCommand("execute in perma_de_pana:nidavellir run tp @p " + centro.getX() + " " + (centro.getY() + 1) + " " + (centro.getZ() + 5));
			contexto.waitTicks(600);
			servidor.runOnServer(s -> {
				ServerLevel mundo = s.getLevel(Nidavellir.DIMENSION);
				int monstruos = mundo.getEntitiesOfClass(Monster.class, dentro).size();
				int afuera = mundo.getEntitiesOfClass(Monster.class, dentro.inflate(90)).size();
				int herreros = mundo.getEntitiesOfClass(EnanoHerrero.class, dentro).size();
				int mineros = mundo.getEntitiesOfClass(EnanoMinero.class, dentro).size();
				System.out.println("CRIATURAS dentro " + monstruos + ", en total " + afuera + ", enanos " + herreros + " + " + mineros);
				comprobar(afuera > 0, "No aparecen elfos en las cavernas");
				comprobar(monstruos == 0, "Hay monstruos dentro del pueblo: " + monstruos);
				comprobar(herreros + mineros == 14, "Se perdieron enanos");
			});
		}
	}
}
