package cl.permadepana.client.nidavellir;

import cl.permadepana.PermaDePana;
import cl.permadepana.nidavellir.Nidavellir;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

public class NidavellirCliente implements ClientModInitializer {
	/** Los elfos se dibujan un poco más chicos para caber en pasillos de 2 bloques. */
	private static final float ESCALA_ELFO = 0.88F;

	@Override
	public void onInitializeClient() {
		npc(Nidavellir.ENANO_HERRERO, "enano_herrero", ModelosNidavellir::enanoHerrero, 1.0F, false);
		npc(Nidavellir.ENANO_MINERO, "enano_minero", ModelosNidavellir::enanoMinero, 1.0F, false);
		npc(Nidavellir.ELFO_GUERRERO, "elfo_guerrero", ModelosNidavellir::elfoGuerrero, ESCALA_ELFO, false);
		npc(Nidavellir.ELFO_HECHICERO, "elfo_hechicero", ModelosNidavellir::elfoHechicero, ESCALA_ELFO, true);

		ModelLayerLocation orbe = capa("orbe_oscuro");
		ModelLayerRegistry.registerModelLayer(orbe, OrbeOscuroRenderer::crearModelo);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Nidavellir.ORBE_OSCURO, contexto -> new OrbeOscuroRenderer(contexto, orbe));
	}

	private static ModelLayerLocation capa(String nombre) {
		return new ModelLayerLocation(PermaDePana.id(nombre), "main");
	}

	private static <T extends Mob> void npc(EntityType<T> tipo, String nombre, ModelLayerRegistry.TexturedLayerDefinitionProvider modelo, float escala, boolean hechicero) {
		ModelLayerLocation capa = capa(nombre);
		ModelLayerRegistry.registerModelLayer(capa, modelo);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, tipo, contexto -> new NpcRenderer<>(contexto, capa, nombre, escala, hechicero));
	}
}
