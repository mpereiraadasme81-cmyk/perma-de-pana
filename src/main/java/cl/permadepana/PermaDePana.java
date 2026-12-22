package cl.permadepana;

import cl.permadepana.contenido.Contenido;
import cl.permadepana.eventos.Eventos;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PermaDePana implements ModInitializer {
	public static final String MOD_ID = "perma_de_pana";
	public static final Logger LOGGER = LoggerFactory.getLogger("Perma De Pana");

	public static Identifier id(String ruta) {
		return Identifier.fromNamespaceAndPath(MOD_ID, ruta);
	}

	@Override
	public void onInitialize() {
		Config.cargar();
		Contenido.registrar();
		PayloadTypeRegistry.clientboundPlay().register(EstadoPayload.TYPE, EstadoPayload.CODEC);

		ServerLifecycleEvents.SERVER_STARTED.register(Calendario::alIniciarServidor);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> Calendario.alDetenerServidor());
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			Calendario.tick(server);
			Eventos.tick(server);
			Hordas.tick();
		});
		ServerPlayConnectionEvents.JOIN.register((conexion, sender, server) -> Calendario.alEntrar(conexion.getPlayer()));
		CommandRegistrationCallback.EVENT.register((dispatcher, registros, entorno) -> Comandos.registrar(dispatcher));

		Dificultad.registrar();
		Hordas.registrar();
		Eventos.registrar();
	}
}
