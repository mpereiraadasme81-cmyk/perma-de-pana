package cl.permadepana.client.mixin;

import cl.permadepana.Tormenta;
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
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class HudMixin {
	private static final int MARGEN = 20;

	@Shadow
	private @Nullable Component subtitle;

	@Shadow
	private @Nullable Component overlayMessageString;

	@Shadow
	private int overlayMessageTime;

	/** La cuenta de la tormenta espera a que terminen los avisos del juego, como el de no poder dormir. */
	@Inject(method = "setOverlayMessage", at = @At("HEAD"), cancellable = true)
	private void perma$cederElTexto(Component mensaje, boolean animado, CallbackInfo ci) {
		if (Tormenta.esCuenta(mensaje) && this.overlayMessageTime > 0 && this.overlayMessageString != null
			&& !Tormenta.esCuenta(this.overlayMessageString)) {
			ci.cancel();
		}
	}

	/** Achica los subtítulos que no caben en la pantalla, como las causas de muerte largas. */
	@ModifyExpressionValue(method = "extractTitle", at = @At(value = "CONSTANT", args = "floatValue=2.0"), require = 2)
	private float perma$ajustarSubtitulo(float escala, @Local(argsOnly = true) GuiGraphicsExtractor graficos, @Local Font fuente) {
		int ancho = Math.max(1, fuente.width(this.subtitle));
		return Math.min(escala, (graficos.guiWidth() - MARGEN) / (float)ancho);
	}
}
