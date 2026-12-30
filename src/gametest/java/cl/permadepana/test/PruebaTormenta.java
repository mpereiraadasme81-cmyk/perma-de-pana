package cl.permadepana.test;

import cl.permadepana.Tormenta;
import cl.permadepana.test.mixin.HudAccessor;
import cl.permadepana.valhalla.Revivir;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Muere dos veces, duerme, reinicia el mundo y espera el final de la tormenta. */
public class PruebaTormenta implements FabricClientGameTest {
	private static final int HORA = 72000;

	private static void comprobar(boolean condicion, String mensaje) {
		if (!condicion) {
			throw new AssertionError(mensaje);
		}
	}

	private static int restante(TestServerContext servidor) {
		return servidor.computeOnServer(s -> Tormenta.de(s).restante());
	}

	private static void comprobarRestante(TestServerContext servidor, int esperado) {
		int restante = restante(servidor);
		comprobar(restante <= esperado && restante > esperado - 1000, "Quedan " + restante + " ticks, se esperaban cerca de " + esperado);
	}

	private static boolean truena(TestServerContext servidor) {
		return servidor.computeOnServer(s -> s.overworld().isThundering() && s.overworld().isRaining());
	}

	/** Lo que el cliente ve sobre la hotbar, o vacío si no hay nada. */
	private static String texto(ClientGameTestContext contexto) {
		return contexto.computeOnClient(c -> {
			HudAccessor hud = (HudAccessor)c.gui.hud;
			return hud.perma$tiempoDelTexto() > 0 ? hud.perma$texto().getString() : "";
		});
	}

	private static void comprobarTexto(ClientGameTestContext contexto, String patron) {
		String texto = texto(contexto);
		comprobar(texto.matches(patron), "Sobre la hotbar dice '" + texto + "', se esperaba " + patron);
	}

	@Override
	public void runTest(ClientGameTestContext contexto) {
		TestWorldSave mundo;
		try (TestSingleplayerContext partida = contexto.worldBuilder().create()) {
			TestServerContext servidor = partida.getServer();
			mundo = partida.getWorldSave();
			servidor.runCommand("gamerule immediate_respawn true");
			// Los mundos de prueba traen el tiempo y el clima detenidos.
			servidor.runCommand("gamerule advance_time true");
			servidor.runCommand("gamerule advance_weather true");
			servidor.runCommand("gamemode survival @a");
			contexto.waitTicks(80);
			comprobar(restante(servidor) == 0, "No hay tormenta antes de la primera muerte");
			comprobarTexto(contexto, "");

			servidor.runCommand("kill @p");
			contexto.waitTicks(20);
			Revivir.alJugador(servidor);
			contexto.waitTicks(110);
			comprobar(truena(servidor), "La muerte debe traer una tormenta");
			comprobarRestante(servidor, HORA);
			comprobarTexto(contexto, "Hræsvelgr: 0:59:\\d\\d");
			contexto.takeScreenshot("tormenta");

			servidor.runCommand("kill @p");
			contexto.waitTicks(10);
			comprobarRestante(servidor, 2 * HORA);
			comprobarTexto(contexto, "Hræsvelgr: 1:59:\\d\\d");
			contexto.takeScreenshot("tormenta_dos_muertes");

			Revivir.alJugador(servidor);
			contexto.waitTicks(20);
			servidor.runCommand("title @a actionbar \"Aviso del juego\"");
			contexto.waitTicks(40);
			comprobarTexto(contexto, "Aviso del juego");
			contexto.waitTicks(50);
			comprobarTexto(contexto, "Hræsvelgr: 1:59:\\d\\d");

			servidor.runCommand("weather clear");
			contexto.waitTicks(110);
			comprobar(truena(servidor), "El comando de clima no debe quitarla");

			servidor.runCommand("time set midnight");
			servidor.runCommand("execute at @p run setblock ~ ~ ~ minecraft:red_bed");
			servidor.runOnServer(s -> {
				ServerPlayer jugador = s.getPlayerList().getPlayers().getFirst();
				ServerLevel level = jugador.level();
				BlockPos pos = jugador.blockPosition();
				BlockState cama = level.getBlockState(pos);
				AbstractBedBlock bloque = (AbstractBedBlock)cama.getBlock();
				jugador.startSleepInBed(bloque, cama, bloque.getBedRule(level, pos), pos)
					.ifLeft(problema -> { throw new AssertionError("No pudo dormir: " + problema); });
			});
			contexto.waitTicks(130);
			long hora = servidor.computeOnServer(s -> s.overworld().getOverworldClockTime() % 24000);
			comprobar(hora < 1000, "Dormir debe pasar la noche; la hora es " + hora);
			comprobar(truena(servidor), "Dormir no debe quitar la tormenta");
			comprobarRestante(servidor, 2 * HORA);
		}

		try (TestSingleplayerContext partida = mundo.open()) {
			TestServerContext servidor = partida.getServer();
			comprobarRestante(servidor, 2 * HORA);
			contexto.waitTicks(20);
			comprobarTexto(contexto, "Hræsvelgr: 1:59:\\d\\d");
			servidor.runOnServer(s -> Tormenta.de(s).fijarRestante(20));
			contexto.waitTicks(150);
			comprobar(restante(servidor) == 0 && !truena(servidor), "La tormenta debe terminar al acabarse el tiempo");
			comprobarTexto(contexto, "");
		}
	}
}
