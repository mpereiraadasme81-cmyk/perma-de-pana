package cl.permadepana;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public final class Avisos {
	private Avisos() {
	}

	public static void chat(MinecraftServer server, String texto, ChatFormatting color) {
		server.getPlayerList().broadcastSystemMessage(
			Component.literal("[Perma De Pana] ").withStyle(ChatFormatting.GOLD).append(Component.literal(texto).withStyle(color)), false
		);
	}

	public static void titulo(MinecraftServer server, String titulo, String subtitulo, ChatFormatting color) {
		server.getPlayerList().broadcastAll(new ClientboundSetSubtitleTextPacket(Component.literal(subtitulo).withStyle(ChatFormatting.GRAY)));
		server.getPlayerList().broadcastAll(new ClientboundSetTitleTextPacket(Component.literal(titulo).withStyle(color, ChatFormatting.BOLD)));
	}

	public static void sonido(MinecraftServer server, Holder<SoundEvent> sonido, float tono) {
		for (ServerPlayer jugador : server.getPlayerList().getPlayers()) {
			jugador.connection.send(new ClientboundSoundPacket(
				sonido, SoundSource.AMBIENT, jugador.getX(), jugador.getY(), jugador.getZ(), 1.0F, tono, jugador.getRandom().nextLong()
			));
		}
	}
}
