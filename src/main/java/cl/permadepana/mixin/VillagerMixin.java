package cl.permadepana.mixin;

import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Los aldeanos no tradean: se niegan con la cabeza, como los que no tienen oficio. */
@Mixin(Villager.class)
abstract class VillagerMixin {
	@Shadow
	private void setUnhappy() {
	}

	@Inject(method = "startTrading", at = @At("HEAD"), cancellable = true)
	private void perma$negarse(Player jugador, CallbackInfo ci) {
		this.setUnhappy();
		ci.cancel();
	}
}
