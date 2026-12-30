package cl.permadepana.client;

import cl.permadepana.valhalla.GuerreroDeOdin;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;

public class PermaDePanaClient implements ClientModInitializer {
	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void onInitializeClient() {
		EntityRenderers.register((WritableRegistry)BuiltInClientRegistries.ENTITY_RENDERER, GuerreroDeOdin.TIPO, GuerreroDeOdinRenderer::new);
	}
}
