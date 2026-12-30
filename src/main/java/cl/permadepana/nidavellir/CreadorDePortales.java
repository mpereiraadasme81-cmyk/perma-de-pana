package cl.permadepana.nidavellir;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Construye el portal de llegada en un piso firme cercano; si no hay, abre un espacio con su propia plataforma. */
final class CreadorDePortales {
	private static final int RADIO = 24;
	private static final int ANCHO = 2;
	private static final int ALTO = 3;

	private CreadorDePortales() {
	}

	static Marco crear(ServerLevel mundo, BlockPos cerca, Direction.Axis eje) {
		Direction derecha = Direction.get(Direction.AxisDirection.POSITIVE, eje);
		BlockPos lugar = buscarPiso(mundo, cerca, derecha);
		if (lugar == null) {
			int minimo = mundo.getMinY() + 40;
			int maximo = mundo.getMinY() + mundo.getLogicalHeight() - 16;
			lugar = mundo.getWorldBorder().clampToBounds(cerca.atY(Math.clamp(cerca.getY(), minimo, maximo)));
			despejar(mundo, lugar, derecha);
		}
		for (int i = -1; i <= ANCHO; i++) {
			for (int y = -1; y <= ALTO; y++) {
				if (i == -1 || i == ANCHO || y == -1 || y == ALTO) {
					mundo.setBlockAndUpdate(lugar.relative(derecha, i).above(y), PortalNidavellir.MARCO.defaultBlockState());
				}
			}
		}
		Marco marco = new Marco(lugar, eje, ANCHO, ALTO);
		marco.llenar(mundo);
		return marco;
	}

	private static BlockPos buscarPiso(ServerLevel mundo, BlockPos cerca, Direction derecha) {
		BlockPos mejor = null;
		double menor = Double.MAX_VALUE;
		int tope = mundo.getMinY() + mundo.getLogicalHeight() - ALTO - 2;
		for (BlockPos columna : BlockPos.spiralAround(cerca, RADIO, Direction.EAST, Direction.SOUTH)) {
			if (!mundo.getWorldBorder().isWithinBounds(columna)) {
				continue;
			}
			int alto = Math.min(tope, mundo.getHeight(Heightmap.Types.MOTION_BLOCKING, columna.getX(), columna.getZ()));
			for (int y = alto; y > mundo.getMinY() + 1; y--) {
				BlockPos pos = columna.atY(y);
				double distancia = cerca.distSqr(pos);
				if (distancia < menor && cabe(mundo, pos, derecha)) {
					menor = distancia;
					mejor = pos;
				}
			}
		}
		return mejor;
	}

	/** Pide piso sólido y espacio libre para el marco y para un paso por delante y por detrás. */
	private static boolean cabe(ServerLevel mundo, BlockPos pos, Direction derecha) {
		Direction adelante = derecha.getClockWise();
		for (int paso = -1; paso <= 1; paso++) {
			for (int i = -1; i <= ANCHO; i++) {
				BlockPos base = pos.relative(derecha, i).relative(adelante, paso);
				if (!mundo.getBlockState(base.below()).isSolid() || mundo.getBlockState(base.below()).is(Blocks.MAGMA_BLOCK)) {
					return false;
				}
				for (int y = 0; y <= ALTO; y++) {
					BlockState estado = mundo.getBlockState(base.above(y));
					if (!estado.canBeReplaced() || !estado.getFluidState().isEmpty()) {
						return false;
					}
				}
			}
		}
		return true;
	}

	private static void despejar(ServerLevel mundo, BlockPos lugar, Direction derecha) {
		Direction adelante = derecha.getClockWise();
		for (int paso = -2; paso <= 2; paso++) {
			for (int i = -2; i <= ANCHO + 1; i++) {
				for (int y = -1; y <= ALTO; y++) {
					BlockState estado = y == -1 ? PortalNidavellir.MARCO.defaultBlockState() : Blocks.AIR.defaultBlockState();
					mundo.setBlockAndUpdate(lugar.relative(derecha, i).relative(adelante, paso).above(y), estado);
				}
			}
		}
	}
}
