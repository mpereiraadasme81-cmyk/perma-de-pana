package cl.permadepana.nidavellir;

import cl.permadepana.PermaDePana;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.storage.loot.LootTable;

/** El salón: entrada en z = 0, pasillo entre columnas, forja a un lado y trono con cofres al fondo. */
public class SalonEnanoPieza extends StructurePiece {
	private static final int ANCHO = 23;
	private static final int ALTO = 13;
	private static final int LARGO = 33;
	private static final int CENTRO = ANCHO / 2;
	private static final int ALTO_VIGA = 10;
	private static final ResourceKey<LootTable> BOTIN = ResourceKey.create(Registries.LOOT_TABLE, PermaDePana.id("chests/salon_enano"));

	private boolean herreroCreado;

	public SalonEnanoPieza(RandomSource azar, BlockPos piso) {
		this(getRandomHorizontalDirection(azar), piso);
	}

	private SalonEnanoPieza(Direction direccion, BlockPos piso) {
		super(Nidavellir.SALON_PIEZA, 0, makeBoundingBox(
			piso.getX() - (direccion.getAxis() == Direction.Axis.Z ? ANCHO : LARGO) / 2, piso.getY(),
			piso.getZ() - (direccion.getAxis() == Direction.Axis.Z ? LARGO : ANCHO) / 2, direccion, ANCHO, ALTO, LARGO));
		this.setOrientation(direccion);
	}

	public SalonEnanoPieza(CompoundTag datos) {
		super(Nidavellir.SALON_PIEZA, datos);
		this.herreroCreado = datos.getBooleanOr("herrero", false);
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext contexto, CompoundTag datos) {
		datos.putBoolean("herrero", this.herreroCreado);
	}

	@Override
	public void postProcess(WorldGenLevel mundo, StructureManager estructuras, ChunkGenerator generador, RandomSource azar, BoundingBox zona, ChunkPos chunk, BlockPos referencia) {
		this.generateAirBox(mundo, zona, 1, 1, 0, ANCHO - 2, ALTO - 1, LARGO - 2);
		this.piso(mundo, azar, zona);
		this.muros(mundo, azar, zona);
		this.columnas(mundo, azar, zona);
		this.trono(mundo, azar, zona);
		this.forja(mundo, zona);
		this.herrero(mundo, zona);
	}

	private void poner(WorldGenLevel mundo, BoundingBox zona, Block bloque, int x, int y, int z) {
		this.placeBlock(mundo, bloque.defaultBlockState(), x, y, z, zona);
	}

	private static Block ladrillo(RandomSource azar) {
		return azar.nextInt(5) == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS;
	}

	private void piso(WorldGenLevel mundo, RandomSource azar, BoundingBox zona) {
		for (int x = 0; x < ANCHO; x++) {
			for (int z = 0; z < LARGO; z++) {
				Block bloque;
				int alCentro = Math.abs(x - CENTRO);
				if (alCentro <= 1) {
					bloque = Blocks.POLISHED_BLACKSTONE_BRICKS;
				} else if (alCentro == 2) {
					bloque = z % 4 == 0 ? Blocks.GILDED_BLACKSTONE : Blocks.CHISELED_DEEPSLATE;
				} else {
					bloque = azar.nextInt(6) == 0 ? Blocks.CRACKED_DEEPSLATE_TILES : (x + z) % 2 == 0 ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_DEEPSLATE;
				}
				this.poner(mundo, zona, bloque, x, 0, z);
				this.fillColumnDown(mundo, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), x, -1, z, zona);
			}
		}
	}

	/** Muros gastados: mientras más arriba, más bloques faltan. */
	private void muros(WorldGenLevel mundo, RandomSource azar, BoundingBox zona) {
		for (int x = 0; x < ANCHO; x++) {
			for (int z = 0; z < LARGO; z++) {
				boolean lado = x == 0 || x == ANCHO - 1;
				boolean frente = z == 0;
				if (!lado && !frente && z != LARGO - 1) {
					continue;
				}
				for (int y = 1; y <= 9; y++) {
					boolean puerta = frente && Math.abs(x - CENTRO) <= 2 && y <= 6;
					if (puerta || azar.nextInt(100) < (y - 4) * 11) {
						this.placeBlock(mundo, CAVE_AIR, x, y, z, zona);
						continue;
					}
					boolean marco = frente && Math.abs(x - CENTRO) <= 3 && y <= 7;
					this.poner(mundo, zona, marco ? Blocks.POLISHED_BLACKSTONE : y == 5 ? Blocks.CHISELED_DEEPSLATE : ladrillo(azar), x, y, z);
				}
			}
		}
		this.poner(mundo, zona, Blocks.GOLD_BLOCK, CENTRO, 7, 0);
	}

	private void columnas(WorldGenLevel mundo, RandomSource azar, BoundingBox zona) {
		for (int z = 4; z <= 24; z += 5) {
			boolean caida = azar.nextInt(5) == 0;
			for (int x : new int[] {5, ANCHO - 6}) {
				int alto = caida ? 3 + azar.nextInt(4) : ALTO_VIGA - 1;
				for (int y = 1; y <= alto; y++) {
					Block bloque = y == 1 || y == ALTO_VIGA - 1 ? Blocks.CHISELED_DEEPSLATE : y == 5 ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_DEEPSLATE;
					this.poner(mundo, zona, bloque, x, y, z);
				}
				for (Direction lado : Direction.Plane.HORIZONTAL) {
					BlockState base = Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, lado.getOpposite());
					this.placeBlock(mundo, base, x + lado.getStepX(), 1, z + lado.getStepZ(), zona);
				}
			}
			if (caida) {
				continue;
			}
			for (int x = 0; x < ANCHO; x++) {
				this.poner(mundo, zona, ladrillo(azar), x, ALTO_VIGA, z);
			}
			for (int x : new int[] {CENTRO - 3, CENTRO + 3}) {
				this.poner(mundo, zona, Blocks.IRON_CHAIN, x, ALTO_VIGA - 1, z);
				this.poner(mundo, zona, Blocks.IRON_CHAIN, x, ALTO_VIGA - 2, z);
				this.placeBlock(mundo, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), x, ALTO_VIGA - 3, z, zona);
			}
		}
	}

	private void trono(WorldGenLevel mundo, RandomSource azar, BoundingBox zona) {
		for (int x = CENTRO - 5; x <= CENTRO + 5; x++) {
			this.placeBlock(mundo, Blocks.POLISHED_BLACKSTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH), x, 1, 27, zona);
			for (int z = 28; z < LARGO - 1; z++) {
				this.poner(mundo, zona, Blocks.POLISHED_BLACKSTONE, x, 1, z);
			}
		}
		for (int x = CENTRO - 1; x <= CENTRO + 1; x++) {
			for (int y = 2; y <= 6; y++) {
				this.poner(mundo, zona, x == CENTRO ? Blocks.CHISELED_DEEPSLATE : Blocks.POLISHED_BLACKSTONE, x, y, 31);
			}
		}
		this.poner(mundo, zona, Blocks.GOLD_BLOCK, CENTRO, 6, 31);
		this.placeBlock(mundo, Blocks.POLISHED_BLACKSTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH), CENTRO, 2, 30, zona);
		for (int x : new int[] {CENTRO - 1, CENTRO + 1}) {
			this.poner(mundo, zona, Blocks.GILDED_BLACKSTONE, x, 2, 30);
		}
		for (int x : new int[] {CENTRO - 4, CENTRO + 4}) {
			this.createChest(mundo, zona, azar, x, 2, 30, BOTIN);
			this.poner(mundo, zona, Blocks.LANTERN, x, 2, 28);
		}
	}

	private void forja(WorldGenLevel mundo, BoundingBox zona) {
		for (int z = 13; z <= 17; z++) {
			this.poner(mundo, zona, Blocks.POLISHED_BLACKSTONE_BRICKS, 1, 1, z);
			this.poner(mundo, zona, z == 13 || z == 17 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.LAVA_CAULDRON, 2, 1, z);
		}
		this.placeBlock(mundo, Blocks.BLAST_FURNACE.defaultBlockState(), 1, 2, 14, zona);
		this.placeBlock(mundo, Blocks.BLAST_FURNACE.defaultBlockState(), 1, 2, 16, zona);
		this.poner(mundo, zona, Blocks.ANVIL, 3, 1, 19);
		this.poner(mundo, zona, Blocks.SMITHING_TABLE, 1, 1, 19);
		this.poner(mundo, zona, Blocks.GRINDSTONE, 1, 1, 11);
	}

	private void herrero(WorldGenLevel mundo, BoundingBox zona) {
		BlockPos lugar = this.getWorldPos(4, 1, 15);
		if (this.herreroCreado || !zona.isInside(lugar)) {
			return;
		}
		this.herreroCreado = true;
		EnanoHerrero herrero = Nidavellir.ENANO_HERRERO.create(mundo.getLevel(), EntitySpawnReason.STRUCTURE);
		if (herrero != null) {
			herrero.setPersistenceRequired();
			herrero.snapTo(lugar.getX() + 0.5, lugar.getY(), lugar.getZ() + 0.5, 0.0F, 0.0F);
			herrero.setHomeTo(lugar, 10);
			herrero.finalizeSpawn(mundo, mundo.getCurrentDifficultyAt(lugar), EntitySpawnReason.STRUCTURE, null);
			mundo.addFreshEntityWithPassengers(herrero);
		}
	}
}
