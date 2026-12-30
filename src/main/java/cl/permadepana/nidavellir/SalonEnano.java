package cl.permadepana.nidavellir;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** Ruinas de un salón enano, apoyadas en el piso de una caverna alta. */
public class SalonEnano extends Structure {
	public static final MapCodec<SalonEnano> CODEC = simpleCodec(SalonEnano::new);
	private static final int AIRE_NECESARIO = 9;

	public SalonEnano(Structure.StructureSettings ajustes) {
		super(ajustes);
	}

	@Override
	public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext contexto) {
		WorldgenRandom azar = contexto.random();
		int x = contexto.chunkPos().getMiddleBlockX();
		int z = contexto.chunkPos().getMiddleBlockZ();
		NoiseColumn columna = contexto.chunkGenerator().getBaseColumn(x, z, contexto.heightAccessor(), contexto.randomState());
		int techo = contexto.heightAccessor().getMaxY() - 30;
		int aire = 0;
		for (int y = techo; y > contexto.chunkGenerator().getSeaLevel() + 2; y--) {
			if (columna.isEmpty(y)) {
				aire++;
			} else {
				if (aire >= AIRE_NECESARIO && columna.isSolid(y)) {
					BlockPos piso = new BlockPos(x, y, z);
					return Optional.of(new Structure.GenerationStub(piso, piezas -> piezas.addPiece(new SalonEnanoPieza(azar, piso))));
				}
				aire = 0;
			}
		}
		return Optional.empty();
	}

	@Override
	public StructureType<?> type() {
		return Nidavellir.SALON;
	}
}
