package cl.permadepana.client.mixin;

import cl.permadepana.client.CieloRojo;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.dimension.DimensionType.Skybox;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
abstract class SkyRendererMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void perma$cieloRojo(ClientLevel level, float parcial, Camera camara, SkyRenderState estado, CallbackInfo ci) {
		if (estado.skybox == Skybox.OVERWORLD && CieloRojo.intensidad(parcial) > 0) {
			estado.skyColor = CieloRojo.cielo(estado.skyColor, parcial);
		}
	}

	@ModifyExpressionValue(method = "renderMoon", at = @At(value = "NEW", target = "(FFFF)Lorg/joml/Vector4f;"))
	private Vector4f perma$lunaRoja(Vector4f color) {
		float t = CieloRojo.intensidad(1);
		return color.mul(1, 1 - 0.85F * t, 1 - 0.85F * t, 1);
	}
}
