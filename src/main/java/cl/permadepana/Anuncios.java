package cl.permadepana;

import cl.permadepana.nidavellir.Nidavellir;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.Level;

/** Avisos que ven todos los jugadores conectados. */
public final class Anuncios {
	private static final int APARECER = 10;
	private static final int MANTENER = 100;
	private static final int DESAPARECER = 20;

	private static final FontDescription SIMBOLOS = new FontDescription.Resource(PermaDePana.id("simbolos"));
	private static final FontDescription RUNAS = new FontDescription.Resource(PermaDePana.id("runas"));
	/** Tres triángulos entrelazados, el símbolo nórdico de los caídos. */
	private static final String VALKNUT = "\uE000";

	private Anuncios() {
	}

	/** El mensaje de muerte del juego ya trae el nombre y la causa, y cada cliente lo muestra en su idioma. */
	public static void muerte(ServerPlayer jugador) {
		PlayerList jugadores = jugador.level().getServer().getPlayerList();
		Component causa = Component.empty().withStyle(estilo -> estilo.withFont(RUNAS)).append(jugador.getCombatTracker().getDeathMessage());
		jugadores.broadcastAll(new ClientboundSetTitlesAnimationPacket(APARECER, MANTENER, DESAPARECER));
		jugadores.broadcastAll(new ClientboundSetSubtitleTextPacket(causa));
		jugadores.broadcastAll(new ClientboundSetTitleTextPacket(
			Component.literal(VALKNUT).withStyle(estilo -> estilo.withFont(SIMBOLOS).withColor(ChatFormatting.DARK_RED))
		));
	}

	public static void totem(ServerPlayer jugador) {
		BlockPos pos = jugador.blockPosition();
		Component mensaje = Component.empty().withStyle(ChatFormatting.YELLOW)
			.append(jugador.getDisplayName())
			.append(" poppeó un tótem en ")
			.append(Component.literal("X: " + pos.getX() + ", Y: " + pos.getY() + ", Z: " + pos.getZ()).withStyle(ChatFormatting.GOLD))
			.append(" (" + nombre(jugador.level().dimension()) + ")");
		jugador.level().getServer().getPlayerList().broadcastSystemMessage(mensaje, false);
	}

	private static String nombre(ResourceKey<Level> dimension) {
		if (dimension == Level.OVERWORLD) {
			return "Overworld";
		} else if (dimension == Level.NETHER) {
			return "Nether";
		} else if (dimension == Level.END) {
			return "End";
		} else if (dimension == Nidavellir.DIMENSION) {
			return "Nidavellir";
		}
		return dimension.identifier().toString();
	}
}
