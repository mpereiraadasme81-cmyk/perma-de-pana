package cl.permadepana.mixin;

import cl.permadepana.Calendario;
import cl.permadepana.Etapa;
import cl.permadepana.contenido.Contenido;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** La Ración no se puede fabricar antes de la etapa Hambre. */
@Mixin(ShapelessRecipe.class)
abstract class ShapelessRecipeMixin {
	@Shadow
	@Final
	private ItemStackTemplate result;

	@Inject(method = "matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z", at = @At("HEAD"), cancellable = true)
	private void perma$bloquearRacion(CraftingInput entrada, Level level, CallbackInfoReturnable<Boolean> cir) {
		if (this.result.typeHolder().value() == Contenido.RACION && !level.isClientSide() && !Calendario.etapa().alMenos(Etapa.HAMBRE)) {
			cir.setReturnValue(false);
		}
	}
}
