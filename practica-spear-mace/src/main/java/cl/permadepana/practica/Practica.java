package cl.permadepana.practica;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Mod de práctica de spear mace y elytra mace. Todo corre en el servidor (también el integrado de singleplayer). */
public class Practica implements ModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("Practica Spear Mace");

	@Override
	public void onInitialize() {
		ServerTickEvents.END_SERVER_TICK.register(Seguimiento::alTerminarTick);
		AttackEntityCallback.EVENT.register(Seguimiento::alAtacar);
		ServerLivingEntityEvents.AFTER_DAMAGE.register(Seguimiento::despuesDeDanio);
		CommandRegistrationCallback.EVENT.register((dispatcher, registros, entorno) -> Comandos.registrar(dispatcher));
		LOGGER.info("Práctica Spear Mace cargado");
	}
}
