package cl.permadepana;

import cl.permadepana.eventos.Eventos;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public final class Comandos {
	private static final SimpleCommandExceptionType YA_INICIADO = new SimpleCommandExceptionType(
		Component.literal("El calendario ya empezó. Para cambiar el día usa /perma dia <número>.")
	);
	private static final SimpleCommandExceptionType SIN_EVENTOS = new SimpleCommandExceptionType(
		Component.literal("Los eventos empiezan en la etapa Hambre (día 5).")
	);
	private static final SimpleCommandExceptionType OTRO_EVENTO = new SimpleCommandExceptionType(
		Component.literal("Ya hay otro evento en curso. Termínalo con /perma evento terminar.")
	);

	private Comandos() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("perma")
			.then(Commands.literal("estado").executes(Comandos::estado))
			.then(Commands.literal("iniciar").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(c -> {
				if (Calendario.dia(c.getSource().getServer()) >= 0) {
					throw YA_INICIADO.create();
				}
				Calendario.fijarDia(c.getSource().getServer(), 0);
				return responder(c, "El calendario empezó: hoy es el día 0.");
			}))
			.then(Commands.literal("dia").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
				.then(Commands.argument("numero", IntegerArgument.integer(0, 30)).executes(c -> {
					int dia = IntegerArgument.getInteger(c, "numero");
					Calendario.fijarDia(c.getSource().getServer(), dia);
					return responder(c, "Ahora es el día " + dia + ".");
				})))
			.then(Commands.literal("evento").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
				.then(Commands.literal("luna").executes(c -> {
					comprobarEvento(Eventos.treguaActiva());
					Eventos.forzarLuna(c.getSource().getServer());
					return responder(c, "Luna de sangre activada.");
				}))
				.then(Commands.literal("tregua").executes(c -> {
					comprobarEvento(Eventos.lunaDeSangreActiva());
					Eventos.empezarTregua(c.getSource().getServer());
					return responder(c, "Tregua activada.");
				}))
				.then(Commands.literal("terminar").executes(c -> {
					Eventos.terminar(c.getSource().getServer());
					return responder(c, "Evento terminado.");
				})))
			.then(Commands.literal("recargar").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(c -> {
				Config.cargar();
				Dificultad.aplicarATodos(c.getSource().getServer());
				return responder(c, "Configuración recargada.");
			}))
		);
	}

	private static void comprobarEvento(boolean otroActivo) throws CommandSyntaxException {
		if (!Calendario.etapa().alMenos(Etapa.HAMBRE)) {
			throw SIN_EVENTOS.create();
		}
		if (otroActivo) {
			throw OTRO_EVENTO.create();
		}
	}

	private static int estado(CommandContext<CommandSourceStack> c) {
		MinecraftServer server = c.getSource().getServer();
		int dia = Calendario.dia(server);
		String texto = dia < 0 ? "El calendario todavía no empieza." : "Día " + dia + ", etapa " + Calendario.etapa().nombre + ". " + Eventos.describir(server);
		c.getSource().sendSuccess(() -> Component.literal(texto), false);
		return Math.max(0, dia);
	}

	private static int responder(CommandContext<CommandSourceStack> c, String texto) {
		c.getSource().sendSuccess(() -> Component.literal(texto), true);
		return 1;
	}
}
