package cl.permadepana.eventos;

import cl.permadepana.Config;

/** Sube el límite de mobs hostiles solo mientras el overworld calcula sus apariciones. */
public final class LimiteDeMobs {
	private static boolean aumentado;

	private LimiteDeMobs() {
	}

	public static void aumentar(boolean valor) {
		aumentado = valor;
	}

	public static int ajustar(int limite) {
		return aumentado ? (int)Math.round(limite * Config.get().mobsLunaDeSangre) : limite;
	}
}
