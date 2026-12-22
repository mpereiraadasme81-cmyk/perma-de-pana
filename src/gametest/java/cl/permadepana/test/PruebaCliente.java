package cl.permadepana.test;

import cl.permadepana.client.CieloRojo;
import cl.permadepana.contenido.Contenido;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;

/** Entra con un cliente real a un servidor dedicado y toma capturas. */
public class PruebaCliente implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext contexto) {
		try (TestDedicatedServerContext servidor = contexto.worldBuilder().createServer(); TestDedicatedServerConnection conexion = servidor.connect()) {
			conexion.waitForChunksDownload();
			servidor.runCommand("gamemode creative @a");
			servidor.runCommand("perma dia 5");
			contexto.waitTicks(30);
			contexto.takeScreenshot("dia5");

			servidor.runCommand("time set noon");
			servidor.runCommand("execute as @p at @s run tp @s ~ ~ ~ 0 5");
			servidor.runCommand("execute at @p run summon perma_de_pana:famelico ~ ~ ~3 {NoAI:1b,Rotation:[180f,0f]}");
			servidor.runCommand("give @p perma_de_pana:racion 3");
			servidor.runCommand("effect give @p perma_de_pana:saciedad 600");
			conexion.waitForClientboundEntityUpdates(Contenido.FAMELICO);
			contexto.waitTicks(100);
			contexto.takeScreenshot("famelico");

			servidor.runCommand("kill @e[type=perma_de_pana:famelico]");
			servidor.runCommand("perma evento luna");
			contexto.waitTicks(20);
			servidor.runCommand("time set 17000");
			servidor.runCommand("execute as @p at @s run tp @s ~ ~ ~ -90 -65");
			contexto.waitTicks(220);
			if (contexto.computeOnClient(cliente -> CieloRojo.intensidad(1)) < 1) {
				throw new AssertionError("El cliente no recibió la luna de sangre");
			}
			contexto.takeScreenshot("luna_de_sangre");
			servidor.runCommand("execute as @p at @s run tp @s ~ ~ ~ -90 0");
			contexto.waitTicks(20);
			contexto.takeScreenshot("luna_horizonte");
		}
	}
}
