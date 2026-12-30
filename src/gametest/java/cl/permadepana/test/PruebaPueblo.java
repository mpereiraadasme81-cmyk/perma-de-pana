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
		{0, 21, 30, 180, 35}, {24, 18, 24, 135, 30}, {-24, 18, 24, -135, 30}, {2, 6, 9, 160, 0}, {0, 3, -12, 180, 0}, {0, 4, -19, 180, 5}, {0, 5, -31, 0, 10},
		{22, 3, 1, 180, 0}, {22, 3, -5, 180, 5}, {-21, 3, 1, 180, 0}, {-19, 4, -6, 160, 15}, {16, 3, 0, 0, 0}, {15, 3, 6, -20, 15}, {5, 3, 19, -90, 5},
		{-12, 7, 12, 45, 25}, {20, 3, 12, 0, 0}, {0, 4, 33, 0, 0}, {0, 8, 60, 180, 10}, {60, 8, 0, 90, 10}, {-60, 8, 0, -90, 10}, {0, 5, 48, 180, -20}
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
				for (BlockPos pos : BlockPos.betweenClosed(centro.offset(-37, 1, -37), centro.offset(37, 4, 37))) {
					cofres += mundo.getBlockEntity(pos) instanceof ChestBlockEntity cofre && cofre.getLootTable() != null ? 1 : 0;
				}
				System.out.println("CRIATURAS herreros " + herreros + " mineros " + mineros + " cofres " + cofres);
				comprobar(herreros == 2 && mineros == 12, "Faltan enanos: " + herreros + " y " + mineros);
				comprobar(cofres == 7, "Cofres con botín: " + cofres);
			});

			servidor.runCommand("effect give @p minecraft:night_vision infinite 0 true");
			for (int i = 0; i < VISTAS.length; i++) {
				if (completa || i == 0 || i >= 16) {
					capturar(contexto, partida, centro, i, prefijo);
				}
			}
			if (!completa) {
				return;
			}
			servidor.runCommand("effect clear @p minecraft:night_vision");
			for (int i : new int[] {0, 1, 3, 5}) {
				capturar(contexto, partida, centro, i, "pueblo_real_");
			}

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
