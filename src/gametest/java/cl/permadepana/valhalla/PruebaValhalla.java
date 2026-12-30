package cl.permadepana.valhalla;

import cl.permadepana.PermaDePana;
import cl.permadepana.Tormenta;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.world.entity.Display;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.apache.commons.lang3.function.FailableFunction;

/** En un mundo Hardcore: muere, llega a Valhalla, cae en la arena, pierde un duelo, gana otro y vuelve a la vida. */
public class PruebaValhalla implements FabricClientGameTest {
	private static final int HORA = Tormenta.TICKS_POR_MUERTE;

	private ClientGameTestContext contexto;
	private TestServerContext servidor;

	private static void comprobar(boolean condicion, String mensaje) {
		if (!condicion) {
			throw new AssertionError(mensaje);
		}
	}

	private <T> T jugador(FailableFunction<ServerPlayer, T, RuntimeException> funcion) {
		return this.servidor.computeOnServer(s -> funcion.apply(s.getPlayerList().getPlayers().getFirst()));
	}

	private boolean en(ResourceKey<Level> dimension) {
		return this.jugador(j -> j.level().dimension() == dimension);
	}

	private boolean enSalon() {
		return this.jugador(j -> j.level().dimension() == Valhalla.DIMENSION && j.position().distanceTo(Construccion.LLEGADA) < 2 && j.getHealth() == j.getMaxHealth());
	}

	private int cuantos(Item item) {
		return this.jugador(j -> j.getInventory().countItem(item));
	}

	private int horasDeTormenta() {
		return this.servidor.computeOnServer(s -> (Tormenta.de(s).restante() + HORA - 1) / HORA);
	}

	private List<GuerreroDeOdin> guerreros() {
		return this.servidor.computeOnServer(s -> Valhalla.nivel(s).getEntitiesOfClass(GuerreroDeOdin.class, new AABB(-2000, 0, -2000, 2000, 256, 2000)));
	}

	private void foto(String nombre, String posicion, String hacia) {
		this.servidor.runCommand("gamemode spectator @a");
		this.servidor.runCommand("execute in perma_de_pana:valhalla run tp @a " + posicion + " facing " + hacia);
		this.contexto.waitTicks(100);
		this.contexto.getInput().pressKey(opciones -> opciones.keyToggleGui);
		this.contexto.waitTicks(2);
		this.contexto.takeScreenshot(nombre);
		this.contexto.getInput().pressKey(opciones -> opciones.keyToggleGui);
		this.servidor.runCommand("gamemode adventure @a");
	}

	private void sinEspera() {
		this.servidor.runOnServer(s -> Muertos.de(s).castigar(s.getPlayerList().getPlayers().getFirst().getUUID(), -Muertos.ESPERA));
	}

	private void tocarCampana() {
		this.servidor.runCommand("execute in perma_de_pana:valhalla run tp @a 0.5 65 -49.5 180 10");
		this.contexto.waitTicks(20);
		this.contexto.getInput().lookAt(Construccion.CAMPANA);
		this.contexto.waitTicks(3);
		this.contexto.getInput().pressKey(opciones -> opciones.keyUse);
		this.contexto.waitTicks(20);
	}

	private void morir() {
		this.servidor.runCommand("kill @p");
		this.contexto.waitForScreen(DeathScreen.class);
		this.contexto.waitTicks(30);
		this.contexto.takeScreenshot("valhalla_pantalla_de_muerte");
		this.contexto.clickScreenButton("Ir a Valhalla");
		this.contexto.waitTicks(60);
	}

	@Override
	public void runTest(ClientGameTestContext contexto) {
		this.contexto = contexto;
		TestWorldSave mundo;
		try (TestSingleplayerContext partida = contexto.worldBuilder()
			.adjustSettings(ajustes -> ajustes.setGameMode(WorldCreationUiState.SelectedGameMode.HARDCORE)).create()) {
			this.servidor = partida.getServer();
			mundo = partida.getWorldSave();
			comprobar(this.servidor.computeOnServer(s -> s.isHardcore()), "El mundo debe ser Hardcore");
			this.servidor.runCommand("gamemode survival @a");
			this.servidor.runCommand("give @p minecraft:diamond 5");
			contexto.waitTicks(80);

			this.morir();
			comprobar(this.enSalon(), "El muerto debe llegar al salón");
			comprobar(this.jugador(j -> j.gameMode.getGameModeForPlayer()) == GameType.ADVENTURE, "Debe llegar en modo aventura, no espectador");
			comprobar(this.cuantos(Items.DIAMOND) == 0, "Sus cosas quedan donde murió");
			comprobar(this.cuantos(Items.IRON_SWORD) == 1 && this.cuantos(Items.IRON_AXE) == 1, "Debe recibir su equipo");
			comprobar(this.jugador(j -> j.getOffhandItem().is(Items.SHIELD)), "Debe recibir su escudo");
			comprobar(this.horasDeTormenta() == 1, "La muerte debe sumar una hora de tormenta");
			contexto.takeScreenshot("valhalla_llegada");
			comprobar(contexto.computeOnClient(c -> c.level.getRainLevel(1.0F)) == 0.0F, "En Valhalla no llueve");
			contexto.waitTicks(100);

			this.servidor.runCommand("execute in perma_de_pana:valhalla run summon minecraft:text_display 0.5 68.2 -27.5");
			contexto.runOnClient(c -> c.options.renderDistance().set(12));
			this.foto("valhalla_afuera", "60 100 70", "0 74 -10");
			this.foto("valhalla_salon", "0.5 70 19", "0.5 72 -38");
			this.foto("valhalla_trono", "0.5 68.5 -40", "0.5 72 -70");
			this.foto("valhalla_tesoro", "4 69 -46", "20 67 -68");
			this.foto("valhalla_lateral", "18 68 18", "17 70 -40");
			this.foto("valhalla_entrada", "0.5 68 42", "0.5 78 20");
			this.foto("valhalla_arena", "0.5 78 24", "0.5 64 56");

			contexto.runOnClient(c -> c.options.renderDistance().set(5));
			comprobar(this.servidor.computeOnServer(s -> Valhalla.nivel(s).getEntitiesOfClass(Display.TextDisplay.class, new AABB(-9, 60, -90, 9, 90, 30)).size()) == 1,
				"Solo debe quedar el cartel de la campana actual");

			// En el salón no hay daño; en la arena sí, y caer devuelve al salón sin contar como muerte.
			this.servidor.runCommand("execute in perma_de_pana:valhalla run tp @a 0.5 65 0.5");
			contexto.waitTicks(20);
			this.servidor.runCommand("damage @p 5 minecraft:generic");
			comprobar(this.jugador(j -> j.getHealth()) == 20.0F, "El salón debe ser seguro");
			this.servidor.runCommand("execute in perma_de_pana:valhalla run tp @a 0.5 65 54.5");
			contexto.waitTicks(20);
			this.servidor.runCommand("damage @p 5 minecraft:generic");
			comprobar(this.jugador(j -> j.getHealth()) < 20.0F, "En la arena debe haber daño");
			contexto.waitTicks(20);
			this.servidor.runCommand("damage @p 100 minecraft:generic");
			contexto.waitTicks(20);
			comprobar(this.enSalon(), "Al caer en la arena debe reaparecer en el salón");
			comprobar(this.horasDeTormenta() == 1, "Caer en Valhalla no cuenta como muerte");
			comprobar(this.cuantos(Items.IRON_SWORD) == 1, "El equipo no debe duplicarse");

			this.servidor.runCommand("execute in perma_de_pana:valhalla run tp @a 70 40 0");
			contexto.waitTicks(60);
			comprobar(this.enSalon(), "Al caer de la isla debe volver al salón");

			// Primer duelo: se queda quieto y el guerrero lo derrota.
			this.tocarCampana();
			comprobar(this.jugador(j -> Construccion.enZonaDeDuelos(j.position())), "La campana debe llevar al duelo");
			contexto.waitTicks(50);
			comprobar(this.guerreros().size() == 1, "Debe aparecer un guerrero");
			contexto.waitTicks(30);
			contexto.takeScreenshot("valhalla_duelo");
			int ticks = this.servidor.waitFor(s -> s.getPlayerList().getPlayers().getFirst().position().distanceTo(Construccion.LLEGADA) < 2, 1200);
			PermaDePana.LOGGER.info("El guerrero venció a un jugador quieto en {} ticks", ticks);
			contexto.waitTicks(20);
			comprobar(this.enSalon() && this.guerreros().isEmpty(), "Al perder debe volver al salón y el guerrero irse");
			comprobar(this.horasDeTormenta() == 1, "Perder el duelo no cuenta como muerte");
			this.tocarCampana();
			comprobar(this.jugador(j -> !Construccion.enZonaDeDuelos(j.position())), "Debe esperar para reintentar");
			this.sinEspera();

			// Segundo duelo: se sale a la mitad.
			this.tocarCampana();
			contexto.waitTicks(80);
			comprobar(this.guerreros().size() == 1, "Debe poder reintentar después de la espera");
		}

		try (TestSingleplayerContext partida = mundo.open()) {
			this.servidor = partida.getServer();
			contexto.waitTicks(80);
			comprobar(this.enSalon(), "Si se sale a mitad del duelo, al volver debe estar en el salón");
			comprobar(this.guerreros().isEmpty(), "El guerrero no debe quedar guardado");

			comprobar(this.jugador(j -> Muertos.de(j.level().getServer()).espera(j.getUUID(), j.level().getGameTime())) > 0, "Salirse a mitad del duelo cuenta como derrota");
			this.sinEspera();

			// Tercer duelo: lo enfurece, ve el golpe al suelo y lo vence.
			this.tocarCampana();
			contexto.waitTicks(60);
			comprobar(this.guerreros().size() == 1, "Debe aparecer un guerrero nuevo");
			this.servidor.runCommand("effect give @p minecraft:resistance 60 4 true");
			this.servidor.runCommand("damage @e[type=perma_de_pana:guerrero_de_odin,limit=1] 90 minecraft:generic_kill");
			comprobar(this.guerreros().getFirst().furioso(), "Bajo la mitad de la vida debe enfurecerse");
			this.servidor.waitFor(s -> this.avisando(s), 400);
			contexto.waitTicks(10);
			contexto.takeScreenshot("valhalla_golpe_al_suelo");
			this.servidor.runCommand("damage @e[type=perma_de_pana:guerrero_de_odin,limit=1] 500 minecraft:player_attack by @p");
			contexto.waitTicks(60);
			comprobar(this.en(Level.OVERWORLD), "Al vencer debe volver al mundo");
			comprobar(this.jugador(j -> j.gameMode.getGameModeForPlayer()) == GameType.SURVIVAL, "Debe volver en supervivencia");
			comprobar(this.jugador(j -> !Valhalla.esMuerto(j)), "Ya no está muerto");
			comprobar(this.cuantos(Items.IRON_SWORD) + this.cuantos(Items.IRON_AXE) + this.cuantos(Items.SHIELD) + this.cuantos(Items.IRON_CHESTPLATE) == 0, "El equipo de Valhalla no sale de ahí");
			contexto.takeScreenshot("valhalla_vuelta");

			this.morir();
			comprobar(this.enSalon(), "Si vuelve a morir, vuelve a Valhalla");
			comprobar(this.horasDeTormenta() == 2, "La segunda muerte suma otra hora");
		}
	}

	private boolean avisando(MinecraftServer s) {
		return Valhalla.nivel(s).getEntitiesOfClass(GuerreroDeOdin.class, new AABB(-2000, 0, -2000, 2000, 256, 2000)).stream().anyMatch(GuerreroDeOdin::avisando);
	}
}
