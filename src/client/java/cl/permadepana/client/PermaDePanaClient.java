package cl.permadepana.client;

import cl.permadepana.EstadoPayload;
import cl.permadepana.contenido.Contenido;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;

public class PermaDePanaClient implements ClientModInitializer {
	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void onInitializeClient() {
		EntityRenderers.register((WritableRegistry)BuiltInClientRegistries.ENTITY_RENDERER, Contenido.FAMELICO, FamelicoRenderer::new);
		ClientPlayNetworking.registerGlobalReceiver(EstadoPayload.TYPE, (payload, contexto) -> CieloRojo.activar(payload.lunaDeSangre()));
		ClientPlayConnectionEvents.DISCONNECT.register((conexion, cliente) -> CieloRojo.reiniciar());
		ClientTickEvents.END_CLIENT_TICK.register(cliente -> CieloRojo.tick());
	}
}
