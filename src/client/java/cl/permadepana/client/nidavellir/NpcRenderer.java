package cl.permadepana.client.nidavellir;

import cl.permadepana.PermaDePana;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

class NpcRenderer<T extends Mob> extends MobRenderer<T, EstadoNpc, ModeloNpc> {
	private final Identifier textura;
	private final float escala;

	NpcRenderer(EntityRendererProvider.Context contexto, ModelLayerLocation capa, String nombre, float escala, boolean hechicero) {
		super(contexto, new ModeloNpc(contexto.bakeLayer(capa), hechicero), 0.5F);
		this.textura = PermaDePana.id("textures/entity/nidavellir/" + nombre + ".png");
		this.escala = escala;
		RenderType brillo = RenderTypes.eyes(PermaDePana.id("textures/entity/nidavellir/" + nombre + "_brillo.png"));
		this.addLayer(new EyesLayer<>(this) {
			@Override
			public RenderType renderType() {
				return brillo;
			}
		});
	}

	@Override
	protected void scale(EstadoNpc estado, PoseStack pila) {
		pila.scale(this.escala, this.escala, this.escala);
	}

	@Override
	public Identifier getTextureLocation(EstadoNpc estado) {
		return this.textura;
	}

	@Override
	public EstadoNpc createRenderState() {
		return new EstadoNpc();
	}

	@Override
	public void extractRenderState(T npc, EstadoNpc estado, float parcial) {
		super.extractRenderState(npc, estado, parcial);
		estado.golpe = npc.getSwingAnimation(parcial);
		estado.agresivo = npc.isAggressive();
	}
}
