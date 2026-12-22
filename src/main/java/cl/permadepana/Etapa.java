package cl.permadepana;

/** Etapas ya programadas. Las siguientes se agregan aquí, en orden de día. */
public enum Etapa {
	CALMA(0, "Calma", "Prepárate: el día 5 llega el hambre"),
	HAMBRE(5, "Hambre", "Algo hambriento camina entre los zombis");

	public final int desdeDia;
	public final String nombre;
	public final String lema;

	Etapa(int desdeDia, String nombre, String lema) {
		this.desdeDia = desdeDia;
		this.nombre = nombre;
		this.lema = lema;
	}

	public static Etapa delDia(int dia) {
		Etapa resultado = CALMA;
		for (Etapa etapa : values()) {
			if (dia >= etapa.desdeDia) {
				resultado = etapa;
			}
		}
		return resultado;
	}

	public boolean alMenos(Etapa otra) {
		return this.ordinal() >= otra.ordinal();
	}
}
