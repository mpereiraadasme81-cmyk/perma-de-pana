package cl.permadepana.client;

import cl.permadepana.PermaDePana;
import cl.permadepana.valhalla.GuerreroDeOdin;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

public class GuerreroDeOdinRenderer extends HumanoidMobRenderer<GuerreroDeOdin, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
	private static final Identifier TEXTURA = PermaDePana.id("textures/entity/guerrero_de_odin.png");

	public GuerreroDeOdinRenderer(EntityRendererProvider.Context contexto) {
		super(contexto, new HumanoidModel<>(contexto.bakeLayer(ModelLayers.PLAYER)), 0.5F);
		this.addLayer(new HumanoidArmorLayer<>(
			this, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, contexto.getModelSet(), HumanoidModel::new), contexto.getEquipmentRenderer()
		));
	}

	@Override
	public HumanoidRenderState createRenderState() {
		return new HumanoidRenderState();
	}

	@Override
	public Identifier getTextureLocation(HumanoidRenderState estado) {
		return TEXTURA;
	}
}
