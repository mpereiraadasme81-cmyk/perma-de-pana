package cl.permadepana.nidavellir;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** El pueblo de los enanos: abre su propia caverna a la altura donde mejor calza con el terreno y baja caminos desde sus puertas. */
public class PuebloEnano extends Structure {
	public static final MapCodec<PuebloEnano> CODEC = simpleCodec(PuebloEnano::new);
	private static final int PISO_MINIMO = 58;
	private static final int PISO_MAXIMO = 130;
	private static final int LARGO_MAXIMO_CAMINO = 44;
	private static final int PASOS_PARA_LLEGAR = CaminoEnanoPieza.PASOS_ABIERTOS;
	private static final int PISO_MINIMO_CAMINO = 36;

	public PuebloEnano(Structure.StructureSettings ajustes) {
		super(ajustes);
	}

	@Override
	public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext contexto) {
		int x = contexto.chunkPos().getMiddleBlockX();
		int z = contexto.chunkPos().getMiddleBlockZ();
		BlockPos centro = new BlockPos(x, mejorPiso(contexto, x, z), z);
		return Optional.of(new Structure.GenerationStub(centro, piezas -> {
			piezas.addPiece(new PuebloEnanoPieza(centro));
			for (Direction salida : PuebloEnanoPieza.PUERTAS) {
				BlockPos inicio = centro.relative(salida, PuebloEnanoPieza.RADIO_SUELO);
				piezas.addPiece(camino(contexto, inicio, salida));
			}
		}));
	}

	private static NoiseColumn columna(Structure.GenerationContext contexto, int x, int z) {
		return contexto.chunkGenerator().getBaseColumn(x, z, contexto.heightAccessor(), contexto.randomState());
	}

	private static boolean esPiso(NoiseColumn columna, int y) {
		return columna.isSolid(y) && columna.isEmpty(y + 1) && columna.isEmpty(y + 2) && columna.isEmpty(y + 3);
	}

	/** Prefiere la altura con más piso natural alrededor de la muralla y frente a las puertas. */
	private static int mejorPiso(Structure.GenerationContext contexto, int x, int z) {
		List<NoiseColumn> borde = new ArrayList<>();
		for (int i = 0; i < 12; i++) {
			double angulo = Math.PI * 2.0 * i / 12;
			borde.add(columna(contexto, x + (int)(Math.cos(angulo) * 46), z + (int)(Math.sin(angulo) * 46)));
		}
		List<NoiseColumn> salidas = new ArrayList<>();
		for (Direction salida : PuebloEnanoPieza.PUERTAS) {
			for (int lejos : new int[] {48, 56, 66}) {
				salidas.add(columna(contexto, x + salida.getStepX() * lejos, z + salida.getStepZ() * lejos));
			}
		}
		int mejor = (PISO_MINIMO + PISO_MAXIMO) / 2;
		int mejorPuntaje = -1;
		for (int piso = PISO_MINIMO; piso <= PISO_MAXIMO; piso++) {
			int puntaje = 0;
			for (NoiseColumn columna : borde) {
				puntaje += pisoCerca(columna, piso, 3) ? 1 : 0;
			}
			for (NoiseColumn columna : salidas) {
				puntaje += pisoCerca(columna, piso, 6) ? 2 : 0;
			}
			if (puntaje > mejorPuntaje) {
				mejorPuntaje = puntaje;
				mejor = piso;
			}
		}
		return mejor;
	}

	private static boolean pisoCerca(NoiseColumn columna, int piso, int margen) {
		for (int y = piso - margen; y <= piso + margen; y++) {
			if (esPiso(columna, y)) {
				return true;
			}
		}
		return false;
	}

	/** Sigue la altura del terreno paso a paso, hasta encontrarse con el piso de la caverna. */
	private static CaminoEnanoPieza camino(Structure.GenerationContext contexto, BlockPos inicio, Direction salida) {
		List<Integer> alturas = new ArrayList<>();
		int alto = inicio.getY();
		int pasosEnPiso = 0;
		for (int paso = 0; paso < LARGO_MAXIMO_CAMINO && pasosEnPiso < PASOS_PARA_LLEGAR; paso++) {
			NoiseColumn columna = columna(contexto, inicio.getX() + salida.getStepX() * paso, inicio.getZ() + salida.getStepZ() * paso);
			int piso = alto + 1;
			boolean enRoca = columna.isSolid(alto + 2);
			if (!enRoca) {
				while (piso > PISO_MINIMO_CAMINO && !columna.isSolid(piso)) {
					piso--;
				}
				if (Math.abs(piso - alto) <= 1 && columna.isSolid(piso)) {
					pasosEnPiso++;
				} else {
					pasosEnPiso = 0;
				}
				alto += Integer.signum(piso - alto);
			} else {
				pasosEnPiso = 0;
			}
			alturas.add(alto);
		}
		return new CaminoEnanoPieza(inicio, salida, alturas.stream().mapToInt(Integer::intValue).toArray(), pasosEnPiso >= PASOS_PARA_LLEGAR);
	}

	@Override
	public StructureType<?> type() {
		return Nidavellir.PUEBLO;
	}
}
