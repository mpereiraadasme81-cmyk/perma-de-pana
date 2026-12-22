package cl.permadepana.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Achica los subtítulos que no caben en la pantalla, como las causas de muerte largas. */
@Mixin(Hud.class)
abstract class HudMixin {
	private static final int MARGEN = 20;

	@Shadow
	private @Nullable Component subtitle;

	@ModifyExpressionValue(method = "extractTitle", at = @At(value = "CONSTANT", args = "floatValue=2.0"), require = 2)
	private float perma$ajustarSubtitulo(float escala, @Local(argsOnly = true) GuiGraphicsExtractor graficos, @Local Font fuente) {
		int ancho = Math.max(1, fuente.width(this.subtitle));
		return Math.min(escala, (graficos.guiWidth() - MARGEN) / (float)ancho);
	}
}
