package cl.permadepana.practica;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;

/** /practica y sus subcomandos. Solo funcionan en singleplayer o LAN. */
final class Comandos {
	private static final Random AZAR = new Random();

	private static final String ARMADURA_MOB = "head:{id:\"minecraft:netherite_helmet\",count:1,components:{\"minecraft:enchantments\":{protection:4}}},"
		+ "chest:{id:\"minecraft:netherite_chestplate\",count:1,components:{\"minecraft:enchantments\":{protection:4}}},"
		+ "legs:{id:\"minecraft:netherite_leggings\",count:1,components:{\"minecraft:enchantments\":{protection:4}}},"
		+ "feet:{id:\"minecraft:netherite_boots\",count:1,components:{\"minecraft:enchantments\":{protection:4}}}";
	private static final String SIN_DROPS = "drop_chances:{mainhand:0f,offhand:0f,head:0f,chest:0f,legs:0f,feet:0f}";

	private Comandos() {
	}

	@FunctionalInterface
	private interface Accion {
		void ejecutar(ServerPlayer jugador, Estado estado) throws CommandSyntaxException;
	}

	private static LiteralArgumentBuilder<CommandSourceStack> sub(String nombre, Accion accion) {
		return Commands.literal(nombre).executes(ctx -> {
			CommandSourceStack fuente = ctx.getSource();
			if (fuente.getServer().isDedicatedServer()) {
				fuente.sendFailure(Component.literal("Práctica Spear Mace solo funciona en singleplayer o LAN."));
				return 0;
			}
			ServerPlayer jugador = fuente.getPlayerOrException();
			accion.ejecutar(jugador, Estado.de(jugador.getUUID()));
			return 1;
		});
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("practica")
			.executes(ctx -> {
				ServerPlayer jugador = ctx.getSource().getPlayerOrException();
				ayuda(jugador);
				return 1;
			})
			.then(sub("ayuda", (j, e) -> ayuda(j)))
			.then(sub("arena", (j, e) -> arena(j)))
			.then(Commands.literal("kit")
				.then(sub("spearmace", (j, e) -> kitSpearMace(j)))
				.then(sub("elytra", (j, e) -> kitElytra(j))))
			.then(Commands.literal("objetivo")
				.then(sub("quieto", (j, e) -> objetivo(j, "quieto")))
				.then(sub("totem", (j, e) -> objetivo(j, "totem")))
				.then(sub("movil", (j, e) -> objetivo(j, "movil"))))
			.then(sub("limpiar", (j, e) -> correr(j, "kill @e[tag=pp_obj]")))
			.then(Commands.literal("elytra")
				.then(sub("empezar", Comandos::elytraEmpezar))
				.then(sub("fin", Comandos::elytraFin)))
			.then(sub("hud", (j, e) -> {
				e.hud = !e.hud;
				aviso(j, "HUD " + (e.hud ? "activado" : "desactivado"));
			}))
			.then(sub("registro", (j, e) -> {
				e.registro = !e.registro;
				aviso(j, "Registro de golpes en el chat " + (e.registro ? "activado" : "desactivado"));
			}))
			.then(Commands.literal("hambre")
				.then(sub("infinita", (j, e) -> correr(j, "effect give @s minecraft:saturation infinite 0 true")))
				.then(sub("normal", (j, e) -> correr(j, "effect clear @s minecraft:saturation"))))
			.then(Commands.literal("caida")
				.then(sub("off", (j, e) -> correr(j, "gamerule fall_damage false")))
				.then(sub("on", (j, e) -> correr(j, "gamerule fall_damage true"))))
		);
	}

	/** Corre comandos como el jugador pero con permisos de servidor, sin mensajes. */
	static void correr(ServerPlayer jugador, String... comandos) {
		MinecraftServer servidor = jugador.level().getServer();
		CommandSourceStack fuente = servidor.createCommandSourceStack()
			.withSuppressedOutput()
			.withEntity(jugador)
			.withLevel(jugador.level())
			.withPosition(jugador.position())
			.withRotation(jugador.getRotationVector());
		for (String comando : comandos) {
			servidor.getCommands().performPrefixedCommand(fuente, comando);
		}
	}

	private static void aviso(ServerPlayer jugador, String texto) {
		Seguimiento.chat(jugador, Component.literal("[Práctica] ").withStyle(ChatFormatting.GOLD)
			.append(Component.literal(texto).withStyle(ChatFormatting.WHITE)));
	}

	private static void ayuda(ServerPlayer jugador) {
		List<String[]> lineas = List.of(
			new String[] {"arena", "piso de 61x61 y torre de altura donde estás parado"},
			new String[] {"kit spearmace", "kit de spear mace (como el de Dol8hin)"},
			new String[] {"kit elytra", "kit de elytra mace con cohetes"},
			new String[] {"objetivo quieto|totem|movil", "maniquí de 1024 de vida, objetivo con 2 tótems o corredor"},
			new String[] {"limpiar", "borra los objetivos"},
			new String[] {"elytra empezar", "te sube 60 bloques con el kit de elytra y pone 6 blancos abajo"},
			new String[] {"elytra fin", "resumen de la sesión de elytra"},
			new String[] {"hud", "muestra u oculta la info en la action bar"},
			new String[] {"registro", "anota cada golpe en el chat"},
			new String[] {"hambre infinita|normal", "saturación infinita o normal"},
			new String[] {"caida off|on", "sin o con daño de caída"});
		Seguimiento.chat(jugador, Component.literal("===== Práctica Spear Mace =====").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		for (String[] l : lineas) {
			Seguimiento.chat(jugador, Component.literal("/practica " + l[0]).withStyle(ChatFormatting.AQUA)
				.append(Component.literal("  " + l[1]).withStyle(ChatFormatting.GRAY)));
		}
	}

	private static void arena(ServerPlayer jugador) {
		correr(jugador,
			"gamerule keep_inventory true",
			"gamerule spawn_mobs false",
			"gamerule advance_time false",
			"gamerule advance_weather false",
			"time set day",
			"weather clear",
			"fill ~-30 ~-1 ~-30 ~30 ~-1 ~30 minecraft:smooth_sandstone",
			"fill ~-30 ~-1 ~ ~30 ~-1 ~ minecraft:black_concrete",
			"fill ~ ~-1 ~-30 ~ ~-1 ~30 minecraft:black_concrete",
			"fill ~-30 ~ ~-30 ~30 ~ ~-30 minecraft:barrier",
			"fill ~-30 ~ ~30 ~30 ~ ~30 minecraft:barrier",
			"fill ~-30 ~ ~-30 ~-30 ~ ~30 minecraft:barrier",
			"fill ~30 ~ ~-30 ~30 ~ ~30 minecraft:barrier",
			"fill ~-29 ~ ~-29 ~-29 ~9 ~-29 minecraft:white_wool",
			"fill ~-29 ~10 ~-29 ~-29 ~19 ~-29 minecraft:yellow_wool",
			"fill ~-29 ~20 ~-29 ~-29 ~29 ~-29 minecraft:orange_wool",
			"fill ~-29 ~30 ~-29 ~-29 ~39 ~-29 minecraft:red_wool",
			"fill ~-29 ~40 ~-29 ~-29 ~49 ~-29 minecraft:purple_wool",
			"fill ~-29 ~50 ~-29 ~-29 ~59 ~-29 minecraft:blue_wool",
			"setworldspawn ~ ~ ~");
		aviso(jugador, "Arena lista. Torre: blanco 0-9, amarillo 10-19, naranjo 20-29, rojo 30-39, morado 40-49, azul 50-59.");
	}

	private static String[] armaduraJugador(boolean elytra) {
		return new String[] {
			"item replace entity @s armor.head with minecraft:netherite_helmet[enchantments={protection:4,unbreaking:3,mending:1}]",
			elytra
				? "item replace entity @s armor.chest with minecraft:elytra[enchantments={unbreaking:3,mending:1}]"
				: "item replace entity @s armor.chest with minecraft:netherite_chestplate[enchantments={protection:4,unbreaking:3,mending:1}]",
			"item replace entity @s armor.legs with minecraft:netherite_leggings[enchantments={protection:4,unbreaking:3,mending:1}]",
			"item replace entity @s armor.feet with minecraft:netherite_boots[enchantments={protection:4,feather_falling:4,unbreaking:3,mending:1}]",
			"item replace entity @s weapon.offhand with minecraft:totem_of_undying"
		};
	}

	private static void kitSpearMace(ServerPlayer jugador) {
		correr(jugador, "clear @s", "effect clear @s");
		correr(jugador, armaduraJugador(false));
		correr(jugador,
			"item replace entity @s hotbar.0 with minecraft:netherite_spear[custom_name=\"Lanza Lunge\",enchantments={sharpness:5,lunge:3,unbreaking:3,mending:1}]",
			"item replace entity @s hotbar.1 with minecraft:ender_pearl 16",
			"item replace entity @s hotbar.2 with minecraft:golden_apple 64",
			"item replace entity @s hotbar.3 with minecraft:netherite_sword[enchantments={sharpness:5,unbreaking:3,mending:1}]",
			"item replace entity @s hotbar.4 with minecraft:mace[custom_name=\"Maza Density\",enchantments={density:5,wind_burst:3,unbreaking:3,mending:1}]",
			"item replace entity @s hotbar.5 with minecraft:wind_charge 64",
			"item replace entity @s hotbar.6 with minecraft:mace[custom_name=\"Maza Breach\",enchantments={breach:4,wind_burst:1,unbreaking:3,mending:1}]",
			"item replace entity @s hotbar.7 with minecraft:netherite_axe[enchantments={sharpness:5,unbreaking:3,mending:1}]",
			"item replace entity @s hotbar.8 with minecraft:shield[enchantments={unbreaking:3,mending:1}]");
		repuestos(jugador);
		aviso(jugador, "Kit spear mace: 1 lanza | 2 perlas | 3 manzanas | 4 espada | 5 maza Density | 6 cargas | 7 maza Breach | 8 hacha | 9 escudo");
	}

	private static void kitElytra(ServerPlayer jugador) {
		correr(jugador, "clear @s", "effect clear @s");
		correr(jugador, armaduraJugador(true));
		correr(jugador,
			"item replace entity @s hotbar.0 with minecraft:netherite_spear[custom_name=\"Lanza Lunge\",enchantments={sharpness:5,lunge:3,unbreaking:3,mending:1}]",
			"item replace entity @s hotbar.1 with minecraft:firework_rocket[fireworks={flight_duration:3}] 64",
			"item replace entity @s hotbar.2 with minecraft:golden_apple 64",
			"item replace entity @s hotbar.3 with minecraft:netherite_sword[enchantments={sharpness:5,unbreaking:3,mending:1}]",
			"item replace entity @s hotbar.4 with minecraft:mace[custom_name=\"Maza Density\",enchantments={density:5,wind_burst:3,unbreaking:3,mending:1}]",
			"item replace entity @s hotbar.5 with minecraft:wind_charge 64",
			"item replace entity @s hotbar.6 with minecraft:mace[custom_name=\"Maza Breach\",enchantments={breach:4,wind_burst:1,unbreaking:3,mending:1}]",
			"item replace entity @s hotbar.7 with minecraft:ender_pearl 16",
			"item replace entity @s hotbar.8 with minecraft:netherite_chestplate[enchantments={protection:4,unbreaking:3,mending:1}]");
		repuestos(jugador);
		aviso(jugador, "Kit elytra: 1 lanza | 2 cohetes | 3 manzanas | 4 espada | 5 maza Density | 6 cargas | 7 maza Breach | 8 perlas | 9 pechera (para cambiar)");
	}

	private static void repuestos(ServerPlayer jugador) {
		correr(jugador,
			"item replace entity @s inventory.0 with minecraft:ender_pearl 16",
			"item replace entity @s inventory.1 with minecraft:ender_pearl 16",
			"item replace entity @s inventory.2 with minecraft:wind_charge 64",
			"item replace entity @s inventory.3 with minecraft:wind_charge 64",
			"item replace entity @s inventory.4 with minecraft:totem_of_undying",
			"item replace entity @s inventory.5 with minecraft:totem_of_undying",
			"item replace entity @s inventory.6 with minecraft:totem_of_undying",
			"item replace entity @s inventory.7 with minecraft:golden_carrot 64",
			"item replace entity @s inventory.8 with minecraft:firework_rocket[fireworks={flight_duration:3}] 64");
	}

	private static void objetivo(ServerPlayer jugador, String tipo) {
		String comando = switch (tipo) {
			case "quieto" -> "summon minecraft:husk ^ ^ ^6 {Tags:[\"pp_obj\"],NoAI:1b,PersistenceRequired:1b,CustomName:\"Maniquí\",CustomNameVisible:1b,"
				+ "attributes:[{id:\"minecraft:max_health\",base:1024}],Health:1024f,equipment:{" + ARMADURA_MOB + "}," + SIN_DROPS + "}";
			case "totem" -> "summon minecraft:husk ^ ^ ^6 {Tags:[\"pp_obj\"],NoAI:1b,PersistenceRequired:1b,CustomName:\"Tótem x2\",CustomNameVisible:1b,"
				+ "equipment:{mainhand:{id:\"minecraft:totem_of_undying\",count:1},offhand:{id:\"minecraft:totem_of_undying\",count:1}," + ARMADURA_MOB + "}," + SIN_DROPS + "}";
			default -> "summon minecraft:husk ^ ^ ^10 {Tags:[\"pp_obj\"],PersistenceRequired:1b,CustomName:\"Corredor\",CustomNameVisible:1b,"
				+ "attributes:[{id:\"minecraft:max_health\",base:200},{id:\"minecraft:movement_speed\",base:0.32},{id:\"minecraft:attack_damage\",base:0}],"
				+ "Health:200f,equipment:{" + ARMADURA_MOB + "}," + SIN_DROPS + "}";
		};
		correr(jugador, comando);
	}

	private static void elytraEmpezar(ServerPlayer jugador, Estado e) {
		correr(jugador, "kill @e[tag=pp_obj]");
		kitElytra(jugador);
		// Blancos repartidos en el suelo, a 10-30 bloques del jugador.
		for (int i = 0; i < 6; i++) {
			double angulo = AZAR.nextDouble() * Math.PI * 2;
			double radio = 10 + AZAR.nextDouble() * 20;
			int bx = Mth.floor(jugador.getX() + Math.cos(angulo) * radio);
			int bz = Mth.floor(jugador.getZ() + Math.sin(angulo) * radio);
			int by = jugador.level().getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz);
			correr(jugador, String.format(Locale.ROOT,
				"summon minecraft:husk %d.5 %d %d.5 {Tags:[\"pp_obj\"],NoAI:1b,PersistenceRequired:1b,CustomName:\"Blanco\",CustomNameVisible:1b,Glowing:1b,"
					+ "attributes:[{id:\"minecraft:max_health\",base:1024}],Health:1024f,equipment:{%s},%s}",
				bx, by, bz, ARMADURA_MOB, SIN_DROPS));
		}
		correr(jugador, "tp @s ~ ~60 ~");
		e.elytraActivo = true;
		e.elytraInicio = jugador.level().getServer().getTickCount();
		e.elytraGolpes = 0;
		e.elytraDanioTotal = 0;
		e.elytraDanioMax = 0;
		e.elytraVelMax = 0;
		aviso(jugador, "Entrenador de elytra: estás 60 bloques arriba y hay 6 blancos brillando abajo. Planea, pica con la maza y rebota. /practica elytra fin para ver el resumen.");
	}

	private static void elytraFin(ServerPlayer jugador, Estado e) {
		if (!e.elytraActivo) {
			aviso(jugador, "No hay una sesión de elytra activa. Usa /practica elytra empezar.");
			return;
		}
		e.elytraActivo = false;
		double segundos = (jugador.level().getServer().getTickCount() - e.elytraInicio) / 20.0;
		float promedio = e.elytraGolpes == 0 ? 0 : e.elytraDanioTotal / e.elytraGolpes;
		Seguimiento.chat(jugador, Component.literal("===== Resumen elytra =====").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
		Seguimiento.chat(jugador, Component.literal(String.format(Locale.ROOT,
			"Golpes: %d  |  Daño total: %.1f  |  Promedio: %.1f  |  Máximo: %.1f", e.elytraGolpes, e.elytraDanioTotal, promedio, e.elytraDanioMax)));
		Seguimiento.chat(jugador, Component.literal(String.format(Locale.ROOT,
			"Velocidad máx. al golpear: %.1f b/s  |  Duración: %.0f s", e.elytraVelMax, segundos)));
		correr(jugador, "kill @e[tag=pp_obj]");
	}
}
