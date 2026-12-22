package cl.permadepana;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Avisa al cliente si debe pintar la luna de sangre. */
public record EstadoPayload(boolean lunaDeSangre) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<EstadoPayload> TYPE = new CustomPacketPayload.Type<>(PermaDePana.id("estado"));
	public static final StreamCodec<RegistryFriendlyByteBuf, EstadoPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.BOOL, EstadoPayload::lunaDeSangre, EstadoPayload::new
	);

	@Override
	public Type<EstadoPayload> type() {
		return TYPE;
	}
}
