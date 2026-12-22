package cl.permadepana;

import cl.permadepana.contenido.Contenido;
import cl.permadepana.eventos.Eventos;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** Vida, daño, hambre y botín según la etapa. */
public final class Dificultad {
	private static final Identifier VIDA_ID = PermaDePana.id("vida_etapa");

	private Dificultad() {
	}

	static void registrar() {
		ServerEntityEvents.ENTITY_LOAD.register((entidad, level) -> aplicarVida(entidad));
		LootTableEvents.MODIFY_DROPS.register((tabla, contexto, botin) -> modificarBotin(contexto, botin));
	}

	static void aplicarATodos(MinecraftServer server) {
		for (ServerLevel level : server.getAllLevels()) {
			for (Entity entidad : level.getAllEntities()) {
				aplicarVida(entidad);
			}
		}
	}

	private static void aplicarVida(Entity entidad) {
		if (!(entidad instanceof LivingEntity mob) || !(entidad instanceof Enemy)) {
			return;
		}

		AttributeInstance vida = mob.getAttribute(Attributes.MAX_HEALTH);
		if (vida == null) {
			return;
		}

		double extra = Calendario.etapa().alMenos(Etapa.HAMBRE) ? Config.get().vidaMobs - 1 : 0;
		AttributeModifier anterior = vida.getModifier(VIDA_ID);
		if ((anterior == null ? 0 : anterior.amount()) == extra) {
			return;
		}

		// Conserva la proporción de vida, para no curar ni herir a los mobs que ya estaban.
		float proporcion = mob.getHealth() / mob.getMaxHealth();
		if (extra == 0) {
			vida.removeModifier(VIDA_ID);
		} else {
			vida.addOrReplacePermanentModifier(new AttributeModifier(VIDA_ID, extra, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}
		mob.setHealth(proporcion * mob.getMaxHealth());
	}

	public static float ajustarDano(DamageSource fuente, float dano) {
		return Calendario.etapa().alMenos(Etapa.HAMBRE) && fuente.getEntity() instanceof Enemy ? dano * (float)Config.get().danoMobs : dano;
	}

	public static float ajustarHambre(Player jugador, float cansancio) {
		if (Calendario.etapa().alMenos(Etapa.HAMBRE)) {
			cansancio *= (float)Config.get().velocidadHambre;
		}
		if (jugador.hasEffect(Contenido.SACIEDAD)) {
			cansancio *= (float)Config.get().hambreConRacion;
		}
		return cansancio;
	}

	private static void modificarBotin(LootContext contexto, List<ItemStack> botin) {
		if (!Calendario.etapa().alMenos(Etapa.HAMBRE)
				|| !(contexto.getOptional(LootContextParams.THIS_ENTITY) instanceof LivingEntity mob)
				|| mob instanceof Player
				|| contexto.getOptional(LootContextParams.DAMAGE_SOURCE) == null) {
			return;
		}

		List<ItemStack> extra = new ArrayList<>();
		boolean doble = mob instanceof Enemy && Eventos.lunaDeSangreActiva(mob.level());
		for (ItemStack stack : botin) {
			if (doble) {
				extra.add(stack.copy());
			}
			if (stack.has(DataComponents.FOOD) && !stack.is(Items.ROTTEN_FLESH) && contexto.getRandom().nextDouble() < Config.get().probabilidadComidaExtra) {
				extra.add(stack.copyWithCount(1));
			}
		}
		botin.addAll(extra);
	}
}
