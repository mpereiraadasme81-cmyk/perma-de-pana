package cl.permadepana.test;

import cl.permadepana.nidavellir.EnanoHerrero;
import cl.permadepana.nidavellir.ElfoOscuro;
import cl.permadepana.nidavellir.Nidavellir;
import cl.permadepana.nidavellir.PortalNidavellir;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Construye el portal, viaja a Nidavellir y vuelve, visita un salón enano y espera a que aparezcan elfos oscuros. */
public class PruebaDimension implements FabricClientGameTest {
	private static void comprobar(boolean condicion, String mensaje) {
		if (!condicion) {
			throw new AssertionError(mensaje);
		}
	}

	private static ServerPlayer jugador(net.minecraft.server.MinecraftServer servidor) {
		return servidor.getPlayerList().getPlayers().getFirst();
	}

	private static String criaturas(ServerPlayer jugador) {
		java.util.Map<String, Integer> cuenta = new java.util.TreeMap<>();
		jugador.level().getAllEntities().forEach(e -> cuenta.merge(e.getType().toShortString(), 1, Integer::sum));
		return " " + cuenta;
	}

	private static void esperar(ClientGameTestContext contexto, TestServerContext servidor, int ticks, String mensaje, Predicate<ServerPlayer> condicion) {
		for (int i = 0; i < ticks; i++) {
			if (servidor.computeOnServer(s -> condicion.test(jugador(s)))) {
				return;
			}
			contexto.waitTick();
		}
		throw new AssertionError(mensaje + ": " + servidor.computeOnServer(s -> jugador(s).position() + " en " + jugador(s).level().dimension() + criaturas(jugador(s))));
	}

	private static void foto(ClientGameTestContext contexto, TestSingleplayerContext partida, String nombre) {
		contexto.waitTicks(20);
		partida.getConnection().waitForChunksRender();
		contexto.waitTicks(10);
		contexto.takeScreenshot(nombre);
	}

	private static boolean hayPortal(TestServerContext servidor, BlockPos pos) {
		return servidor.computeOnServer(s -> s.overworld().getBlockState(pos).is(PortalNidavellir.BLOQUE));
	}

	@Override
	public void runTest(ClientGameTestContext contexto) {
		try (TestSingleplayerContext partida = contexto.worldBuilder().adjustSettings(ajustes -> ajustes.setGenerateStructures(true)).create()) {
			TestServerContext servidor = partida.getServer();
			servidor.runCommand("time set 6000");
			servidor.runCommand("gamerule spawn_mobs true");
			// Después de la regla: el juego recalcula si aparecen monstruos al cambiar la dificultad.
			servidor.runCommand("difficulty hard");
			servidor.runCommand("gamemode survival @p");
			servidor.runCommand("effect give @p minecraft:resistance infinite 4 true");

			// Portal de 2x3 en el Overworld.
			servidor.runCommand("fill 9 -60 5 12 -56 5 minecraft:deepslate_bricks");
			servidor.runCommand("fill 10 -59 5 11 -57 5 minecraft:air");
			servidor.runCommand("tp @p 11 -60 1 0 -5");
			servidor.runCommand("give @p minecraft:gold_ingot 2");
			contexto.waitTicks(10);
			BlockPos dentro = new BlockPos(10, -59, 5);
			servidor.runOnServer(s -> {
				ServerPlayer j = jugador(s);
				j.gameMode.useItemOn(j, j.level(), j.getMainHandItem(), InteractionHand.MAIN_HAND,
					new BlockHitResult(Vec3.atCenterOf(dentro.below()), Direction.UP, dentro.below(), false));
			});
			comprobar(hayPortal(servidor, dentro) && hayPortal(servidor, new BlockPos(11, -57, 5)), "El portal no se activa");
			comprobar(servidor.computeOnServer(s -> jugador(s).getMainHandItem().getCount() == 1), "No gastó un lingote");
			foto(contexto, partida, "portal");

			// Ida.
			servidor.runCommand("tp @p 11 -59 5.5");
			esperar(contexto, servidor, 400, "No viaja a Nidavellir", j -> j.level().dimension() == Nidavellir.DIMENSION);
			foto(contexto, partida, "llegada");
			comprobar(servidor.computeOnServer(s -> !jugador(s).isInWall() && !jugador(s).isInLava() && jugador(s).level().getBlockState(jugador(s).blockPosition()).is(PortalNidavellir.BLOQUE)), "Llega mal parado");
			Vec3 llegada = servidor.computeOnServer(s -> jugador(s).position());

			// Vuelta por el mismo portal.
			servidor.runCommand("execute in perma_de_pana:nidavellir run tp @p " + llegada.x + " " + (llegada.y + 8) + " " + (llegada.z + 6));
			servidor.runCommand("gamemode spectator @p");
			contexto.waitTicks(320);
			servidor.runCommand("gamemode survival @p");
			servidor.runCommand("execute in perma_de_pana:nidavellir run tp @p " + llegada.x + " " + llegada.y + " " + llegada.z);
			esperar(contexto, servidor, 400, "No vuelve al Overworld", j -> j.level().dimension() == Level.OVERWORLD);
			comprobar(servidor.computeOnServer(s -> jugador(s).blockPosition().closerThan(dentro, 3)), "No vuelve al portal original");
			servidor.runCommand("gamemode spectator @p");
			servidor.runCommand("setblock 9 -58 5 minecraft:air");
			contexto.waitTicks(5);
			comprobar(!hayPortal(servidor, dentro) && !hayPortal(servidor, new BlockPos(11, -57, 5)), "El portal no se apaga al romper el marco");

			// Salón enano.
			BlockPos salon = servidor.computeOnServer(s -> {
				ServerLevel mundo = s.getLevel(Nidavellir.DIMENSION);
				var salones = mundo.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, cl.permadepana.PermaDePana.id("salon_enano")));
				var hallado = mundo.getChunkSource().getGenerator().findNearestMapStructure(mundo, net.minecraft.core.HolderSet.direct(salones), BlockPos.ZERO, 30, false);
				comprobar(hallado != null, "No hay salones enanos");
				mundo.getChunk(hallado.getFirst());
				var pieza = mundo.structureManager().startsForStructure(hallado.getFirst().getX() >> 4, hallado.getFirst().getZ() >> 4, salones.value()).getFirst().getPieces().getFirst();
				var caja = pieza.getBoundingBox();
				Direction hacia = pieza.getOrientation();
				BlockPos centro = caja.getCenter();
				System.out.println("SALON " + caja + " " + hacia);
				return centro.atY(caja.minY());
			});
			servidor.runCommand("effect give @p minecraft:night_vision infinite 0 true");
			servidor.runCommand("execute in perma_de_pana:nidavellir run tp @p " + salon.getX() + " " + (salon.getY() + 5) + " " + salon.getZ() + " 0 5");
			contexto.waitTicks(40);
			comprobar(servidor.computeOnServer(s -> jugador(s).level().getEntitiesOfClass(EnanoHerrero.class, jugador(s).getBoundingBox().inflate(40)).size() == 1), "El salón no tiene un herrero");
			for (int giro = 0; giro < 360; giro += 90) {
				servidor.runCommand("execute as @p at @s run tp @s ~ ~ ~ " + giro + " 8");
				foto(contexto, partida, "salon_" + giro);
			}
			servidor.runCommand("execute as @p at @s run tp @s ~26 ~14 ~26 135 25");
			foto(contexto, partida, "salon_fuera");

			// Paisaje, con y sin visión nocturna, y proporción de aire.
			double aire = servidor.computeOnServer(s -> {
				ServerLevel mundo = s.getLevel(Nidavellir.DIMENSION);
				int vacios = 0;
				int total = 0;
				for (int x = -64; x < 64; x += 8) {
					for (int z = -64; z < 64; z += 8) {
						for (int y = 38; y < 180; y += 4) {
							total++;
							if (mundo.getBlockState(new BlockPos(x, y, z)).isAir()) {
								vacios++;
							}
						}
					}
				}
				return (double)vacios / total;
			});
			System.out.println("AIRE " + aire);
			int[][] puntos = {{0, 0}, {160, 40}, {-120, 200}};
			for (int i = 0; i < puntos.length; i++) {
				int x = puntos[i][0];
				int z = puntos[i][1];
				int alto = servidor.computeOnServer(s -> {
					ServerLevel mundo = s.getLevel(Nidavellir.DIMENSION);
					int mejor = 0;
					int racha = 0;
					int fin = 60;
					for (int y = 34; y < 180; y++) {
						racha = mundo.getBlockState(new BlockPos(x, y, z)).isAir() ? racha + 1 : 0;
						if (racha > mejor) {
							mejor = racha;
							fin = y;
						}
					}
					System.out.println("ALTURA LIBRE " + mejor);
					return fin - mejor / 2;
				});
				servidor.runCommand("execute in perma_de_pana:nidavellir run tp @p " + x + " " + alto + " " + z + " " + (i * 100) + " 12");
				foto(contexto, partida, "paisaje_" + i);
				servidor.runCommand("effect clear @p minecraft:night_vision");
				foto(contexto, partida, "paisaje_oscuro_" + i);
				servidor.runCommand("effect give @p minecraft:night_vision infinite 0 true");
			}

			// Aparición natural de elfos.
			servidor.runCommand("gamemode creative @p");
			servidor.runCommand("execute in perma_de_pana:nidavellir run tp @p " + salon.getX() + " " + (salon.getY() + 2) + " " + salon.getZ());
			esperar(contexto, servidor, 1200, "No aparecen elfos oscuros", j -> !j.level().getEntitiesOfClass(ElfoOscuro.class, j.getBoundingBox().inflate(128)).isEmpty());
			contexto.waitTicks(200);
			System.out.println("CRIATURAS " + servidor.computeOnServer(s -> criaturas(jugador(s))));
		}
	}
}
