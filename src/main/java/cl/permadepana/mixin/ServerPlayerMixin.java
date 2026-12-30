package cl.permadepana.mixin;

import cl.permadepana.Anuncios;
import cl.permadepana.Tormenta;
import cl.permadepana.valhalla.Valhalla;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.portal.TeleportTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
	/** Al comienzo, porque morir borra el registro de combate del que sale la causa. */
	@Inject(method = "die", at = @At("HEAD"))
	private void perma$alMorir(DamageSource fuente, CallbackInfo ci) {
		ServerPlayer jugador = (ServerPlayer)(Object)this;
		Anuncios.muerte(jugador);
		Tormenta.de(jugador.level().getServer()).sumarMuerte();
		Valhalla.alMorir(jugador);
	}

	/** Los muertos reaparecen en Valhalla, no en su cama. */
	@Inject(method = "findRespawnPositionAndUseSpawnBlock", at = @At("HEAD"), cancellable = true)
	private void perma$reaparecerEnValhalla(
		boolean gastarBloque, TeleportTransition.PostTeleportTransition despues, CallbackInfoReturnable<TeleportTransition> cir
	) {
		ServerPlayer jugador = (ServerPlayer)(Object)this;
		if (Valhalla.esMuerto(jugador)) {
			cir.setReturnValue(Valhalla.llegada(jugador.level().getServer()));
		}
	}
}
