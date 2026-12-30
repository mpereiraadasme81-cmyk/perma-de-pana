package cl.permadepana.nidavellir;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** El hueco de un portal con su marco completo. La esquina es la inferior, hacia el lado negativo del eje. */
record Marco(BlockPos esquina, Direction.Axis eje, int ancho, int alto) {
	private static final int MAXIMO = 21;

	private static boolean hueco(BlockState estado) {
		return estado.isAir() || estado.is(PortalNidavellir.BLOQUE);
	}

	private static boolean marco(BlockGetter mundo, BlockPos pos) {
		return mundo.getBlockState(pos).is(PortalNidavellir.MARCO);
	}

	static Optional<Marco> buscarVacio(BlockGetter mundo, BlockPos pos) {
		return buscar(mundo, pos, Direction.Axis.X).filter(m -> m.vacio(mundo))
			.or(() -> buscar(mundo, pos, Direction.Axis.Z).filter(m -> m.vacio(mundo)));
	}

	/** Busca el marco que rodea a la posición: de 2x3 a 21x21 por dentro; las esquinas del marco son opcionales. */
	static Optional<Marco> buscar(BlockGetter mundo, BlockPos pos, Direction.Axis eje) {
		if (!hueco(mundo.getBlockState(pos))) {
			return Optional.empty();
		}
		Direction derecha = Direction.get(Direction.AxisDirection.POSITIVE, eje);
		BlockPos esquina = pos;
		for (int i = 0; i < MAXIMO && hueco(mundo.getBlockState(esquina.below())); i++) {
			esquina = esquina.below();
		}
		for (int i = 0; i < MAXIMO && hueco(mundo.getBlockState(esquina.relative(derecha, -1))); i++) {
			esquina = esquina.relative(derecha, -1);
		}
		int ancho = 0;
		while (ancho <= MAXIMO && hueco(mundo.getBlockState(esquina.relative(derecha, ancho)))) {
			ancho++;
		}
		int alto = 0;
		while (alto <= MAXIMO && hueco(mundo.getBlockState(esquina.above(alto)))) {
			alto++;
		}
		if (ancho < 2 || ancho > MAXIMO || alto < 3 || alto > MAXIMO) {
			return Optional.empty();
		}
		for (int i = 0; i < ancho; i++) {
			if (!marco(mundo, esquina.relative(derecha, i).below()) || !marco(mundo, esquina.relative(derecha, i).above(alto))) {
				return Optional.empty();
			}
		}
		for (int y = 0; y < alto; y++) {
			if (!marco(mundo, esquina.relative(derecha, -1).above(y)) || !marco(mundo, esquina.relative(derecha, ancho).above(y))) {
				return Optional.empty();
			}
			for (int i = 0; i < ancho; i++) {
				if (!hueco(mundo.getBlockState(esquina.relative(derecha, i).above(y)))) {
					return Optional.empty();
				}
			}
		}
		return Optional.of(new Marco(esquina.immutable(), eje, ancho, alto));
	}

	private int bloquesDePortal(BlockGetter mundo) {
		int total = 0;
		for (BlockPos pos : this.interior()) {
			if (mundo.getBlockState(pos).is(PortalNidavellir.BLOQUE)) {
				total++;
			}
		}
		return total;
	}

	private Iterable<BlockPos> interior() {
		return BlockPos.betweenClosed(this.esquina, this.esquina.relative(Direction.get(Direction.AxisDirection.POSITIVE, this.eje), this.ancho - 1).above(this.alto - 1));
	}

	boolean vacio(BlockGetter mundo) {
		return this.bloquesDePortal(mundo) == 0;
	}

	boolean completo(BlockGetter mundo) {
		return this.bloquesDePortal(mundo) == this.ancho * this.alto;
	}

	void llenar(ServerLevel mundo) {
		BlockState portal = PortalNidavellir.BLOQUE.defaultBlockState().setValue(PortalNidavellir.EJE, this.eje);
		for (BlockPos pos : this.interior()) {
			mundo.setBlock(pos, portal, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		}
	}

	/** El centro del portal, a la altura del piso. */
	Vec3 pies() {
		boolean enX = this.eje == Direction.Axis.X;
		return new Vec3(this.esquina.getX() + (enX ? this.ancho / 2.0 : 0.5), this.esquina.getY(), this.esquina.getZ() + (enX ? 0.5 : this.ancho / 2.0));
	}
}
