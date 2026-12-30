package cl.permadepana.nidavellir;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** La caverna del pueblo, su muralla, las calles y la plaza. Los edificios los levanta {@link EdificiosEnanos}. */
public class PuebloEnanoPieza extends PiezaEnana {
	static final List<Direction> PUERTAS = List.of(Direction.SOUTH, Direction.EAST, Direction.WEST);
	static final int RADIO_SUELO = 43;
	private static final double RADIO_CUPULA = 45.0;
	private static final double ALTO_CUPULA = 28.0;
	private static final int ROCA_MINIMA = 4;
	private static final int ALTO_CAJA = 32;
	private static final int RADIO_MURALLA = 38;
	private static final int ALTO_MURALLA = 6;
	private static final int RADIO_PLAZA = 10;
	private static final int ANCHO_CALLE = 2;

	private final BlockPos centro;

	public PuebloEnanoPieza(BlockPos centro) {
		super(Nidavellir.PUEBLO_PIEZA, new BoundingBox(
			centro.getX() - RADIO_SUELO, centro.getY(), centro.getZ() - RADIO_SUELO,
			centro.getX() + RADIO_SUELO, centro.getY() + ALTO_CAJA, centro.getZ() + RADIO_SUELO));
		this.centro = centro;
	}

	public PuebloEnanoPieza(CompoundTag datos) {
		super(Nidavellir.PUEBLO_PIEZA, datos);
		this.centro = this.boundingBox.getCenter().atY(this.boundingBox.minY());
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext contexto, CompoundTag datos) {
	}

	@Override
	public void postProcess(WorldGenLevel mundo, StructureManager estructuras, ChunkGenerator generador, RandomSource azar, BoundingBox zona, ChunkPos chunk, BlockPos referencia) {
		this.caverna(mundo, zona);
		this.muralla(mundo, zona);
		this.faroles(mundo, zona);
		EdificiosEnanos.estatua(new Obra(mundo, zona, azar, this.centro, Rotation.NONE));
		for (int[] puesto : new int[][] {{-7, -7}, {7, -7}, {-7, 7}, {7, 7}}) {
			EdificiosEnanos.puesto(this.obra(mundo, zona, azar, puesto[0], puesto[1], puesto[1] > 0 ? Rotation.NONE : Rotation.CLOCKWISE_180), puesto[0] * puesto[1] > 0);
		}
		EdificiosEnanos.granSalon(this.obra(mundo, zona, azar, 0, -16, Rotation.CLOCKWISE_180));
		EdificiosEnanos.forja(this.obra(mundo, zona, azar, 22, -4, Rotation.CLOCKWISE_180));
		EdificiosEnanos.taberna(this.obra(mundo, zona, azar, -21, -4, Rotation.CLOCKWISE_180));
		EdificiosEnanos.almacen(this.obra(mundo, zona, azar, 4, 19, Rotation.COUNTERCLOCKWISE_90));
		EdificiosEnanos.casa(this.obra(mundo, zona, azar, 16, 4, Rotation.NONE), 0);
		EdificiosEnanos.casa(this.obra(mundo, zona, azar, 27, 4, Rotation.NONE), 1);
		EdificiosEnanos.casa(this.obra(mundo, zona, azar, -16, 4, Rotation.NONE), 2);
		EdificiosEnanos.casa(this.obra(mundo, zona, azar, -27, 4, Rotation.NONE), 3);
		EdificiosEnanos.casa(this.obra(mundo, zona, azar, -4, 19, Rotation.CLOCKWISE_90), 4);
		EdificiosEnanos.casa(this.obra(mundo, zona, azar, -4, 29, Rotation.CLOCKWISE_90), 5);
		EdificiosEnanos.casa(this.obra(mundo, zona, azar, 4, 29, Rotation.COUNTERCLOCKWISE_90), 6);
		EdificiosEnanos.casa(this.obra(mundo, zona, azar, 16, -21, Rotation.CLOCKWISE_180), 7);
		EdificiosEnanos.casa(this.obra(mundo, zona, azar, -16, -21, Rotation.CLOCKWISE_180), 8);
		EdificiosEnanos.huerto(this.obra(mundo, zona, azar, -20, 20, Rotation.NONE));
		EdificiosEnanos.mina(this.obra(mundo, zona, azar, 21, 21, Rotation.NONE));
		this.habitantes(mundo, zona);
	}

	private Obra obra(WorldGenLevel mundo, BoundingBox zona, RandomSource azar, int x, int z, Rotation giro) {
		return new Obra(mundo, zona, azar, this.centro.offset(x, 0, z), giro);
	}

	private void poner(WorldGenLevel mundo, BoundingBox zona, int x, int y, int z, Block bloque) {
		colocar(mundo, zona, this.centro.offset(x, y, z), bloque.defaultBlockState());
	}

	private static int techo(double radio, double angulo) {
		double borde = RADIO_CUPULA + Math.sin(angulo * 5.0);
		double alto = ALTO_CUPULA + Math.sin(angulo * 3.0) * 1.5;
		return (int)(alto * Math.sqrt(Math.max(0.0, 1.0 - radio * radio / (borde * borde))));
	}

	private void caverna(WorldGenLevel mundo, BoundingBox zona) {
		int minimoX = Math.max(zona.minX(), this.boundingBox.minX());
		int maximoX = Math.min(zona.maxX(), this.boundingBox.maxX());
		int minimoZ = Math.max(zona.minZ(), this.boundingBox.minZ());
		int maximoZ = Math.min(zona.maxZ(), this.boundingBox.maxZ());
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int mx = minimoX; mx <= maximoX; mx++) {
			for (int mz = minimoZ; mz <= maximoZ; mz++) {
				int x = mx - this.centro.getX();
				int z = mz - this.centro.getZ();
				double radio = Math.sqrt(x * x + z * z);
				if (radio > RADIO_SUELO + 0.5) {
					continue;
				}
				double angulo = Math.atan2(z, x);
				int techo = techo(radio, angulo);
				for (int y = 1; y <= techo; y++) {
					mundo.setBlock(pos.set(mx, this.centro.getY() + y, mz), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
				}
				// Cáscara firme: evita que lava, minerales o estalactitas caigan sobre el pueblo.
				int grosor = Math.max(2, techo(radio - 1.5, angulo) - techo + 1);
				boolean conRoca = true;
				for (int y = techo + 1; y <= techo + grosor + ROCA_MINIMA; y++) {
					conRoca &= !this.isReplaceableByStructures(mundo.getBlockState(pos.set(mx, this.centro.getY() + y, mz)));
				}
				// Si queda poca roca encima se quita, para no dejar láminas flotando.
				BlockState cascara = (conRoca ? Blocks.COBBLED_DEEPSLATE : Blocks.AIR).defaultBlockState();
				for (int y = techo + 1; y <= techo + grosor + (conRoca ? 0 : ROCA_MINIMA); y++) {
					mundo.setBlock(pos.set(mx, this.centro.getY() + y, mz), cascara, Block.UPDATE_CLIENTS);
				}
				if (conRoca && radio > 11 && radio < 34 && Math.floorMod(x, 9) == 4 && Math.floorMod(z, 9) == 4) {
					this.lampara(mundo, zona, x, techo, z);
				}
				mundo.setBlock(pos.set(mx, this.centro.getY(), mz), suelo(x, z, radio).defaultBlockState(), Block.UPDATE_CLIENTS);
				this.rellenarAbajo(mundo, zona, new BlockPos(mx, this.centro.getY() - 1, mz), Blocks.DEEPSLATE.defaultBlockState());
			}
		}
	}

	private void lampara(WorldGenLevel mundo, BoundingBox zona, int x, int techo, int z) {
		int largo = 2 + azar(x, 0, z, 4);
		if (techo - largo < 16) {
			return;
		}
		for (int y = techo; y > techo - largo; y--) {
			this.poner(mundo, zona, x, y, z, Blocks.IRON_CHAIN);
		}
		colocar(mundo, zona, this.centro.offset(x, techo - largo, z), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
	}

	/** Calles hacia las puertas y el gran salón. */
	private static boolean esCalle(int x, int z, int ancho) {
		return Math.abs(x) <= ancho || Math.abs(z) <= ancho;
	}

	private static Block suelo(int x, int z, double radio) {
		int dado = azar(x, 0, z, 20);
		if (radio <= RADIO_PLAZA + 0.5) {
			int anillo = (int)Math.round(radio);
			return anillo == RADIO_PLAZA || anillo == 6 ? Blocks.POLISHED_BLACKSTONE_BRICKS : (x + z) % 2 == 0 ? Blocks.POLISHED_TUFF : Blocks.TUFF_BRICKS;
		}
		if (esCalle(x, z, ANCHO_CALLE) && !(z < 0 && Math.abs(x) <= ANCHO_CALLE && z < -16)) {
			boolean orilla = !esCalle(x, z, ANCHO_CALLE - 1);
			return orilla ? Blocks.POLISHED_BLACKSTONE_BRICKS : dado < 4 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES;
		}
		if (radio > RADIO_MURALLA + 1.5) {
			return dado < 8 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE;
		}
		return dado < 9 ? Blocks.TUFF_BRICKS : dado < 12 ? Blocks.POLISHED_TUFF : dado < 17 ? Blocks.COBBLED_DEEPSLATE : Blocks.PACKED_MUD;
	}

	private void muralla(WorldGenLevel mundo, BoundingBox zona) {
		for (int x = -RADIO_MURALLA - 1; x <= RADIO_MURALLA + 1; x++) {
			for (int z = -RADIO_MURALLA - 1; z <= RADIO_MURALLA + 1; z++) {
				double radio = Math.sqrt(x * x + z * z);
				if (Math.abs(radio - RADIO_MURALLA) > 0.9) {
					continue;
				}
				boolean puerta = z > -20 && esCalle(x, z, ANCHO_CALLE);
				int largo = (int)Math.floor(Math.atan2(z, x) * RADIO_MURALLA);
				int alto = ALTO_MURALLA + (Math.floorMod(largo, 4) < 2 && radio > RADIO_MURALLA ? 1 : 0);
				for (int y = puerta ? 5 : 1; y <= alto; y++) {
					Block bloque = y == 1 ? Blocks.POLISHED_DEEPSLATE : y == ALTO_MURALLA - 1 ? Blocks.CHISELED_DEEPSLATE
						: azar(x, y, z, 6) == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS;
					this.poner(mundo, zona, x, y, z, bloque);
				}
			}
		}
		for (Direction puerta : PUERTAS) {
			for (int lado : new int[] {-6, 6}) {
				BlockPos torre = BlockPos.ZERO.relative(puerta, RADIO_MURALLA - 1).relative(puerta.getClockWise(), lado);
				this.torre(mundo, zona, torre.getX(), torre.getZ());
			}
		}
		for (int[] torre : new int[][] {{-27, -27}, {27, -27}, {-27, 27}, {27, 27}}) {
			this.torre(mundo, zona, torre[0], torre[1]);
		}
	}

	private void torre(WorldGenLevel mundo, BoundingBox zona, int cx, int cz) {
		for (int x = -3; x <= 3; x++) {
			for (int z = -3; z <= 3; z++) {
				double radio = Math.sqrt(x * x + z * z);
				if (radio <= 2.4) {
					for (int y = 1; y <= 8; y++) {
						Block bloque = y == 1 || y == 8 ? Blocks.POLISHED_DEEPSLATE : azar(cx + x, y, cz + z, 6) == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS;
						this.poner(mundo, zona, cx + x, y, cz + z, bloque);
					}
					if (radio > 1.5) {
						this.poner(mundo, zona, cx + x, 9, cz + z, Blocks.DEEPSLATE_BRICK_WALL);
					}
				}
			}
		}
		for (int[] esquina : new int[][] {{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) {
			this.poner(mundo, zona, cx + esquina[0], 9, cz + esquina[1], Blocks.SPRUCE_FENCE);
			this.poner(mundo, zona, cx + esquina[0], 10, cz + esquina[1], Blocks.SPRUCE_FENCE);
		}
		this.poner(mundo, zona, cx, 9, cz, Blocks.LANTERN);
		for (int x = -2; x <= 2; x++) {
			for (int z = -2; z <= 2; z++) {
				this.poner(mundo, zona, cx + x, 11, cz + z, Blocks.DEEPSLATE_TILE_SLAB);
				if (Math.abs(x) <= 1 && Math.abs(z) <= 1) {
					this.poner(mundo, zona, cx + x, 11, cz + z, Blocks.DEEPSLATE_TILES);
					this.poner(mundo, zona, cx + x, 12, cz + z, x == 0 && z == 0 ? Blocks.DEEPSLATE_TILES : Blocks.DEEPSLATE_TILE_SLAB);
				}
			}
		}
		this.poner(mundo, zona, cx, 13, cz, Blocks.DEEPSLATE_BRICK_WALL);
	}

	private void faroles(WorldGenLevel mundo, BoundingBox zona) {
		int[][] faroles = {
			{11, 3}, {22, 3}, {34, 3}, {11, -3}, {34, -3}, {-11, 3}, {-22, 3}, {-34, 3}, {-11, -3}, {-34, -3},
			{3, 13}, {3, 24}, {3, 35}, {-3, 13}, {-3, 24}, {-3, 35}, {3, -12}, {-3, -12}, {12, -18}, {-12, -18}, {24, 14}, {13, 13}, {-13, 13},
			{26, -20}, {-26, -20}, {31, -12}, {-31, -12}, {14, 30}, {-14, 31}, {30, 16}, {-31, 16}
		};
		for (int[] farol : faroles) {
			this.poner(mundo, zona, farol[0], 1, farol[1], Blocks.CHISELED_DEEPSLATE);
			this.poner(mundo, zona, farol[0], 2, farol[1], Blocks.POLISHED_DEEPSLATE_WALL);
			this.poner(mundo, zona, farol[0], 3, farol[1], Blocks.POLISHED_DEEPSLATE_WALL);
			this.poner(mundo, zona, farol[0], 4, farol[1], Blocks.LANTERN);
		}
	}

	private void habitantes(WorldGenLevel mundo, BoundingBox zona) {
		int[][] herreros = {{20, -6}, {24, -6}};
		int[][] mineros = {{5, 0}, {-5, 2}, {0, 13}, {-14, 0}, {14, 1}, {0, 26}, {-21, -8}, {-18, -7}, {0, -20}, {22, 13}, {-12, 14}, {28, 0}};
		for (int[] lugar : herreros) {
			this.habitante(mundo, zona, Nidavellir.ENANO_HERRERO, lugar, 9);
		}
		for (int[] lugar : mineros) {
			this.habitante(mundo, zona, Nidavellir.ENANO_MINERO, lugar, 14);
		}
	}

	private void habitante(WorldGenLevel mundo, BoundingBox zona, EntityType<? extends Enano> tipo, int[] lugar, int radio) {
		BlockPos pos = this.centro.offset(lugar[0], 1, lugar[1]);
		if (!zona.isInside(pos)) {
			return;
		}
		Enano enano = tipo.create(mundo.getLevel(), EntitySpawnReason.STRUCTURE);
		if (enano != null) {
			enano.setPersistenceRequired();
			enano.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, azar(pos.getX(), 0, pos.getZ(), 360), 0.0F);
			enano.setHomeTo(pos, radio);
			enano.finalizeSpawn(mundo, mundo.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
			mundo.addFreshEntityWithPassengers(enano);
		}
	}

	/**
	 * Plano de un edificio: el frente mira al norte en z = 0, el interior sigue hacia z positivo y x = 0 es el centro.
	 * El giro lo orienta hacia su calle.
	 */
	record Obra(WorldGenLevel mundo, BoundingBox zona, RandomSource azar, BlockPos origen, Rotation giro) {
		BlockPos en(int x, int y, int z) {
			return this.origen.offset(new BlockPos(x, y, z).rotate(this.giro));
		}

		void poner(int x, int y, int z, BlockState estado) {
			colocar(this.mundo, this.zona, this.en(x, y, z), estado.rotate(this.giro));
		}

		void poner(int x, int y, int z, Block bloque) {
			this.poner(x, y, z, bloque.defaultBlockState());
		}

		void caja(int x1, int y1, int z1, int x2, int y2, int z2, Block bloque) {
			for (int x = x1; x <= x2; x++) {
				for (int y = y1; y <= y2; y++) {
					for (int z = z1; z <= z2; z++) {
						this.poner(x, y, z, bloque);
					}
				}
			}
		}

		int dado(int x, int y, int z, int limite) {
			BlockPos pos = this.en(x, y, z);
			return PiezaEnana.azar(pos.getX(), pos.getY(), pos.getZ(), limite);
		}
	}
}
