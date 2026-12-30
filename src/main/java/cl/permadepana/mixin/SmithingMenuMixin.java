package cl.permadepana.mixin;

import cl.permadepana.nidavellir.ForjaEnana;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Las mesas de herrería normales no mejoran a netherita: eso lo hace el enano herrero. */
@Mixin(SmithingMenu.class)
abstract class SmithingMenuMixin extends ItemCombinerMenu {
	private SmithingMenuMixin(@Nullable MenuType<?> tipo, int id, Inventory inventario, ContainerLevelAccess acceso, ItemCombinerMenuSlotDefinition ranuras) {
		super(tipo, id, inventario, acceso, ranuras);
	}

	@Inject(method = "createResult", at = @At("TAIL"))
	private void perma$soloEnanos(CallbackInfo ci) {
		if (!((Object)this instanceof ForjaEnana) && this.inputSlots.getItem(SmithingMenu.TEMPLATE_SLOT).is(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)) {
			this.resultSlots.setRecipeUsed(null);
			this.resultSlots.setItem(0, ItemStack.EMPTY);
		}
	}
}
