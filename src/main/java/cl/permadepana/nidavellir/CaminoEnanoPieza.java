package cl.permadepana.nidavellir;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** Camino desde una puerta del pueblo hasta el piso de la caverna; cruza como puente donde hay vacío. */
public class CaminoEnanoPieza extends PiezaEnana {
	static final int PASOS_ABIERTOS = 4;
	private static final int ORILLA = 3;
	private static final int AIRE = 5;
	private static final int PASOS_ENTRE_PILARES = 8;

	private final BlockPos inicio;
	private final Direction salida;
	private final int[] alturas;
	/** Si no llega a piso firme, el final se cierra con baranda y queda como mirador. */
	private final boolean llega;

	public CaminoEnanoPieza(BlockPos inicio, Direction salida, int[] alturas, boolean llega) {
		super(Nidavellir.CAMINO_PIEZA, caja(inicio, salida, alturas));
		this.inicio = inicio;
		this.salida = salida;
		this.alturas = alturas;
		this.llega = llega;
	}

	public CaminoEnanoPieza(CompoundTag datos) {
		super(Nidavellir.CAMINO_PIEZA, datos);
		this.inicio = new BlockPos(datos.getIntOr("x", 0), datos.getIntOr("y", 0), datos.getIntOr("z", 0));
		this.salida = Direction.from2DDataValue(datos.getIntOr("salida", 0));
		this.alturas = datos.getIntArray("alturas").orElse(new int[0]);
		this.llega = datos.getBooleanOr("llega", true);
	}

	private static BoundingBox caja(BlockPos inicio, Direction salida, int[] alturas) {
		Direction lado = salida.getClockWise();
		BlockPos fin = inicio.relative(salida, alturas.length - 1);
		int bajo = Arrays.stream(alturas).min().orElse(inicio.getY());
		int alto = Arrays.stream(alturas).max().orElse(inicio.getY());
		return BoundingBox.fromCorners(inicio.relative(lado, ORILLA).atY(bajo - 1), fin.relative(lado, -ORILLA).atY(alto + AIRE));
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext contexto, CompoundTag datos) {
		datos.putInt("x", this.inicio.getX());
		datos.putInt("y", this.inicio.getY());
		datos.putInt("z", this.inicio.getZ());
		datos.putInt("salida", this.salida.get2DDataValue());
		datos.putIntArray("alturas", this.alturas);
		datos.putBoolean("llega", this.llega);
	}

	@Override
	public void postProcess(WorldGenLevel mundo, StructureManager estructuras, ChunkGenerator generador, RandomSource azar, BoundingBox zona, ChunkPos chunk, BlockPos referencia) {
		Direction lado = this.salida.getClockWise();
		for (int paso = 0; paso < this.alturas.length; paso++) {
			int alto = this.alturas[paso];
			int antes = paso == 0 ? this.inicio.getY() : this.alturas[paso - 1];
			boolean abierto = paso < 2 || this.llega && paso >= this.alturas.length - PASOS_ABIERTOS;
			boolean cierre = !this.llega && paso == this.alturas.length - 1;
			boolean pilar = paso % PASOS_ENTRE_PILARES == 4;
			for (int ancho = -ORILLA; ancho <= ORILLA; ancho++) {
				boolean orilla = Math.abs(ancho) == ORILLA;
				BlockPos piso = this.inicio.relative(this.salida, paso).relative(lado, ancho).atY(alto);
				for (int y = 1; y <= AIRE; y++) {
					colocar(mundo, zona, piso.above(y), Blocks.AIR.defaultBlockState());
				}
				Block bloque = azar(piso.getX(), alto, piso.getZ(), 4) == 0 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES;
				colocar(mundo, zona, piso, (orilla ? Blocks.POLISHED_DEEPSLATE : bloque).defaultBlockState());
				colocar(mundo, zona, piso.below(), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
				if (pilar && Math.abs(ancho) >= 2) {
					this.rellenarAbajo(mundo, zona, piso.below(2), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
				}
				if (cierre) {
					colocar(mundo, zona, piso.above(), Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState());
				} else if (!orilla) {
					if (alto < antes) {
						colocar(mundo, zona, piso.above(), Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, this.salida.getOpposite()));
					} else if (alto > antes) {
						colocar(mundo, zona, piso, Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, this.salida));
					}
				} else if (!abierto) {
					colocar(mundo, zona, piso.above(), Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState());
					if (alto < antes) {
						colocar(mundo, zona, piso.above(2), Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState());
					}
					if (pilar) {
						colocar(mundo, zona, piso.above(2), Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState());
						colocar(mundo, zona, piso.above(3), Blocks.LANTERN.defaultBlockState());
					}
				}
			}
		}
	}
}
