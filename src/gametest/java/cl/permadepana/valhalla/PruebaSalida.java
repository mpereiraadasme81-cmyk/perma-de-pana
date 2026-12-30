package cl.permadepana.valhalla;

import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.minecraft.world.phys.AABB;

/** Se desconecta de un servidor dedicado en pleno duelo, varias veces: el servidor sigue y cuenta como derrota. */
public class PruebaSalida implements FabricClientGameTest {
	private static final int VECES = 4;

	private static void comprobar(boolean condicion, String mensaje) {
		if (!condicion) {
			throw new AssertionError(mensaje);
		}
	}

	@Override
	public void runTest(ClientGameTestContext contexto) {
		try (TestDedicatedServerContext servidor = contexto.worldBuilder().createServer()) {
			servidor.runCommand("gamerule immediate_respawn true");
			for (int vez = 0; vez < VECES; vez++) {
				UUID jugador;
				try (TestDedicatedServerConnection conexion = servidor.connect()) {
					conexion.waitForChunksDownload();
					jugador = servidor.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getUUID());
					contexto.waitTicks(20);
					if (vez == 0) {
						servidor.runCommand("kill @p");
						contexto.waitTicks(60);
					}
					comprobar(servidor.computeOnServer(s -> Construccion.enZonaDeDuelos(s.getPlayerList().getPlayers().getFirst().position())) == false,
						"Al volver no debe seguir en el duelo");
					servidor.runOnServer(s -> {
						Muertos.de(s).castigar(jugador, -Muertos.ESPERA);
						Valhalla.retar(s.getPlayerList().getPlayers().getFirst());
					});
					contexto.waitTicks(75);
					comprobar(guerreros(servidor) == 1, "Debe aparecer un guerrero");
				}
				contexto.waitTicks(20);
				comprobar(guerreros(servidor) == 0, "El guerrero debe irse con el jugador");
				comprobar(servidor.computeOnServer(s -> Muertos.de(s).espera(jugador, s.overworld().getGameTime())) > 0, "Salirse cuenta como derrota");
			}
		}
	}

	private static int guerreros(TestDedicatedServerContext servidor) {
		return servidor.computeOnServer(s -> Valhalla.nivel(s).getEntitiesOfClass(GuerreroDeOdin.class, new AABB(19000, 0, -200, 22000, 256, 200)).size());
	}
}
