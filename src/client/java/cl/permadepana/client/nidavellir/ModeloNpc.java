package cl.permadepana.client.nidavellir;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Animación común de los NPCs de Nidavellir; las armas son parte del brazo derecho. */
class ModeloNpc extends EntityModel<EstadoNpc> {
	private static final float RAD = Mth.PI / 180.0F;

	private final boolean hechicero;
	private final ModelPart cabeza;
	private final ModelPart barba;
	private final ModelPart pelo;
	private final ModelPart capa;
	private final ModelPart brazoDerecho;
	private final ModelPart brazoIzquierdo;
	private final ModelPart piernaDerecha;
	private final ModelPart piernaIzquierda;

	ModeloNpc(ModelPart raiz, boolean hechicero) {
		super(raiz);
		this.hechicero = hechicero;
		this.cabeza = raiz.getChild("head");
		this.barba = this.cabeza.getChild("barba_larga");
		this.pelo = this.cabeza.getChild("pelo_largo");
		this.capa = raiz.getChild("body").getChild("capa");
		this.brazoDerecho = raiz.getChild("right_arm");
		this.brazoIzquierdo = raiz.getChild("left_arm");
		this.piernaDerecha = raiz.getChild("right_leg");
		this.piernaIzquierda = raiz.getChild("left_leg");
	}

	@Override
	public void setupAnim(EstadoNpc estado) {
		super.setupAnim(estado);
		this.cabeza.xRot = estado.xRot * RAD;
		this.cabeza.yRot = estado.yRot * RAD;
		// La barba y el pelo largos cuelgan: no siguen la inclinación de la cabeza.
		this.barba.xRot = -this.cabeza.xRot;
		this.pelo.xRot = -this.cabeza.xRot;

		float paso = estado.walkAnimationPos * 0.6662F;
		float fuerza = Math.min(estado.walkAnimationSpeed, 1.0F);
		// La túnica del hechicero deja ver solo los pies, y el bastón se mueve poco.
		float piernas = this.hechicero ? 0.4F : 1.2F;
		this.piernaDerecha.xRot += Mth.cos(paso) * piernas * fuerza;
		this.piernaIzquierda.xRot -= Mth.cos(paso) * piernas * fuerza;
		this.brazoDerecho.xRot -= Mth.cos(paso) * (this.hechicero ? 0.1F : 0.4F) * fuerza;
		this.brazoIzquierdo.xRot += Mth.cos(paso) * 0.9F * fuerza;
		this.capa.xRot += fuerza * 0.6F + Mth.sin(estado.ageInTicks * 0.07F) * 0.03F;

		float respiro = Mth.cos(estado.ageInTicks * 0.09F) * 0.03F;
		this.brazoDerecho.zRot += respiro;
		this.brazoIzquierdo.zRot -= respiro;

		if (estado.agresivo && !this.hechicero) {
			this.brazoDerecho.xRot -= 0.5F;
		}
		float golpe = Mth.sin(Mth.sqrt(estado.golpe) * Mth.PI);
		if (this.hechicero) {
			this.brazoDerecho.xRot -= golpe * 0.5F;
			this.brazoIzquierdo.xRot -= golpe * 1.7F;
		} else {
			this.brazoDerecho.xRot -= golpe * 1.5F;
			this.brazoDerecho.yRot -= golpe * 0.3F;
		}
	}
}
