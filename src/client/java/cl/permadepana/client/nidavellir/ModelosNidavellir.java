package cl.permadepana.client.nidavellir;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Generado por herramientas/npcs/gen.py. No editar a mano. */
final class ModelosNidavellir {
	private ModelosNidavellir() {
	}

	private static PartDefinition parte(PartDefinition padre, String nombre, float x, float y, float z, float xr, float yr, float zr) {
		return padre.addOrReplaceChild(nombre, CubeListBuilder.create(), PartPose.offsetAndRotation(x, y, z, xr, yr, zr));
	}

	private static void caja(PartDefinition padre, String nombre, int u, int v, float x0, float y0, float z0, float w, float h, float d, float extra,
		float x, float y, float z, float xr, float yr, float zr) {
		padre.addOrReplaceChild(nombre, CubeListBuilder.create().texOffs(u, v).addBox(x0, y0, z0, w, h, d, new CubeDeformation(extra)),
			PartPose.offsetAndRotation(x, y, z, xr, yr, zr));
	}

	static LayerDefinition enanoHerrero() {
		MeshDefinition malla = new MeshDefinition();
		PartDefinition root = malla.getRoot();
		PartDefinition body = parte(root, "body", 0F, 18F, 0F, 0F, 0F, 0F);
		PartDefinition head = parte(root, "head", 0F, 8F, 0F, 0F, 0F, 0F);
		PartDefinition barba_larga = parte(head, "barba_larga", 0F, 3F, -4.5F, 0F, 0F, 0F);
		PartDefinition pelo_largo = parte(head, "pelo_largo", 0F, -18F, 4F, 0F, 0F, 0F);
		PartDefinition capa = parte(body, "capa", 0F, -20F, 3F, 0.0873F, 0F, 0F);
		PartDefinition right_arm = parte(root, "right_arm", -8F, 9F, 0F, -0.6606F, 0.0644F, 0.0826F);
		PartDefinition left_arm = parte(root, "left_arm", 8F, 9F, 0F, 0.1037F, 0.0145F, -0.1389F);
		PartDefinition right_leg = parte(root, "right_leg", -3F, 18F, 0F, 0F, 0F, 0F);
		PartDefinition left_leg = parte(root, "left_leg", 3F, 18F, 0F, 0F, 0F, 0F);
		caja(right_leg, "pierna_der_0", 0, 0, -5F, -6F, -2.5F, 4F, 6F, 5F, 0F, 3F, 6F, 0F, 0F, 0F, 0F);
		caja(right_leg, "pierna_der_bota_1", 18, 0, -5.25F, -2F, -4.5F, 4F, 2F, 7F, 0.006F, 3F, 6F, 0F, 0F, 0F, 0F);
		caja(left_leg, "pierna_izq_2", 40, 0, 1F, -6F, -2.5F, 4F, 6F, 5F, 0.012F, -3F, 6F, 0F, 0F, 0F, 0F);
		caja(left_leg, "pierna_izq_bota_3", 58, 0, 0.75F, -2F, -4.5F, 4F, 2F, 7F, 0.018F, -3F, 6F, 0F, 0F, 0F, 0F);
		caja(body, "torso_4", 80, 0, -6F, -16F, -3.5F, 12F, 10F, 7F, 0.024F, 0F, 6F, 0F, 0F, 0F, 0F);
		caja(body, "delantal_5", 0, 17, -4F, -13F, -4.6F, 8F, 9F, 1F, 0.03F, 0F, 6F, 0F, 0F, 0F, 0F);
		caja(head, "cabeza_6", 18, 17, -5F, -24F, -4.5F, 10F, 8F, 9F, 0.036F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "oreja_7", 56, 17, -6F, -21.5F, -1F, 1F, 3F, 2F, 0F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "oreja_8", 62, 17, 5F, -21.5F, -1F, 1F, 3F, 2F, 0.006F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "nariz_9", 68, 17, -1.5F, -21F, -6.5F, 3F, 3F, 2F, 0.012F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "ceja_10", 78, 17, -4.5F, -22F, -5.3F, 3F, 1F, 1F, 0.018F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "ceja_11", 86, 17, 1.5F, -22F, -5.3F, 3F, 1F, 1F, 0.024F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "barba_12", 94, 17, -5.5F, -18F, -5.7F, 11F, 6F, 2F, 0.03F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(barba_larga, "barba_baja_13", 0, 34, -4F, -12F, -6.2F, 8F, 4F, 2F, 0.036F, 0F, 13F, 4.5F, 0F, 0F, 0F);
		caja(barba_larga, "trenza_14", 20, 34, -3.5F, -9F, -6.7F, 2F, 5F, 2F, 0F, 0F, 13F, 4.5F, 0F, 0F, 0F);
		caja(barba_larga, "trenza_15", 28, 34, 1.5F, -9F, -6.7F, 2F, 5F, 2F, 0.006F, 0F, 13F, 4.5F, 0F, 0F, 0F);
		caja(head, "bigote_16", 36, 34, -5F, -1.1F, -1F, 4F, 2F, 1F, 0.012F, 0F, -1.5F, -5F, 0F, 0F, -0.2094F);
		caja(head, "bigote_17", 46, 34, 1F, -1.1F, -1F, 4F, 2F, 1F, 0.018F, 0F, -1.5F, -5F, 0F, 0F, 0.2094F);
		caja(head, "pelo_18", 56, 34, -5.5F, -23F, 3.2F, 11F, 9F, 2F, 0.024F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "cinta_19", 82, 34, -5.5F, -24F, -5F, 11F, 2F, 10F, 0.03F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "pelo_arriba_20", 0, 46, -5F, -24.4F, -4.4F, 10F, 1F, 9F, 0.036F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(right_arm, "brazo_der_21", 38, 46, -2F, -1F, -2.5F, 4F, 10F, 5F, 0F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(left_arm, "brazo_izq_22", 56, 46, -2F, -1F, -2.5F, 4F, 10F, 5F, 0.006F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(right_arm, "hombrera_23", 74, 46, -2.5F, -1.5F, -3F, 5F, 3F, 6F, 0.012F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(left_arm, "hombrera_24", 96, 46, -2.5F, -1.5F, -3F, 5F, 3F, 6F, 0.018F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(right_arm, "mango_25", 0, 61, -0.5F, 7.5F, -11F, 1F, 1F, 15F, 0.024F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(right_arm, "martillo_26", 32, 61, -2.5F, 4.5F, -15F, 5F, 7F, 5F, 0.03F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(malla, 128, 128);
	}

	static LayerDefinition enanoMinero() {
		MeshDefinition malla = new MeshDefinition();
		PartDefinition root = malla.getRoot();
		PartDefinition body = parte(root, "body", 0F, 18F, 0F, 0F, 0F, 0F);
		PartDefinition head = parte(root, "head", 0F, 8F, 0F, 0F, 0F, 0F);
		PartDefinition barba_larga = parte(head, "barba_larga", 0F, 3F, -4.5F, 0F, 0F, 0F);
		PartDefinition pelo_largo = parte(head, "pelo_largo", 0F, -18F, 4F, 0F, 0F, 0F);
		PartDefinition capa = parte(body, "capa", 0F, -20F, 3F, 0.0873F, 0F, 0F);
		PartDefinition right_arm = parte(root, "right_arm", -8F, 9F, 0F, -0.6606F, 0.0644F, 0.0826F);
		PartDefinition left_arm = parte(root, "left_arm", 8F, 9F, 0F, 0.1037F, 0.0145F, -0.1389F);
		PartDefinition right_leg = parte(root, "right_leg", -3F, 18F, 0F, 0F, 0F, 0F);
		PartDefinition left_leg = parte(root, "left_leg", 3F, 18F, 0F, 0F, 0F, 0F);
		caja(right_leg, "pierna_der_0", 0, 0, -5F, -6F, -2.5F, 4F, 6F, 5F, 0F, 3F, 6F, 0F, 0F, 0F, 0F);
		caja(right_leg, "pierna_der_bota_1", 18, 0, -5.25F, -2F, -4.5F, 4F, 2F, 7F, 0.006F, 3F, 6F, 0F, 0F, 0F, 0F);
		caja(left_leg, "pierna_izq_2", 40, 0, 1F, -6F, -2.5F, 4F, 6F, 5F, 0.012F, -3F, 6F, 0F, 0F, 0F, 0F);
		caja(left_leg, "pierna_izq_bota_3", 58, 0, 0.75F, -2F, -4.5F, 4F, 2F, 7F, 0.018F, -3F, 6F, 0F, 0F, 0F, 0F);
		caja(body, "torso_4", 80, 0, -6F, -16F, -3.5F, 12F, 10F, 7F, 0.024F, 0F, 6F, 0F, 0F, 0F, 0F);
		caja(body, "bolsa_5", 0, 17, -7F, -9F, -4F, 3F, 4F, 3F, 0.03F, 0F, 6F, 0F, 0F, 0F, 0F);
		caja(head, "cabeza_6", 12, 17, -5F, -24F, -4.5F, 10F, 8F, 9F, 0.036F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "oreja_7", 50, 17, -6F, -21.5F, -1F, 1F, 3F, 2F, 0F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "oreja_8", 56, 17, 5F, -21.5F, -1F, 1F, 3F, 2F, 0.006F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "nariz_9", 62, 17, -1.5F, -21F, -6.5F, 3F, 3F, 2F, 0.012F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "ceja_10", 72, 17, -4.5F, -22F, -5.3F, 3F, 1F, 1F, 0.018F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "ceja_11", 80, 17, 1.5F, -22F, -5.3F, 3F, 1F, 1F, 0.024F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "barba_12", 88, 17, -5.5F, -18F, -5.7F, 11F, 6F, 2F, 0.03F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(barba_larga, "barba_baja_13", 0, 34, -4F, -12F, -6.2F, 8F, 4F, 2F, 0.036F, 0F, 13F, 4.5F, 0F, 0F, 0F);
		caja(barba_larga, "barba_punta_14", 20, 34, -2F, -8F, -6.4F, 4F, 3F, 2F, 0F, 0F, 13F, 4.5F, 0F, 0F, 0F);
		caja(head, "bigote_15", 32, 34, -5F, -1.1F, -1F, 4F, 2F, 1F, 0.006F, 0F, -1.5F, -5F, 0F, 0F, -0.2094F);
		caja(head, "bigote_16", 42, 34, 1F, -1.1F, -1F, 4F, 2F, 1F, 0.012F, 0F, -1.5F, -5F, 0F, 0F, 0.2094F);
		caja(head, "casco_17", 52, 34, -5.5F, -26F, -5F, 11F, 4F, 10F, 0.018F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "casco_ala_18", 0, 48, -6F, -23F, -5.5F, 12F, 1F, 11F, 0.024F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "casco_cresta_19", 46, 48, -1F, -27F, -4F, 2F, 1F, 8F, 0.03F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(head, "lampara_20", 66, 48, -1.5F, -26.2F, -6F, 3F, 3F, 1F, 0.036F, 0F, 16F, 0F, 0F, 0F, 0F);
		caja(right_arm, "brazo_der_21", 74, 48, -2F, -1F, -2.5F, 4F, 10F, 5F, 0F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(left_arm, "brazo_izq_22", 92, 48, -2F, -1F, -2.5F, 4F, 10F, 5F, 0.006F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(right_arm, "hombrera_23", 0, 63, -2.5F, -1.5F, -3F, 5F, 3F, 6F, 0.012F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(left_arm, "hombrera_24", 22, 63, -2.5F, -1.5F, -3F, 5F, 3F, 6F, 0.018F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(right_arm, "mango_25", 44, 63, -0.5F, 7.5F, -13F, 1F, 1F, 17F, 0.024F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(right_arm, "pico_26", 80, 63, -1F, 6F, -14F, 2F, 4F, 2F, 0.03F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(right_arm, "pico_a_27", 88, 63, -0.5F, 1.5F, -13.5F, 1F, 5F, 2F, 0.036F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(right_arm, "pico_b_28", 94, 63, -0.5F, 9.5F, -13.5F, 1F, 5F, 2F, 0F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(malla, 128, 128);
	}

	static LayerDefinition elfoGuerrero() {
		MeshDefinition malla = new MeshDefinition();
		PartDefinition root = malla.getRoot();
		PartDefinition body = parte(root, "body", 0F, 9F, 0F, 0F, 0F, 0F);
		PartDefinition head = parte(root, "head", 0F, -3F, 0F, 0F, 0F, 0F);
		PartDefinition barba_larga = parte(head, "barba_larga", 0F, 14F, -4.5F, 0F, 0F, 0F);
		PartDefinition pelo_largo = parte(head, "pelo_largo", 0F, -7F, 4F, 0F, 0F, 0F);
		PartDefinition capa = parte(body, "capa", 0F, -11F, 3F, 0.0873F, 0F, 0F);
		PartDefinition right_arm = parte(root, "right_arm", -5.5F, -2F, 0F, -0.6083F, 0.06F, 0.0859F);
		PartDefinition left_arm = parte(root, "left_arm", 5.5F, -2F, 0F, 0.0868F, 0.0091F, -0.1043F);
		PartDefinition right_leg = parte(root, "right_leg", -2.5F, 9F, 0F, 0F, 0F, 0F);
		PartDefinition left_leg = parte(root, "left_leg", 2.5F, 9F, 0F, 0F, 0F, 0F);
		caja(right_leg, "pierna_der_0", 0, 0, -4F, -15F, -1.5F, 3F, 15F, 3F, 0F, 2.5F, 15F, 0F, 0F, 0F, 0F);
		caja(right_leg, "bota_1", 12, 0, -4F, -1F, -3.5F, 3F, 1F, 5F, 0.006F, 2.5F, 15F, 0F, 0F, 0F, 0F);
		caja(left_leg, "pierna_izq_2", 28, 0, 1F, -15F, -1.5F, 3F, 15F, 3F, 0.012F, -2.5F, 15F, 0F, 0F, 0F, 0F);
		caja(left_leg, "bota_3", 40, 0, 1F, -1F, -3.5F, 3F, 1F, 5F, 0.018F, -2.5F, 15F, 0F, 0F, 0F, 0F);
		caja(body, "torso_4", 56, 0, -4F, -27F, -2F, 8F, 12F, 4F, 0.024F, 0F, 15F, 0F, 0F, 0F, 0F);
		caja(body, "hombrera_5", 80, 0, -2F, -2F, -2.5F, 4F, 3F, 5F, 0.03F, -5.5F, -11F, 0F, 0F, 0F, -0.2443F);
		caja(body, "hombrera_6", 98, 0, -2F, -2F, -2.5F, 4F, 3F, 5F, 0.036F, 5.5F, -11F, 0F, 0F, 0F, 0.2443F);
		caja(head, "cabeza_7", 0, 18, -4F, -35F, -3.5F, 8F, 8F, 7F, 0F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(head, "nariz_8", 30, 18, -0.5F, -31.5F, -4.5F, 1F, 2F, 1F, 0.006F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(head, "oreja_9", 34, 18, -0.5F, -1F, 0F, 1F, 2F, 6F, 0.012F, -4.5F, -4F, -1F, 0.4054F, -0.5212F, -0.2106F);
		caja(head, "oreja_10", 48, 18, -0.5F, -1F, 0F, 1F, 2F, 6F, 0.018F, 4.5F, -4F, -1F, 0.4054F, 0.5212F, 0.2106F);
		caja(head, "pelo_arriba_11", 62, 18, -4.5F, -36F, -4F, 9F, 2F, 8F, 0.024F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(pelo_largo, "pelo_atras_12", 96, 18, -4.5F, -35F, 3F, 9F, 15F, 2F, 0.03F, 0F, 34F, -4F, 0F, 0F, 0F);
		caja(head, "mechon_13", 118, 18, -5F, -35F, -3.7F, 1F, 11F, 2F, 0.036F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(head, "mechon_14", 0, 35, 4F, -35F, -3.7F, 1F, 11F, 2F, 0F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(capa, "capa_15", 6, 35, -5F, 0F, -0.2F, 10F, 21F, 1F, 0.006F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(body, "capucha_16", 28, 35, -5.5F, -28F, -2.5F, 11F, 3F, 7F, 0.012F, 0F, 15F, 0F, 0F, 0F, 0F);
		caja(right_arm, "brazo_der_17", 64, 35, -1.5F, -1F, -1.5F, 3F, 13F, 3F, 0.018F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(left_arm, "brazo_izq_18", 76, 35, -1.5F, -1F, -1.5F, 3F, 13F, 3F, 0.024F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(right_arm, "daga_mango_19", 88, 35, -0.5F, 10.5F, -5F, 1F, 1F, 4F, 0.03F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(right_arm, "daga_guarda_20", 98, 35, -1F, 9.5F, -5.5F, 2F, 3F, 1F, 0.036F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(right_arm, "daga_hoja_21", 104, 35, -0.5F, 10F, -14.5F, 1F, 2F, 9F, 0F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(body, "daga2_22", 0, 57, -0.5F, 0F, -3F, 1F, 2F, 7F, 0.006F, 5F, 1F, 0F, 0.6109F, 0F, 0F);
		return LayerDefinition.create(malla, 128, 128);
	}

	static LayerDefinition elfoHechicero() {
		MeshDefinition malla = new MeshDefinition();
		PartDefinition root = malla.getRoot();
		PartDefinition body = parte(root, "body", 0F, 9F, 0F, 0F, 0F, 0F);
		PartDefinition head = parte(root, "head", 0F, -3F, 0F, 0F, 0F, 0F);
		PartDefinition barba_larga = parte(head, "barba_larga", 0F, 14F, -4.5F, 0F, 0F, 0F);
		PartDefinition pelo_largo = parte(head, "pelo_largo", 0F, -7F, 4F, 0F, 0F, 0F);
		PartDefinition capa = parte(body, "capa", 0F, -11F, 3F, 0.0873F, 0F, 0F);
		PartDefinition right_arm = parte(root, "right_arm", -5.5F, -2F, 0F, -0.87F, 0.0802F, 0.0675F);
		PartDefinition left_arm = parte(root, "left_arm", 5.5F, -2F, 0F, 0.0868F, 0.0091F, -0.1043F);
		PartDefinition right_leg = parte(root, "right_leg", -2.5F, 9F, 0F, 0F, 0F, 0F);
		PartDefinition left_leg = parte(root, "left_leg", 2.5F, 9F, 0F, 0F, 0F, 0F);
		caja(body, "tunica_0", 0, 0, -4.5F, -15F, -3F, 9F, 14F, 6F, 0F, 0F, 15F, 0F, 0F, 0F, 0F);
		caja(right_leg, "pie_1", 30, 0, -3.5F, -1F, -4F, 3F, 1F, 6F, 0.006F, 2.5F, 15F, 0F, 0F, 0F, 0F);
		caja(left_leg, "pie_2", 48, 0, 0.5F, -1F, -4F, 3F, 1F, 6F, 0.012F, -2.5F, 15F, 0F, 0F, 0F, 0F);
		caja(body, "torso_3", 66, 0, -4F, -27F, -2F, 8F, 12F, 4F, 0.018F, 0F, 15F, 0F, 0F, 0F, 0F);
		caja(body, "hombrera_4", 90, 0, -2F, -2F, -2.5F, 4F, 3F, 5F, 0.024F, -5.5F, -11F, 0F, 0F, 0F, -0.2443F);
		caja(body, "hombrera_5", 108, 0, -2F, -2F, -2.5F, 4F, 3F, 5F, 0.03F, 5.5F, -11F, 0F, 0F, 0F, 0.2443F);
		caja(head, "cabeza_6", 0, 20, -4F, -35F, -3.5F, 8F, 8F, 7F, 0.036F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(head, "nariz_7", 30, 20, -0.5F, -31.5F, -4.5F, 1F, 2F, 1F, 0F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(head, "oreja_8", 34, 20, -0.5F, -1F, 0F, 1F, 2F, 6F, 0.006F, -4.5F, -4F, -1F, 0.4054F, -0.5212F, -0.2106F);
		caja(head, "oreja_9", 48, 20, -0.5F, -1F, 0F, 1F, 2F, 6F, 0.012F, 4.5F, -4F, -1F, 0.4054F, 0.5212F, 0.2106F);
		caja(head, "pelo_arriba_10", 62, 20, -4.5F, -36F, -4F, 9F, 2F, 8F, 0.018F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(pelo_largo, "pelo_atras_11", 96, 20, -4.5F, -35F, 3F, 9F, 18F, 2F, 0.024F, 0F, 34F, -4F, 0F, 0F, 0F);
		caja(head, "mechon_12", 118, 20, -5F, -35F, -3.7F, 1F, 11F, 2F, 0.03F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(head, "mechon_13", 0, 40, 4F, -35F, -3.7F, 1F, 11F, 2F, 0.036F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(head, "corona_14", 6, 40, -5F, -34F, -4.5F, 10F, 1F, 9F, 0F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(head, "corona_punta_15", 44, 40, -3.5F, -36F, -5F, 1F, 2F, 1F, 0.006F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(head, "corona_punta_16", 48, 40, -0.5F, -38F, -5F, 1F, 4F, 1F, 0.012F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(head, "corona_punta_17", 52, 40, 2.5F, -36F, -5F, 1F, 2F, 1F, 0.018F, 0F, 27F, 0F, 0F, 0F, 0F);
		caja(right_arm, "brazo_der_18", 56, 40, -1.5F, -1F, -1.5F, 3F, 13F, 3F, 0.024F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(left_arm, "brazo_izq_19", 68, 40, -1.5F, -1F, -1.5F, 3F, 13F, 3F, 0.03F, 0F, 0F, 0F, 0F, 0F, 0F);
		caja(right_arm, "baston_20", 80, 40, -7.5F, -33F, -10.5F, 1F, 33F, 1F, 0.036F, 7.2168F, 16.046F, 19.9172F, 0.8727F, 0F, -0.1047F);
		caja(right_arm, "baston_aro_21", 84, 40, -8.5F, -33F, -11.5F, 3F, 1F, 3F, 0F, 7.2168F, 16.046F, 19.9172F, 0.8727F, 0F, -0.1047F);
		caja(right_arm, "cristal_22", 96, 40, -1F, -2.5F, -1F, 2F, 5F, 2F, 0.006F, -1.3629F, 1.3826F, -14.0883F, 1.0353F, -0.4718F, -0.7584F);
		caja(right_arm, "garra_23", 104, 40, -9.5F, -37F, -10.5F, 1F, 4F, 1F, 0.012F, 7.2168F, 16.046F, 19.9172F, 0.8727F, 0F, -0.1047F);
		caja(right_arm, "garra_24", 108, 40, -5.5F, -37F, -10.5F, 1F, 4F, 1F, 0.018F, 7.2168F, 16.046F, 19.9172F, 0.8727F, 0F, -0.1047F);
		return LayerDefinition.create(malla, 128, 128);
	}
}
