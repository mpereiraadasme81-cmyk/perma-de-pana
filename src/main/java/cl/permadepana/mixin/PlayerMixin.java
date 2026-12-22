package cl.permadepana.mixin;

import cl.permadepana.Dificultad;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
abstract class PlayerMixin {
	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
	private float perma$dano(float dano, ServerLevel level, DamageSource fuente) {
		return Dificultad.ajustarDano(fuente, dano);
	}

	@ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
	private float perma$hambre(float cansancio) {
		return Dificultad.ajustarHambre((Player)(Object)this, cansancio);
	}
}
