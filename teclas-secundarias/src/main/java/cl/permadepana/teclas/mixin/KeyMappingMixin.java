package cl.permadepana.teclas.mixin;

import cl.permadepana.teclas.TeclasSecundarias;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.ToggleKeyMapping;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * El juego avisa de cada tecla con KeyMapping.click y KeyMapping.set. Después de que el juego procesa la tecla,
 * se la pasamos también a las acciones que la tienen como secundaria, para que funcione igual que la principal.
 */
@Mixin(KeyMapping.class)
abstract class KeyMappingMixin {
	@Shadow
	@Final
	private static Map<InputConstants.Key, List<KeyMapping>> MAP;

	@Shadow
	protected InputConstants.Key key;

	@Shadow
	private int clickCount;

	@Shadow
	public abstract void setDown(boolean down);

	@Inject(method = "click", at = @At("TAIL"))
	private static void teclas$click(InputConstants.Key tecla, CallbackInfo ci) {
		for (KeyMapping accion : TeclasSecundarias.accionesCon(tecla)) {
			((KeyMappingMixin)(Object)accion).clickCount++;
		}
	}

	@Inject(method = "set", at = @At("TAIL"))
	private static void teclas$set(InputConstants.Key tecla, boolean apretada, CallbackInfo ci) {
		// La tecla es secundaria de estas acciones: se apretan y sueltan igual que con la principal,
		// pero si la principal sigue apretada no se sueltan.
		for (KeyMapping accion : TeclasSecundarias.accionesCon(tecla)) {
			if (accion instanceof ToggleKeyMapping) {
				accion.setDown(apretada);
			} else {
				accion.setDown(apretada || TeclasSecundarias.apretada(((KeyMappingMixin)(Object)accion).key));
			}
		}
		// Al soltar la principal, la acción sigue apretada si se mantiene la secundaria.
		if (!apretada && TeclasSecundarias.hayAlguna()) {
			List<KeyMapping> principales = MAP.get(tecla);
			if (principales != null) {
				for (KeyMapping accion : principales) {
					if (!(accion instanceof ToggleKeyMapping) && TeclasSecundarias.apretada(TeclasSecundarias.secundaria(accion))) {
						accion.setDown(true);
					}
				}
			}
		}
	}

	/** Al volver al juego desde una pantalla, el juego revisa qué teclas siguen apretadas. */
	@Inject(method = "setAll", at = @At("TAIL"))
	private static void teclas$setAll(CallbackInfo ci) {
		for (KeyMapping accion : TeclasSecundarias.todas()) {
			if (!(accion instanceof ToggleKeyMapping) && TeclasSecundarias.apretada(TeclasSecundarias.secundaria(accion))) {
				accion.setDown(true);
			}
		}
	}

	/** Las pantallas (como el inventario) comparan teclas con matches: la secundaria también cuenta. */
	@ModifyReturnValue(method = "matches(Lnet/minecraft/client/input/KeyEvent;)Z", at = @At("RETURN"))
	private boolean teclas$matches(boolean original, KeyEvent evento) {
		if (original) {
			return true;
		}
		InputConstants.Key secundaria = TeclasSecundarias.secundaria((KeyMapping)(Object)this);
		return secundaria != null && secundaria.equals(InputConstants.getKey(evento));
	}

	@ModifyReturnValue(method = "matchesMouse", at = @At("RETURN"))
	private boolean teclas$matchesMouse(boolean original, MouseButtonEvent evento) {
		if (original) {
			return true;
		}
		InputConstants.Key secundaria = TeclasSecundarias.secundaria((KeyMapping)(Object)this);
		return secundaria != null && secundaria.getType() == InputConstants.Type.MOUSE && secundaria.getValue() == evento.button();
	}
}
