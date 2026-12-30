package cl.permadepana.test;

import cl.permadepana.nidavellir.ElfoGuerrero;
import cl.permadepana.nidavellir.ElfoHechicero;
import cl.permadepana.nidavellir.Enano;
import cl.permadepana.nidavellir.EnanoHerrero;
import cl.permadepana.nidavellir.EnanoMinero;
import cl.permadepana.nidavellir.OrbeOscuro;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Muestra a los cuatro NPCs y comprueba el comercio, la defensa de los enanos y los ataques de los elfos. */
public class PruebaNidavellir implements FabricClientGameTest {
	private static void comprobar(boolean condicion, String mensaje) {
		if (!condicion) {
			throw new AssertionError(mensaje);
		}
	}

	private static <T extends Entity> List<T> todos(ServerPlayer jugador, Class<T> clase) {
		return jugador.level().getEntitiesOfClass(clase, jugador.getBoundingBox().inflate(80.0));
	}

	private static void esperar(ClientGameTestContext contexto, TestServerContext servidor, int ticks, String mensaje, Predicate<ServerPlayer> condicion) {
		for (int i = 0; i < ticks; i++) {
			if (servidor.computeOnServer(s -> condicion.test(s.getPlayerList().getPlayers().getFirst()))) {
				return;
			}
			contexto.waitTick();
		}
		String estado = servidor.computeOnServer(s -> {
			ServerPlayer jugador = s.getPlayerList().getPlayers().getFirst();
			return jugador.position() + " " + todos(jugador, Mob.class).stream()
				.map(m -> m + " objetivo=" + m.getTarget() + " ticks=" + m.tickCount + (m instanceof Enano e ? " enojo hasta " + e.getPersistentAngerEndTime() + " de " + m.level().getGameTime() : "")).toList();
		});
		throw new AssertionError(mensaje + ": " + estado);
	}

	private static void limpiar(ClientGameTestContext contexto, TestServerContext servidor) {
		servidor.runCommand("kill @e[type=!player]");
		contexto.waitTicks(25);
		servidor.runCommand("kill @e[type=!player]");
		servidor.runCommand("effect give @p minecraft:instant_health 1 10");
		servidor.runCommand("tp @p 0 -60 0 0 8");
		contexto.waitTicks(12);
	}

	private static void hablarConHerrero(TestServerContext servidor) {
		servidor.runOnServer(s -> {
			ServerPlayer jugador = s.getPlayerList().getPlayers().getFirst();
			todos(jugador, EnanoHerrero.class).getFirst().interact(jugador, InteractionHand.MAIN_HAND, jugador.position());
		});
	}

	/** Pone una espada de diamante encantada en la herrería abierta y devuelve el resultado. */
	private static ItemStack mejorarEspada(ServerPlayer jugador) {
		SmithingMenu menu = (SmithingMenu)jugador.containerMenu;
		menu.getSlot(0).set(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE));
		menu.getSlot(1).set(jugador.getMainHandItem().copy());
		menu.getSlot(2).set(new ItemStack(Items.NETHERITE_INGOT));
		return menu.getSlot(3).getItem().copy();
	}

	private static void probarNetherita(ClientGameTestContext contexto, TestServerContext servidor) {
		comprobar(servidor.computeOnServer(s -> s.getRecipeManager().getRecipes().stream()
			.noneMatch(r -> r.id().identifier().toString().equals("minecraft:netherite_ingot"))), "Todavía existe la receta del lingote");
		comprobar(servidor.computeOnServer(s -> s.getRecipeManager().getRecipes().stream()
			.anyMatch(r -> r.id().identifier().toString().equals("minecraft:netherite_ingot_from_netherite_block"))), "Falta la receta para deshacer bloques");

		servidor.runCommand("item replace entity @p weapon.mainhand with minecraft:diamond_sword[enchantments={\"minecraft:sharpness\":5}]");
		ItemStack enMesa = servidor.computeOnServer(s -> {
			ServerPlayer jugador = s.getPlayerList().getPlayers().getFirst();
			jugador.openMenu(new SimpleMenuProvider((id, inv, j) -> new SmithingMenu(id, inv), Component.literal("Mesa")));
			return mejorarEspada(jugador);
		});
		comprobar(enMesa.isEmpty(), "La mesa normal todavía mejora a netherita: " + enMesa);

		servidor.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().closeContainer());
		servidor.runCommand("item replace entity @p weapon.mainhand with minecraft:diamond_sword[enchantments={\"minecraft:sharpness\":5}]");
		servidor.runCommand("summon perma_de_pana:enano_herrero 0 -60 2.5");
		contexto.waitTicks(5);
		hablarConHerrero(servidor);
		contexto.waitForScreen(SmithingScreen.class);
		ItemStack enForja = servidor.computeOnServer(s -> mejorarEspada(s.getPlayerList().getPlayers().getFirst()));
		comprobar(enForja.is(Items.NETHERITE_SWORD) && enForja.isEnchanted(), "La forja enana entrega: " + enForja);
		contexto.waitTicks(10);
		contexto.takeScreenshot("forja_netherita");
		servidor.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().closeContainer());
		contexto.waitForScreen(null);

		servidor.runCommand("clear @p");
		hablarConHerrero(servidor);
		contexto.waitForScreen(MerchantScreen.class);
		contexto.waitTicks(5);
		contexto.takeScreenshot("lingote_netherita");
		// Devolver los objetos al cerrar y quedar libre para el siguiente jugador.
		servidor.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().closeContainer());
		contexto.waitForScreen(null);
		comprobar(servidor.computeOnServer(s -> !todos(s.getPlayerList().getPlayers().getFirst(), EnanoHerrero.class).getFirst().isTrading()), "El herrero quedó ocupado");
	}

	@Override
	public void runTest(ClientGameTestContext contexto) {
		try (TestSingleplayerContext partida = contexto.worldBuilder().create()) {
			TestServerContext servidor = partida.getServer();
			servidor.runCommand("difficulty hard");
			servidor.runCommand("time set 6000");
			servidor.runCommand("gamemode survival @p");
			servidor.runCommand("attribute @p minecraft:max_health base set 400");
			servidor.runCommand("attribute @p minecraft:knockback_resistance base set 1");
			servidor.runCommand("fill -12 -61 -12 12 -61 24 minecraft:deepslate_tiles");
			limpiar(contexto, servidor);
			partida.getConnection().waitForChunksDownload();

			String[] tipos = {"enano_herrero", "enano_minero", "elfo_guerrero", "elfo_hechicero"};
			for (int giro : new int[] {180, 0}) {
				for (int i = 0; i < 4; i++) {
					servidor.runCommand("summon perma_de_pana:" + tipos[i] + " " + (2.7 - 1.8 * i) + " -60 4.5 {NoAI:1b,Silent:1b,Rotation:[" + giro + "f,0f]}");
				}
				contexto.waitTicks(10);
				contexto.takeScreenshot(giro == 180 ? "npcs_frente" : "npcs_espalda");
				limpiar(contexto, servidor);
			}

			// Comercio con el minero.
			servidor.runCommand("summon perma_de_pana:enano_minero 0 -60 2.5");
			contexto.waitTicks(5);
			servidor.runOnServer(s -> {
				ServerPlayer jugador = s.getPlayerList().getPlayers().getFirst();
				todos(jugador, EnanoMinero.class).getFirst().interact(jugador, InteractionHand.MAIN_HAND, jugador.position());
			});
			contexto.waitForScreen(MerchantScreen.class);
			contexto.waitTicks(5);
			comprobar(contexto.computeOnClient(c -> c.player.containerMenu instanceof net.minecraft.world.inventory.MerchantMenu m && m.getOffers().size() == 5), "El minero no muestra sus 5 ofertas");
			contexto.takeScreenshot("comercio");

			// Al golpearlo se cierra el comercio y también se defiende el herrero.
			servidor.runCommand("summon perma_de_pana:enano_herrero 4 -60 5");
			contexto.waitTicks(20);
			comprobar(servidor.computeOnServer(s -> todos(s.getPlayerList().getPlayers().getFirst(), Enano.class).stream().allMatch(e -> e.getTarget() == null)), "Los enanos atacan sin motivo");
			servidor.runCommand("damage @e[type=perma_de_pana:enano_minero,limit=1] 1 minecraft:player_attack by @p");
			esperar(contexto, servidor, 40, "Los enanos no se defienden", j -> todos(j, Enano.class).stream().filter(e -> e.getTarget() == j).count() == 2);
			esperar(contexto, servidor, 100, "Los enanos no golpean", j -> j.getLastHurtByMob() instanceof Enano);
			contexto.waitForScreen(null);
			contexto.takeScreenshot("enanos_defensa");
			servidor.runCommand("tp @p 0 -60 -40");
			esperar(contexto, servidor, 1200, "Los enanos no se calman", j -> todos(j, Enano.class).size() == 2 && todos(j, Enano.class).stream().noneMatch(e -> e.isAngry() || e.getTarget() != null));
			limpiar(contexto, servidor);

			probarNetherita(contexto, servidor);
			limpiar(contexto, servidor);

			servidor.runCommand("summon perma_de_pana:elfo_guerrero 0 -60 7");
			esperar(contexto, servidor, 200, "El guerrero no golpea", j -> j.getLastHurtByMob() instanceof ElfoGuerrero);
			contexto.waitTicks(1);
			contexto.takeScreenshot("guerrero_ataque");
			limpiar(contexto, servidor);

			servidor.runCommand("summon perma_de_pana:elfo_hechicero 0 -60 6 {Rotation:[180f,0f]}");
			esperar(contexto, servidor, 200, "El hechicero no lanza orbes", j -> !todos(j, OrbeOscuro.class).isEmpty());
			contexto.waitTicks(2);
			contexto.takeScreenshot("hechicero_ataque");
			// Un guerrero en la línea de tiro no debe recibir daño.
			servidor.runCommand("summon perma_de_pana:elfo_guerrero 0 -60 3 {NoAI:1b}");
			servidor.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().setLastHurtByMob(null));
			esperar(contexto, servidor, 200, "El orbe no hiere", j -> j.getLastHurtByMob() instanceof ElfoHechicero);
			comprobar(servidor.computeOnServer(s -> todos(s.getPlayerList().getPlayers().getFirst(), ElfoGuerrero.class).stream().allMatch(e -> e.getHealth() == e.getMaxHealth())), "El orbe hirió a otro elfo");
			comprobar(servidor.computeOnServer(s -> todos(s.getPlayerList().getPlayers().getFirst(), Mob.class).size() == 2), "Hay criaturas de más");
		}
	}
}
