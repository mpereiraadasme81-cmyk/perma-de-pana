package cl.permadepana.valhalla;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

/** Lo que recibe cada muerto para pelear. Va marcado para que no salga de Valhalla. */
final class Equipo {
	private static final CompoundTag MARCA = new CompoundTag();

	static {
		MARCA.putBoolean("perma_de_pana_valhalla", true);
	}

	private Equipo() {
	}

	static void entregar(ServerPlayer jugador) {
		quitar(jugador);
		equipar(jugador, EquipmentSlot.HEAD, crear(Items.IRON_HELMET, "Yelmo"));
		equipar(jugador, EquipmentSlot.CHEST, crear(Items.IRON_CHESTPLATE, "Coraza"));
		equipar(jugador, EquipmentSlot.LEGS, crear(Items.IRON_LEGGINGS, "Grebas"));
		equipar(jugador, EquipmentSlot.FEET, crear(Items.IRON_BOOTS, "Botas"));
		equipar(jugador, EquipmentSlot.OFFHAND, crear(Items.SHIELD, "Escudo"));
		jugador.getInventory().add(crear(Items.IRON_SWORD, "Espada"));
		jugador.getInventory().add(crear(Items.IRON_AXE, "Hacha"));
	}

	static void quitar(ServerPlayer jugador) {
		jugador.getInventory().clearOrCountMatchingItems(Equipo::esDeValhalla, false, -1, jugador.inventoryMenu.getCraftSlots());
	}

	private static boolean esDeValhalla(ItemStack stack) {
		return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).matchedBy(MARCA);
	}

	private static void equipar(ServerPlayer jugador, EquipmentSlot lugar, ItemStack stack) {
		if (jugador.getItemBySlot(lugar).isEmpty()) {
			jugador.setItemSlot(lugar, stack);
		} else {
			jugador.getInventory().add(stack);
		}
	}

	private static ItemStack crear(Item item, String nombre) {
		ItemStack stack = new ItemStack(item);
		stack.set(DataComponents.CUSTOM_NAME, Component.literal(nombre + " de einherjar").withStyle(estilo -> estilo.withItalic(false).withColor(ChatFormatting.GOLD)));
		stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(MARCA.copy()));
		return stack;
	}
}
