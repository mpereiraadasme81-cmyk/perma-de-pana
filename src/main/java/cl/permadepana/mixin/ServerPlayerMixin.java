package cl.permadepana.mixin;

import cl.permadepana.Anuncios;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
	/** Al comienzo, porque morir borra el registro de combate del que sale la causa. */
	@Inject(method = "die", at = @At("HEAD"))
	private void perma$anunciarMuerte(DamageSource fuente, CallbackInfo ci) {
		Anuncios.muerte((ServerPlayer)(Object)this);
	}
}
