package cl.permadepana.mixin;

import cl.permadepana.valhalla.Valhalla;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** La tormenta de las muertes no llega a Valhalla. */
@Mixin(Level.class)
abstract class LevelMixin {
	@Shadow
	public abstract ResourceKey<Level> dimension();

	@ModifyReturnValue(method = "canHaveWeather", at = @At("RETURN"))
	private boolean perma$sinClima(boolean original) {
		return original && this.dimension() != Valhalla.DIMENSION;
	}

	/** El juego avisa la lluvia a los clientes de todas las dimensiones. */
	@ModifyReturnValue(method = "getRainLevel", at = @At("RETURN"))
	private float perma$sinLluvia(float original) {
		return this.dimension() == Valhalla.DIMENSION ? 0.0F : original;
	}
}
