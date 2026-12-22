package cl.permadepana.client;

import cl.permadepana.PermaDePana;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;

public class FamelicoRenderer extends ZombieRenderer {
	private static final Identifier TEXTURA = PermaDePana.id("textures/entity/famelico.png");

	public FamelicoRenderer(EntityRendererProvider.Context contexto) {
		super(contexto);
	}

	@Override
	public Identifier getTextureLocation(ZombieRenderState estado) {
		return estado.isBaby ? super.getTextureLocation(estado) : TEXTURA;
	}
}
