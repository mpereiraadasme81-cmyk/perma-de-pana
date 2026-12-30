package cl.permadepana.runas;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

/** Las runas que se pueden grabar en un arma. La piedra y el arma grabada llevan el mismo componente. */
public enum Runa implements StringRepresentable, TooltipProvider {
	/** Riqueza: suma niveles de botín a los que ya dé el encantamiento. */
	FEHU("fehu", "ᚠ Fehu", 2);

	public static final Codec<Runa> CODEC = StringRepresentable.fromEnum(Runa::values);
	public static final StreamCodec<ByteBuf, Runa> STREAM_CODEC = ByteBufCodecs.idMapper(i -> values()[i], Runa::ordinal);

	private final String nombre;
	private final String titulo;
	private final int botin;

	Runa(String nombre, String titulo, int botin) {
		this.nombre = nombre;
		this.titulo = titulo;
		this.botin = botin;
	}

	public int botin() {
		return this.botin;
	}

	@Override
	public String getSerializedName() {
		return this.nombre;
	}

	@Override
	public void addToTooltip(Item.TooltipContext contexto, Consumer<Component> salida, TooltipFlag opciones, DataComponentGetter componentes) {
		salida.accept(Component.literal(this.titulo + ": ")
			.append(Component.translatable("enchantment.minecraft.looting"))
			.append(" +" + this.botin)
			.withStyle(ChatFormatting.AQUA));
	}
}
