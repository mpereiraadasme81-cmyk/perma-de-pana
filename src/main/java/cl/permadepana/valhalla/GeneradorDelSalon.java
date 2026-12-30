package cl.permadepana.valhalla;

import cl.permadepana.PermaDePana;
import com.mojang.serialization.MapCodec;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.StructureSet;

/** Genera Valhalla: donde sea que vaya un muerto, sigue el salón. */
public class GeneradorDelSalon extends ChunkGenerator {
	private static final MapCodec<GeneradorDelSalon> CODEC = Biome.CODEC.fieldOf("biome").xmap(GeneradorDelSalon::new, g -> g.bioma);

	private final Holder<Biome> bioma;

	private GeneradorDelSalon(Holder<Biome> bioma) {
		super(new FixedBiomeSource(bioma));
		this.bioma = bioma;
	}

	static void registrar() {
		Registry.register(BuiltInRegistries.CHUNK_GENERATOR, PermaDePana.id("salon"), CODEC);
	}

	@Override
	protected MapCodec<? extends ChunkGenerator> codec() {
		return CODEC;
	}

	@Override
	public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> estructuras, RandomState azar, long semilla) {
		return ChunkGeneratorStructureState.createForFlat(azar, semilla, this.getOrigin(azar), this.biomeSource, Stream.empty());
	}

	@Override
	public CompletableFuture<ChunkAccess> buildTerrain(
		ChunkAccess chunk, Blender mezcla, RandomState azar, StructureManager estructuras, WorldGenRegion region, Set<Holder<Biome>> biomas
	) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int x0 = chunk.getPos().getMinBlockX();
		int z0 = chunk.getPos().getMinBlockZ();
		for (int y = Salon.FONDO; y <= Salon.CIMA; y++) {
			for (int x = 0; x < 16; x++) {
				for (int z = 0; z < 16; z++) {
					BlockState estado = Salon.bloque(x0 + x, y, z0 + z);
					if (estado != null) {
						chunk.setBlockState(pos.set(x, y, z), estado);
					}
				}
			}
		}
		return CompletableFuture.completedFuture(chunk);
	}

	@Override
	public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor alturas, RandomState azar) {
		NoiseColumn columna = new NoiseColumn(alturas.getMinY(), Salon.CIMA + 1 - alturas.getMinY());
		for (int y = Salon.FONDO; y <= Salon.CIMA; y++) {
			if (Salon.bloque(x, y, z) != null) {
				columna.setSolid(y);
			}
		}
		return columna;
	}

	@Override
	public int getSpawnHeight(LevelHeightAccessor alturas) {
		return Salon.SUELO + 1;
	}

	@Override
	public void addDebugScreenInfo(BiConsumer<String, String> agregar, RandomState azar, BlockPos pies, SamplerContext contexto) {
	}

	@Override
	public void spawnOriginalMobs(WorldGenRegion region) {
	}

	@Override
	public int getMinY() {
		return 0;
	}

	@Override
	public int getGenDepth() {
		return 256;
	}

	@Override
	public int getSeaLevel() {
		return -63;
	}
}
