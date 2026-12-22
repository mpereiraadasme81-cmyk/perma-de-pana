package cl.permadepana.mixin;

import cl.permadepana.Dificultad;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Curarse gasta comida sin pasar por Player.causeFoodExhaustion, así que se ajusta aquí. */
@Mixin(FoodData.class)
abstract class FoodDataMixin {
	@WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;addExhaustion(F)V"))
	private void perma$hambreAlCurar(FoodData comida, float cansancio, Operation<Void> original, @Local(argsOnly = true) ServerPlayer jugador) {
		original.call(comida, Dificultad.ajustarHambre(jugador, cansancio));
	}
}
