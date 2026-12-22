package cl.permadepana.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

/** Intensidad del rojo durante la luna de sangre, con una transición de 5 segundos. */
public final class CieloRojo {
	private static final float PASO = 1 / 100F;

	private static boolean activo;
	private static float anterior;
	private static float actual;

	private CieloRojo() {
	}

	static void activar(boolean valor) {
		activo = valor;
	}

	static void reiniciar() {
		activo = false;
		anterior = 0;
		actual = 0;
	}

	static void tick() {
		anterior = actual;
		actual = Math.clamp(actual + (activo ? PASO : -PASO), 0.0F, 1.0F);
	}

	public static float intensidad(float parcial) {
		Minecraft cliente = Minecraft.getInstance();
		return cliente.level != null && cliente.level.dimension() == Level.OVERWORLD ? Mth.lerp(parcial, anterior, actual) : 0;
	}

	public static Vector3fc cielo(Vector3fc color, float parcial) {
		return new Vector3f(color).lerp(new Vector3f(0.30F, 0.02F, 0.03F), intensidad(parcial) * 0.85F);
	}

	public static void niebla(Vector4f color, float parcial) {
		float t = intensidad(parcial) * 0.8F;
		color.x = Mth.lerp(t, color.x, 0.28F);
		color.y = Mth.lerp(t, color.y, 0.03F);
		color.z = Mth.lerp(t, color.z, 0.04F);
	}
}
