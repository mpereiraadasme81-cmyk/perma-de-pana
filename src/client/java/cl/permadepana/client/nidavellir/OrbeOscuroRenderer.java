package cl.permadepana.client.nidavellir;

import cl.permadepana.PermaDePana;
import cl.permadepana.nidavellir.OrbeOscuro;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;

class OrbeOscuroRenderer extends EntityRenderer<OrbeOscuro, EntityRenderState> {
	private static final Identifier TEXTURA = PermaDePana.id("textures/entity/nidavellir/orbe_oscuro.png");

	private final Model.Simple modelo;

	OrbeOscuroRenderer(EntityRendererProvider.Context contexto, ModelLayerLocation capa) {
		super(contexto);
		this.modelo = new Model.Simple(contexto.bakeLayer(capa), RenderTypes::entityCutout);
	}

	static LayerDefinition crearModelo() {
		MeshDefinition malla = new MeshDefinition();
		malla.getRoot().addOrReplaceChild("orbe", CubeListBuilder.create().addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.ZERO);
		return LayerDefinition.create(malla, 16, 8);
	}

	@Override
	protected int getBlockLightLevel(OrbeOscuro orbe, BlockPos pos) {
		return 15;
	}

	@Override
	public void submit(EntityRenderState estado, PoseStack pila, SubmitNodeCollector dibujo, CameraRenderState camara) {
		pila.pushPose();
		pila.translate(0.0F, estado.boundingBoxHeight / 2.0F, 0.0F);
		pila.rotateDegrees(Axis.YP, estado.ageInTicks * 20.0F);
		pila.rotateDegrees(Axis.XP, estado.ageInTicks * 13.0F);
		dibujo.submitModel(this.modelo, Unit.INSTANCE, pila, TEXTURA, estado.lightCoords, OverlayTexture.NO_OVERLAY, estado.outlineColor);
		pila.popPose();
		super.submit(estado, pila, dibujo, camara);
	}

	@Override
	public EntityRenderState createRenderState() {
		return new EntityRenderState();
	}
}
