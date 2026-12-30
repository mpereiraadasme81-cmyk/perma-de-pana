package cl.permadepana.runas;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleSmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;

/** Mesa de herrería: piedra rúnica + arma. El arma conserva todo lo suyo y su runa anterior, si tenía, se reemplaza. */
public class GrabarRuna extends SimpleSmithingRecipe {
	public static final MapCodec<GrabarRuna> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		Recipe.CommonInfo.MAP_CODEC.forGetter(r -> r.commonInfo),
		Ingredient.CODEC.fieldOf("runa").forGetter(r -> r.runa),
		Ingredient.CODEC.fieldOf("arma").forGetter(r -> r.arma)
	).apply(i, GrabarRuna::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, GrabarRuna> STREAM_CODEC = StreamCodec.composite(
		Recipe.CommonInfo.STREAM_CODEC, r -> r.commonInfo,
		Ingredient.CONTENTS_STREAM_CODEC, r -> r.runa,
		Ingredient.CONTENTS_STREAM_CODEC, r -> r.arma,
		GrabarRuna::new
	);
	public static final RecipeSerializer<GrabarRuna> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	private final Ingredient runa;
	private final Ingredient arma;

	public GrabarRuna(Recipe.CommonInfo comun, Ingredient runa, Ingredient arma) {
		super(comun);
		this.runa = runa;
		this.arma = arma;
	}

	@Override
	public ItemStack assemble(SmithingRecipeInput entrada) {
		Runa nueva = entrada.template().get(Runas.COMPONENTE);
		if (nueva == null || nueva == entrada.base().get(Runas.COMPONENTE)) {
			return ItemStack.EMPTY;
		}
		ItemStack resultado = entrada.base().copyWithCount(1);
		resultado.set(Runas.COMPONENTE, nueva);
		return resultado;
	}

	@Override
	public Optional<Ingredient> templateIngredient() {
		return Optional.of(this.runa);
	}

	@Override
	public Ingredient baseIngredient() {
		return this.arma;
	}

	@Override
	public Optional<Ingredient> additionIngredient() {
		return Optional.empty();
	}

	@Override
	public RecipeSerializer<GrabarRuna> getSerializer() {
		return SERIALIZER;
	}

	@Override
	protected PlacementInfo createPlacementInfo() {
		return PlacementInfo.create(List.of(this.runa, this.arma));
	}

	@Override
	public List<RecipeDisplay> display() {
		return List.of(new SmithingRecipeDisplay(this.runa.display(), this.arma.display(), SlotDisplay.Empty.INSTANCE, this.arma.display(),
			new SlotDisplay.ItemSlotDisplay(Items.SMITHING_TABLE)));
	}
}
