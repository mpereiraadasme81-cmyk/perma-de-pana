package cl.permadepana.client.mixin;

import cl.permadepana.client.CieloRojo;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
	@Inject(method = "computeFogColor", at = @At("TAIL"))
	private void perma$nieblaRoja(Camera camara, float parcial, ClientLevel level, int distancia, float oscurecer, Vector4f destino, CallbackInfo ci) {
		if (camara.getFogType() == FogType.NONE && CieloRojo.intensidad(parcial) > 0) {
			CieloRojo.niebla(destino, parcial);
		}
	}
}
