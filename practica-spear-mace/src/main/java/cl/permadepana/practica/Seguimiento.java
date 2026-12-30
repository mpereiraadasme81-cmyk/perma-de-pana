package cl.permadepana.practica;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.EntityHitResult;
import org.jspecify.annotations.Nullable;

/** Mide altura, velocidad, tiempo en el aire, swaps y daño, y lo muestra en la action bar. */
final class Seguimiento {
	/** Cuánto se queda en pantalla la info del último golpe. */
	private static final int TICKS_INFO_GOLPE = 60;
	/** Más que esto en un tick es un teletransporte (perla), no velocidad. */
	private static final double SALTO_MAXIMO = 8.0;

	private Seguimiento() {
	}

	private static long ahora(MinecraftServer servidor) {
		return servidor.getTickCount();
	}

	static int alturaSobreSuelo(ServerPlayer jugador) {
		int suelo = jugador.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(jugador.getX()), Mth.floor(jugador.getZ()));
		return Math.max(0, Mth.floor(jugador.getY()) - suelo);
	}

	static void alTerminarTick(MinecraftServer servidor) {
		long tick = ahora(servidor);
		for (ServerPlayer jugador : servidor.getPlayerList().getPlayers()) {
			Estado e = Estado.de(jugador.getUUID());

			double x = jugador.getX(), y = jugador.getY(), z = jugador.getZ();
			if (e.tienePos) {
				double dx = x - e.x, dy = y - e.y, dz = z - e.z;
				double paso = Math.sqrt(dx * dx + dy * dy + dz * dz);
				if (paso < SALTO_MAXIMO) {
					e.velocidad = paso * 20.0;
				}
			}
			e.x = x;
			e.y = y;
			e.z = z;
			e.tienePos = true;

			e.altura = alturaSobreSuelo(jugador);
			e.planeando = jugador.isFallFlying();
			if (!jugador.onGround()) {
				e.ticksAire++;
				e.alturaMaxVuelo = Math.max(e.alturaMaxVuelo, e.altura);
			} else if (e.ticksAire > 0) {
				e.ticksAireUltimo = e.ticksAire;
				e.alturaMaxUltimo = e.alturaMaxVuelo;
				e.ticksAire = 0;
				e.alturaMaxVuelo = 0;
			}

			int slot = jugador.getInventory().getSelectedSlot();
			if (slot != e.slotFinTick) {
				if (e.slotFinTick >= 0) {
					e.itemAntesDelCambio = nombre(jugador.getInventory().getItem(e.slotFinTick));
					e.tickCambio = tick;
				}
				e.slotFinTick = slot;
			}

			if (e.hud) {
				jugador.connection.send(new ClientboundSetActionBarTextPacket(hud(e, tick)));
			}
		}
	}

	static InteractionResult alAtacar(Player atacante, Level nivel, InteractionHand mano, Entity objetivo, @Nullable EntityHitResult golpe) {
		if (atacante instanceof ServerPlayer jugador) {
			Estado e = Estado.de(jugador.getUUID());
			long tick = ahora(jugador.level().getServer());
			int slot = jugador.getInventory().getSelectedSlot();

			e.tickGolpe = tick;
			e.arma = nombre(jugador.getMainHandItem());
			if (e.slotFinTick >= 0 && slot != e.slotFinTick) {
				// Cambió de slot y atacó en el mismo tick: esto es el attribute swap.
				e.ticksDesdeSwap = 0;
				e.armaAnterior = nombre(jugador.getInventory().getItem(e.slotFinTick));
			} else {
				e.ticksDesdeSwap = (int)Math.min(999, tick - e.tickCambio);
				e.armaAnterior = e.itemAntesDelCambio;
			}
			e.carga = Math.round(jugador.getAttackStrengthScale(0.5F) * 100);
			e.velocidadGolpe = e.velocidad;
			e.golpeEnElytra = e.planeando;
			e.caidaGolpe = jugador.onGround() ? 0 : Math.max(0, e.alturaMaxVuelo - alturaSobreSuelo(jugador));
			e.danio = -1;
			e.bloqueado = false;
		}
		return InteractionResult.PASS;
	}

	static void despuesDeDanio(LivingEntity herido, DamageSource fuente, float danioBase, float danio, boolean bloqueado) {
		if (!(fuente.getEntity() instanceof ServerPlayer jugador) || herido == jugador) {
			return;
		}
		Estado e = Estado.de(jugador.getUUID());
		long tick = ahora(jugador.level().getServer());
		if (tick - e.tickGolpe > 1) {
			return; // daño que no viene de un golpe cuerpo a cuerpo reciente
		}
		e.danio = danio;
		e.bloqueado = bloqueado;
		e.vidaObjetivo = herido.getHealth();
		e.totemsObjetivo = (herido.getMainHandItem().is(Items.TOTEM_OF_UNDYING) ? 1 : 0)
			+ (herido.getOffhandItem().is(Items.TOTEM_OF_UNDYING) ? 1 : 0);

		if (e.elytraActivo) {
			e.elytraGolpes++;
			e.elytraDanioTotal += danio;
			e.elytraDanioMax = Math.max(e.elytraDanioMax, danio);
			e.elytraVelMax = Math.max(e.elytraVelMax, e.velocidadGolpe);
		}
		if (e.registro) {
			chat(jugador, lineaGolpe(e));
		}
	}

	static Component nombre(ItemStack item) {
		return item.isEmpty() ? Component.literal("Mano") : item.getHoverName();
	}

	static void chat(ServerPlayer jugador, Component mensaje) {
		jugador.connection.send(new ClientboundSystemChatPacket(mensaje, false));
	}

	private static String decimal(double valor) {
		return String.format(java.util.Locale.ROOT, "%.1f", valor);
	}

	private static Component hud(Estado e, long tick) {
		if (tick - e.tickGolpe < TICKS_INFO_GOLPE) {
			return lineaGolpe(e);
		}
		MutableComponent linea = Component.empty();
		if (e.elytraActivo) {
			linea.append(Component.literal("[Elytra " + e.elytraGolpes + " golpes] ").withStyle(ChatFormatting.LIGHT_PURPLE));
		}
		linea.append(etiqueta("Altura ")).append(valor(String.valueOf(e.altura)));
		linea.append(etiqueta("  Vel ")).append(valor(decimal(e.velocidad) + " b/s"));
		if (e.planeando) {
			linea.append(Component.literal("  ✈").withStyle(ChatFormatting.LIGHT_PURPLE));
		}
		if (e.ticksAire > 0) {
			linea.append(etiqueta("  Aire ")).append(valor(decimal(e.ticksAire / 20.0) + "s"));
		} else {
			linea.append(etiqueta("  Último vuelo ")).append(valor(decimal(e.ticksAireUltimo / 20.0) + "s, máx " + e.alturaMaxUltimo));
		}
		return linea;
	}

	static Component lineaGolpe(Estado e) {
		MutableComponent linea = Component.empty();
		linea.append(Component.literal("⚔ ").withStyle(ChatFormatting.GOLD)).append(e.arma.copy().withStyle(ChatFormatting.WHITE));

		if (e.ticksDesdeSwap == 0) {
			linea.append(Component.literal("  swap mismo tick ✔").withStyle(ChatFormatting.GREEN));
			linea.append(Component.literal(" (desde ").withStyle(ChatFormatting.DARK_GREEN))
				.append(e.armaAnterior.copy().withStyle(ChatFormatting.DARK_GREEN))
				.append(Component.literal(")").withStyle(ChatFormatting.DARK_GREEN));
		} else if (e.ticksDesdeSwap <= 20) {
			linea.append(Component.literal("  swap hace " + e.ticksDesdeSwap + " ticks").withStyle(ChatFormatting.YELLOW));
		} else {
			linea.append(Component.literal("  sin swap").withStyle(ChatFormatting.GRAY));
		}

		linea.append(etiqueta("  carga ")).append(valor(e.carga + "%"));
		if (e.danio >= 0) {
			linea.append(etiqueta("  daño ")).append(Component.literal(decimal(e.danio)).withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
			if (e.bloqueado) {
				linea.append(Component.literal(" (bloqueado)").withStyle(ChatFormatting.DARK_RED));
			}
			linea.append(etiqueta("  objetivo ")).append(valor(decimal(e.vidaObjetivo) + "♥"));
			if (e.totemsObjetivo > 0) {
				linea.append(Component.literal(" tótems " + e.totemsObjetivo).withStyle(ChatFormatting.YELLOW));
			}
		}
		if (e.caidaGolpe > 0) {
			linea.append(etiqueta("  caída ")).append(valor(e.caidaGolpe + " bl"));
		}
		if (e.golpeEnElytra) {
			linea.append(Component.literal("  ✈ " + decimal(e.velocidadGolpe) + " b/s").withStyle(ChatFormatting.LIGHT_PURPLE));
		}
		return linea;
	}

	private static MutableComponent etiqueta(String texto) {
		return Component.literal(texto).withStyle(ChatFormatting.AQUA);
	}

	private static MutableComponent valor(String texto) {
		return Component.literal(texto).withStyle(ChatFormatting.WHITE);
	}
}
