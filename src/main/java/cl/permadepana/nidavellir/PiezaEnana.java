package cl.permadepana.nidavellir;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/** Base de las piezas grandes: usa coordenadas del mundo y un azar que depende solo de la posición, igual en todos los chunks. */
abstract class PiezaEnana extends StructurePiece {
	protected PiezaEnana(StructurePieceType tipo, BoundingBox caja) {
		super(tipo, 0, caja);
	}

	protected PiezaEnana(StructurePieceType tipo, CompoundTag datos) {
		super(tipo, datos);
	}

	protected static int azar(int x, int y, int z, int limite) {
		return (int)Math.floorMod(Mth.getSeed(x, y, z) >> 16, (long)limite);
	}

	protected static void colocar(WorldGenLevel mundo, BoundingBox zona, BlockPos pos, BlockState estado) {
		if (!zona.isInside(pos)) {
			return;
		}
		mundo.setBlock(pos, estado, Block.UPDATE_CLIENTS);
		Block bloque = estado.getBlock();
		if (bloque instanceof FenceBlock || bloque instanceof WallBlock || bloque instanceof IronBarsBlock || bloque instanceof StairBlock) {
			mundo.getChunk(pos).markPosForPostProcessing(pos);
		}
	}

	protected void rellenarAbajo(WorldGenLevel mundo, BoundingBox zona, BlockPos desde, BlockState estado) {
		if (!zona.isInside(desde)) {
			return;
		}
		BlockPos.MutableBlockPos pos = desde.mutable();
		while (pos.getY() > mundo.getMinY() + 1 && this.isReplaceableByStructures(mundo.getBlockState(pos))) {
			mundo.setBlock(pos, estado, Block.UPDATE_CLIENTS);
			pos.move(0, -1, 0);
		}
	}
}
