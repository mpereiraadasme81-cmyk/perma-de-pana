package cl.permadepana.mixin;

import cl.permadepana.runas.Runas;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** La runa aumenta la probabilidad de que el enemigo suelte su equipo: 1% por nivel, igual que Botín. */
@Mixin(EnchantmentHelper.class)
abstract class EnchantmentHelperMixin {
	@ModifyReturnValue(method = "processEquipmentDropChance", at = @At("RETURN"))
	private static float perma$runa(float probabilidad, @Local(argsOnly = true) DamageSource golpe) {
		return golpe.getEntity() instanceof Player jugador ? probabilidad + 0.01F * Runas.botin(golpe, jugador) : probabilidad;
	}
}
