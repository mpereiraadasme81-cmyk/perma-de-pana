package cl.permadepana.mixin;

import cl.permadepana.Anuncios;
import cl.permadepana.Tormenta;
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
	private void perma$alMorir(DamageSource fuente, CallbackInfo ci) {
		ServerPlayer jugador = (ServerPlayer)(Object)this;
		Anuncios.muerte(jugador);
		Tormenta.de(jugador.level().getServer()).sumarMuerte();
	}
}
