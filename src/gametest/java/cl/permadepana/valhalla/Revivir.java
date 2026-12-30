package cl.permadepana.valhalla;

import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;

/** Para las pruebas que necesitan morir varias veces en el mundo normal. */
public final class Revivir {
	private Revivir() {
	}

	public static void alJugador(TestServerContext servidor) {
		servidor.runOnServer(s -> Valhalla.revivir(s.getPlayerList().getPlayers().getFirst()));
	}
}
