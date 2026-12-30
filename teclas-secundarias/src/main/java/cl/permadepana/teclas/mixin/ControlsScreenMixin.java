package cl.permadepana.teclas.mixin;

import cl.permadepana.teclas.PantallaTeclas;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Agrega el botón "Teclas secundarias..." en Opciones → Controles. */
@Mixin(ControlsScreen.class)
abstract class ControlsScreenMixin extends OptionsSubScreen {
	private ControlsScreenMixin(Screen anterior, Options opciones, Component titulo) {
		super(anterior, opciones, titulo);
	}

	@Inject(method = "addOptions", at = @At("TAIL"))
	private void teclas$agregarBoton(CallbackInfo ci) {
		if (this.list != null) {
			this.list.addBig(Button.builder(Component.literal("Teclas secundarias..."),
				boton -> this.minecraft.gui.setScreen(new PantallaTeclas(this, this.options))).build());
		}
	}
}
