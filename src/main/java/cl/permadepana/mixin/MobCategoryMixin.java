package cl.permadepana.mixin;

import cl.permadepana.eventos.LimiteDeMobs;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.MobCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MobCategory.class)
abstract class MobCategoryMixin {
	@ModifyReturnValue(method = "getMaxInstancesPerChunk", at = @At("RETURN"))
	private int perma$limite(int limite) {
		return (Object)this == MobCategory.MONSTER ? LimiteDeMobs.ajustar(limite) : limite;
	}
}
