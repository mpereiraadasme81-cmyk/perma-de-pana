package cl.permadepana.mixin;

import cl.permadepana.Anuncios;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	@ModifyReturnValue(method = "checkTotemDeathProtection", at = @At("RETURN"))
	private boolean perma$anunciarTotem(boolean salvado) {
		if (salvado && (Object)this instanceof ServerPlayer jugador) {
			Anuncios.totem(jugador);
		}
		return salvado;
	}
}
