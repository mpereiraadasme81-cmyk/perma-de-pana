package cl.permadepana;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PermaDePana implements ModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("Perma De Pana");

	@Override
	public void onInitialize() {
		LOGGER.info("Perma De Pana cargado");
	}
}
