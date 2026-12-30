package cl.permadepana.test;

import cl.permadepana.runas.Runa;
import cl.permadepana.runas.Runas;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;

/** Graba Fehu en la mesa de herrería y mide el botín de muchas muertes con cada tipo de arma. */
public class PruebaRunas implements FabricClientGameTest {
	private static final int MUERTES = 400;

	private enum Golpe { CUERPO, FLECHA, TRIDENTE }

	private static void comprobar(boolean condicion, String mensaje) {
		if (!condicion) {
			throw new AssertionError(mensaje);
		}
	}

	private static ItemStack conRuna(Item item) {
		ItemStack arma = new ItemStack(item);
		arma.set(Runas.COMPONENTE, Runa.FEHU);
		return arma;
	}

	private static ItemStack conBotin(MinecraftServer s, ItemStack arma) {
		Holder<Enchantment> botin = s.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
		arma.enchant(botin, 3);
		return arma;
	}

	/** Promedio de cuero por vaca. Sin botín es 1; cada nivel suma 0,5. */
	private static double cuero(MinecraftServer s, ItemStack arma, ItemStack enMano, Golpe golpe) {
		ServerPlayer jugador = s.getPlayerList().getPlayers().getFirst();
		ServerLevel level = jugador.level();
		jugador.setItemInHand(InteractionHand.MAIN_HAND, enMano);
		AABB zona = jugador.getBoundingBox().inflate(8);
		int total = 0;
		for (int i = 0; i < MUERTES; i++) {
			LivingEntity vaca = EntityTypes.COW.create(level, EntitySpawnReason.COMMAND);
			vaca.setPos(jugador.getX() + 3, jugador.getY(), jugador.getZ());
			level.addFreshEntity(vaca);
			var fuente = switch (golpe) {
				case CUERPO -> level.damageSources().playerAttack(jugador);
				case FLECHA -> {
					Arrow flecha = new Arrow(level, jugador, new ItemStack(Items.ARROW), arma);
					yield level.damageSources().arrow(flecha, jugador);
				}
				case TRIDENTE -> level.damageSources().trident(new ThrownTrident(level, jugador, arma), jugador);
			};
			vaca.hurtServer(level, fuente, 1000);
			vaca.discard();
			for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, zona)) {
				if (item.getItem().is(Items.LEATHER)) {
					total += item.getItem().getCount();
				}
				item.discard();
			}
		}
		jugador.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		return total / (double)MUERTES;
	}

	private static void medir(TestSingleplayerContext partida, String caso, double esperado, java.util.function.Function<MinecraftServer, Double> medida) {
		double cuero = partida.getServer().computeOnServer(medida::apply);
		System.out.println("[runas] " + caso + ": " + cuero + " de cuero por vaca, se esperaba " + esperado);
		comprobar(Math.abs(cuero - esperado) < 0.3, caso + ": " + cuero + " de cuero por vaca, se esperaba " + esperado);
	}

	@Override
	public void runTest(ClientGameTestContext contexto) {
		try (TestSingleplayerContext partida = contexto.worldBuilder().create()) {
			var servidor = partida.getServer();
			servidor.runCommand("gamemode survival @a");
			contexto.waitTicks(20);

			medir(partida, "Espada sin runa", 1, s -> cuero(s, ItemStack.EMPTY, new ItemStack(Items.IRON_SWORD), Golpe.CUERPO));
			medir(partida, "Espada con Fehu", 2, s -> cuero(s, ItemStack.EMPTY, conRuna(Items.IRON_SWORD), Golpe.CUERPO));
			medir(partida, "Espada con Fehu y Botín III", 3.5, s -> cuero(s, ItemStack.EMPTY, conBotin(s, conRuna(Items.IRON_SWORD)), Golpe.CUERPO));
			medir(partida, "Arco con Fehu y la mano vacía", 2, s -> cuero(s, conRuna(Items.BOW), ItemStack.EMPTY, Golpe.FLECHA));
			medir(partida, "Tridente con Fehu lanzado", 2, s -> cuero(s, conRuna(Items.TRIDENT), ItemStack.EMPTY, Golpe.TRIDENTE));
			medir(partida, "Arco sin runa y espada con Fehu en la mano", 1, s -> cuero(s, new ItemStack(Items.BOW), conRuna(Items.IRON_SWORD), Golpe.FLECHA));
			medir(partida, "Piedra rúnica en la mano", 1, s -> cuero(s, ItemStack.EMPTY, new ItemStack(Runas.FEHU), Golpe.CUERPO));

			servidor.runOnServer(s -> {
				ServerPlayer jugador = s.getPlayerList().getPlayers().getFirst();
				var golpe = jugador.level().damageSources().playerAttack(jugador);
				jugador.setItemInHand(InteractionHand.MAIN_HAND, conRuna(Items.MACE));
				float equipo = EnchantmentHelper.processEquipmentDropChance(jugador.level(), jugador, golpe, 0.085F);
				comprobar(Math.abs(equipo - 0.105F) < 0.0001F, "Probabilidad de soltar equipo: " + equipo);
				jugador.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			});

			// Una mesa real: grabar en una espada encantada y revisar el resultado.
			servidor.runCommand("execute at @p run setblock ~ ~ ~2 minecraft:smithing_table");
			servidor.runCommand("give @p perma_de_pana:runa_fehu 2");
			servidor.runCommand("give @p minecraft:diamond_sword[enchantments={\"minecraft:sharpness\":5,\"minecraft:looting\":3}]");
			servidor.runCommand("give @p minecraft:diamond_pickaxe");
			servidor.runOnServer(s -> {
				ServerPlayer jugador = s.getPlayerList().getPlayers().getFirst();
				BlockPos mesa = jugador.blockPosition().south(2);
				jugador.openMenu(jugador.level().getBlockState(mesa).getMenuProvider(jugador.level(), mesa));
			});
			contexto.waitTicks(10);
			servidor.runOnServer(s -> {
				ServerPlayer jugador = s.getPlayerList().getPlayers().getFirst();
				SmithingMenu menu = (SmithingMenu)jugador.containerMenu;
				for (int i = 4; i < menu.slots.size(); i++) {
					ItemStack item = menu.getSlot(i).getItem();
					if (item.is(Items.DIAMOND_PICKAXE)) {
						menu.quickMoveStack(jugador, i);
						comprobar(menu.getSlot(SmithingMenu.BASE_SLOT).getItem().isEmpty() || menu.getSlot(3).getItem().isEmpty(), "Un pico no debe aceptar runas");
						menu.getSlot(SmithingMenu.BASE_SLOT).set(ItemStack.EMPTY);
					}
				}
				for (int i = 4; i < menu.slots.size(); i++) {
					ItemStack item = menu.getSlot(i).getItem();
					if (item.is(Runas.FEHU) || item.is(Items.DIAMOND_SWORD)) {
						menu.quickMoveStack(jugador, i);
					}
				}
			});
			contexto.waitTicks(10);
			contexto.getInput().setCursorPos(contexto.computeOnClient(c -> c.getWindow().getGuiScaledWidth() / 2.0 + 16) * contexto.computeOnClient(c -> (double)c.getWindow().getGuiScale()),
				contexto.computeOnClient(c -> c.getWindow().getGuiScaledHeight() / 2.0 - 27) * contexto.computeOnClient(c -> (double)c.getWindow().getGuiScale()));
			contexto.waitTicks(5);
			contexto.takeScreenshot("runa_mesa");
			servidor.runOnServer(s -> {
				ServerPlayer jugador = s.getPlayerList().getPlayers().getFirst();
				SmithingMenu menu = (SmithingMenu)jugador.containerMenu;
				ItemStack resultado = menu.getSlot(3).getItem();
				comprobar(resultado.is(Items.DIAMOND_SWORD) && resultado.get(Runas.COMPONENTE) == Runa.FEHU, "La mesa debe entregar la espada con Fehu; entrega " + resultado);
				comprobar(resultado.getEnchantments().size() == 2, "La espada debe conservar sus encantamientos");
				menu.quickMoveStack(jugador, 3);
				comprobar(menu.getSlot(0).getItem().getCount() == 1 && menu.getSlot(1).getItem().isEmpty(), "Grabar debe gastar una piedra y el arma original");
				// La misma runa otra vez no debe gastar otra piedra.
				for (int i = 4; i < menu.slots.size(); i++) {
					if (menu.getSlot(i).getItem().is(Items.DIAMOND_SWORD)) {
						menu.quickMoveStack(jugador, i);
						break;
					}
				}
				comprobar(menu.getSlot(1).getItem().is(Items.DIAMOND_SWORD) && menu.getSlot(3).getItem().isEmpty(), "No se debe poder grabar la misma runa dos veces");
				jugador.closeContainer();
			});
			contexto.waitTicks(10);
			servidor.runCommand("item replace entity @p weapon.mainhand with perma_de_pana:runa_fehu");
			contexto.waitTicks(40);
			contexto.takeScreenshot("runa_en_mano");
		}
	}
}
