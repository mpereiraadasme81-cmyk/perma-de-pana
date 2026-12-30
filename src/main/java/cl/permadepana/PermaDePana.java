package cl.permadepana;

import cl.permadepana.valhalla.GuerreroDeOdin;
import cl.permadepana.valhalla.Valhalla;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PermaDePana implements ModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("Perma De Pana");

	public static Identifier id(String ruta) {
		return Identifier.fromNamespaceAndPath("perma_de_pana", ruta);
	}

	@Override
	public void onInitialize() {
		Tormenta.registrar();
		GuerreroDeOdin.registrar();
		Valhalla.registrar();
		LOGGER.info("Perma De Pana cargado");
	}
}
