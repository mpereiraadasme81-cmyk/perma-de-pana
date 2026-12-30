package cl.permadepana.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;

/** Hace clic en un aldeano con ofertas y en un comerciante errante: solo el segundo debe abrir el tradeo. */
public class PruebaAldeanos implements FabricClientGameTest {
	private static final String OFERTAS = "Offers:{Recipes:[{buy:{id:\"minecraft:dirt\",count:1},sell:{id:\"minecraft:diamond\",count:1},maxUses:10}]}";

	private static boolean tradeoAbierto(ClientGameTestContext contexto) {
		return contexto.computeOnClient(c -> c.gui.screen() instanceof MerchantScreen);
	}

	@Override
	public void runTest(ClientGameTestContext contexto) {
		try (TestSingleplayerContext partida = contexto.worldBuilder().create()) {
			var servidor = partida.getServer();
			servidor.runCommand("gamemode survival @a");
			servidor.runCommand("execute as @p at @s run tp @s ~ ~ ~ 0 10");
			servidor.runCommand("execute at @p run summon minecraft:villager ~ ~ ~2 {NoAI:1b,Rotation:[180f,0f],"
				+ "VillagerData:{profession:\"minecraft:cleric\",level:2,type:\"minecraft:plains\"}," + OFERTAS + "}");
			contexto.waitTicks(40);

			contexto.getInput().pressKey(opciones -> opciones.keyUse);
			contexto.waitTicks(10);
			contexto.takeScreenshot("aldeano");
			if (tradeoAbierto(contexto)) {
				throw new AssertionError("El aldeano no debe tradear");
			}
			int negando = servidor.computeOnServer(s -> {
				Villager aldeano = s.overworld().getEntities(EntityTypes.VILLAGER, v -> true).getFirst();
				if (aldeano.getOffers().isEmpty() || aldeano.isTrading()) {
					throw new AssertionError("El aldeano de la prueba debe tener ofertas y no estar tradeando");
				}
				return aldeano.getUnhappyCounter();
			});
			if (negando <= 0) {
				throw new AssertionError("El aldeano debe negarse; puede que el clic no le haya llegado");
			}

			servidor.runCommand("tp @e[type=minecraft:villager] ~ -200 ~");
			servidor.runCommand("execute at @p run summon minecraft:wandering_trader ~ ~ ~2 {NoAI:1b," + OFERTAS + "}");
			contexto.waitTicks(40);
			contexto.getInput().pressKey(opciones -> opciones.keyUse);
			contexto.waitTicks(10);
			if (!tradeoAbierto(contexto)) {
				throw new AssertionError("El comerciante errante debe seguir vendiendo");
			}
		}
	}
}
