package cl.permadepana.mixin;

import cl.permadepana.eventos.Eventos;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	@ModifyReturnValue(method = "getExperienceReward", at = @At("RETURN"))
	private int perma$experienciaDoble(int experiencia) {
		LivingEntity self = (LivingEntity)(Object)this;
		return self instanceof Enemy && Eventos.lunaDeSangreActiva(self.level()) ? experiencia * 2 : experiencia;
	}
}
