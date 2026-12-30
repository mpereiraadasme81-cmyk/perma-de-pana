package cl.permadepana.teclas.test;

import cl.permadepana.teclas.PantallaTeclas;
import cl.permadepana.teclas.TeclasSecundarias;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import org.lwjgl.glfw.GLFW;

/** Asigna teclas secundarias, las usa dentro de un mundo y saca capturas de las pantallas. */
public class PruebaTeclas implements FabricClientGameTest {
	private static void comprobar(boolean condicion, String mensaje) {
		if (!condicion) {
			throw new AssertionError(mensaje);
		}
	}

	@Override
	public void runTest(ClientGameTestContext contexto) {
		contexto.runOnClient(mc -> {
			TeclasSecundarias.borrarTodas();
			TeclasSecundarias.asignar(mc.options.keyHotbarSlots[2], InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_R));
			TeclasSecundarias.asignar(mc.options.keyJump, InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_G));
			TeclasSecundarias.asignar(mc.options.keyInventory, InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_Y));
			TeclasSecundarias.asignar(mc.options.keyAttack, InputConstants.Type.MOUSE.getOrCreate(GLFW.GLFW_MOUSE_BUTTON_4));
		});

		try (TestSingleplayerContext mundo = contexto.worldBuilder().create()) {
			mundo.getClientLevel().waitForChunksRender();

			// Slot 3 con la tecla secundaria R.
			contexto.getInput().pressKey(GLFW.GLFW_KEY_R);
			contexto.waitTicks(2);
			int slot = contexto.computeOnClient(mc -> mc.player.getInventory().getSelectedSlot());
			comprobar(slot == 2, "La tecla secundaria R no cambió al slot 3 (slot actual: " + (slot + 1) + ")");

			// Saltar con G: apretada mientras se mantiene, suelta al soltar.
			contexto.getInput().holdKey(GLFW.GLFW_KEY_G);
			contexto.waitTick();
			comprobar(contexto.computeOnClient(mc -> mc.options.keyJump.isDown()), "Saltar no quedó apretado con G");
			contexto.getInput().releaseKey(GLFW.GLFW_KEY_G);
			contexto.waitTick();
			comprobar(!contexto.computeOnClient(mc -> mc.options.keyJump.isDown()), "Saltar siguió apretado después de soltar G");

			// Atacar con el botón 4 del mouse.
			contexto.getInput().holdMouse(GLFW.GLFW_MOUSE_BUTTON_4);
			contexto.waitTick();
			comprobar(contexto.computeOnClient(mc -> mc.options.keyAttack.isDown()), "Atacar no quedó apretado con el botón 4 del mouse");
			contexto.getInput().releaseMouse(GLFW.GLFW_MOUSE_BUTTON_4);
			contexto.waitTick();

			// Abrir y cerrar el inventario con Y (cerrar usa matches dentro de la pantalla).
			contexto.getInput().pressKey(GLFW.GLFW_KEY_Y);
			contexto.waitForScreen(InventoryScreen.class);
			contexto.takeScreenshot("inventario_con_Y");
			contexto.getInput().pressKey(GLFW.GLFW_KEY_Y);
			contexto.waitFor(mc -> mc.gui.screen() == null);
		}

		contexto.waitForScreen(TitleScreen.class);
		var opciones = contexto.computeOnClient(mc -> mc.options);
		contexto.setScreen(() -> new ControlsScreen(new TitleScreen(), opciones));
		contexto.waitForScreen(ControlsScreen.class);
		contexto.takeScreenshot("controles");
		contexto.setScreen(() -> new PantallaTeclas(new TitleScreen(), opciones));
		contexto.waitForScreen(PantallaTeclas.class);
		contexto.takeScreenshot("teclas_secundarias");
		contexto.getInput().scroll(-12);
		contexto.waitTicks(2);
		contexto.takeScreenshot("teclas_secundarias_abajo");
		contexto.runOnClient(mc -> TeclasSecundarias.borrarTodas());
		contexto.setScreen(TitleScreen::new);
	}
}
