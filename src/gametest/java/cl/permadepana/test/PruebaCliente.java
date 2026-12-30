package cl.permadepana.test;

import cl.permadepana.valhalla.Revivir;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

/** Entra con un cliente real a un servidor dedicado, usa un tótem y muere de dos formas. */
public class PruebaCliente implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext contexto) {
		List<String> chat = new CopyOnWriteArrayList<>();
		ClientReceiveMessageEvents.GAME.register((mensaje, encima) -> chat.add(mensaje.getString()));

		try (TestDedicatedServerContext servidor = contexto.worldBuilder().createServer(); TestDedicatedServerConnection conexion = servidor.connect()) {
			conexion.waitForChunksDownload();
			servidor.runCommand("gamerule immediate_respawn true");
			servidor.runCommand("gamemode survival @a");
			// Un jugador recién conectado es invulnerable por unos segundos.
			contexto.waitTicks(80);

			servidor.runCommand("execute as @p at @s run tp @s -12.5 ~ 34.5");
			servidor.runCommand("item replace entity @p weapon.offhand with minecraft:totem_of_undying");
			servidor.runCommand("damage @p 100 minecraft:fall");
			contexto.waitTicks(60);
			contexto.takeScreenshot("totem");
			if (chat.stream().noneMatch(m -> m.matches(".+ poppeó un tótem en X: -13, Y: -?\\d+, Z: 34 \\(Overworld\\)"))) {
				throw new AssertionError("Falta el aviso del tótem: " + chat);
			}

			servidor.runCommand("effect clear @p");
			servidor.runCommand("damage @p 100 minecraft:fall");
			contexto.waitTicks(35);
			contexto.takeScreenshot("muerte_corta");

			Revivir.alJugador(servidor);
			contexto.waitTicks(150);
			servidor.runCommand("execute at @p run summon minecraft:zombie ~ ~ ~5 {NoAI:1b,Tags:[\"z\"],CustomName:\"Zombi con un nombre bastante largo\","
				+ "equipment:{mainhand:{id:\"minecraft:iron_sword\",components:{\"minecraft:custom_name\":\"Espada de nombre también muy largo\"}}}}");
			contexto.waitTicks(5);
			servidor.runCommand("damage @p 100 minecraft:mob_attack by @e[tag=z,limit=1]");
			contexto.waitTicks(35);
			contexto.takeScreenshot("muerte_larga");
		}
	}
}
