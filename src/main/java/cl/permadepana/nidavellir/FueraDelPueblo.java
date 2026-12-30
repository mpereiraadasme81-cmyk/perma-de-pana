package cl.permadepana.nidavellir;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;

/** Filtro de generación que descarta los chunks del pueblo enano, para que no le caiga lava encima ni a sus caminos. */
public final class FueraDelPueblo implements PlacementFilter {
	private static final FueraDelPueblo UNICO = new FueraDelPueblo();
	public static final MapCodec<FueraDelPueblo> CODEC = MapCodec.unit(() -> UNICO);

	private FueraDelPueblo() {
	}

	@Override
	public boolean shouldPlace(PlacementContext contexto, RandomSource azar, BlockPos pos) {
		var chunk = contexto.level().getChunk(pos);
		return contexto.level().registryAccess().lookupOrThrow(Registries.STRUCTURE).stream()
			.noneMatch(estructura -> estructura instanceof PuebloEnano && !chunk.getReferencesForStructure(estructura).isEmpty());
	}

	@Override
	public MapCodec<FueraDelPueblo> codec() {
		return CODEC;
	}
}
