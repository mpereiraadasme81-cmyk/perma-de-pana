package cl.permadepana.nidavellir;

import cl.permadepana.PermaDePana;
import cl.permadepana.nidavellir.PuebloEnanoPieza.Obra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StonecutterBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.loot.LootTable;

/** Los edificios del pueblo enano, dibujados con el frente hacia el norte (ver {@link Obra}). */
final class EdificiosEnanos {
	private static final ResourceKey<LootTable> BOTIN = ResourceKey.create(Registries.LOOT_TABLE, PermaDePana.id("chests/pueblo_enano"));
	private static final DyeColor[] COLORES = {DyeColor.RED, DyeColor.ORANGE, DyeColor.BLUE, DyeColor.GREEN, DyeColor.BROWN};

	private EdificiosEnanos() {
	}

	/** Materiales y medidas de un edificio de techo a dos aguas. */
	private record Estilo(int mitad, int fondo, int alto, Block esquina, Block base, Block muro, Block techo, Block cumbre, int puerta) {
	}

	private static BlockState escalera(Block bloque, Direction sube) {
		return bloque.defaultBlockState().setValue(StairBlock.FACING, sube);
	}

	private static BlockState viga(Block tronco, Direction.Axis eje) {
		return tronco.defaultBlockState().setValue(RotatedPillarBlock.AXIS, eje);
	}

	private static BlockState farolColgante() {
		return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
	}

	private static void barril(Obra obra, int x, int y, int z, Direction hacia) {
		obra.poner(x, y, z, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, hacia));
	}

	private static void cofre(Obra obra, int x, int y, int z, Direction hacia) {
		BlockPos pos = obra.en(x, y, z);
		if (obra.zona().isInside(pos)) {
			obra.poner(x, y, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, hacia));
			RandomizableContainer.setBlockEntityLootTable(obra.mundo(), obra.azar(), pos, BOTIN);
		}
	}

	/** Mezcla bloques parecidos para que muros y techos no se vean planos. */
	private static Block gastado(Obra obra, Block bloque, int x, int y, int z) {
		if (obra.dado(x, y, z, 6) != 0) {
			return bloque;
		}
		if (bloque == Blocks.MUD_BRICKS) {
			return Blocks.PACKED_MUD;
		} else if (bloque == Blocks.DEEPSLATE_BRICKS) {
			return Blocks.CRACKED_DEEPSLATE_BRICKS;
		} else if (bloque == Blocks.TUFF_BRICKS) {
			return Blocks.POLISHED_TUFF;
		} else if (bloque == Blocks.DEEPSLATE_TILE_STAIRS) {
			return Blocks.DEEPSLATE_BRICK_STAIRS;
		} else if (bloque == Blocks.CUT_COPPER_STAIRS.waxed().unaffected()) {
			return Blocks.CUT_COPPER_STAIRS.waxed().exposed();
		}
		return bloque;
	}

	/** Trampilla abierta, pegada a la pared que queda a su espalda. */
	private static BlockState postigo(Block trampilla, Direction hacia) {
		return trampilla.defaultBlockState().setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, hacia);
	}

	private static BlockState invertida(Block bloque, Direction sube) {
		return escalera(bloque, sube).setValue(StairBlock.HALF, Half.TOP);
	}

	private static void estructura(Obra obra, Estilo e) {
		int m = e.mitad();
		int f = e.fondo() - 1;
		for (int x = -m; x <= m; x++) {
			for (int z = 0; z <= f; z++) {
				boolean lado = Math.abs(x) == m;
				boolean frente = z == 0 || z == f;
				obra.poner(x, 0, z, lado || frente ? e.base() : (x + z) % 5 == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
				if (!lado && !frente) {
					continue;
				}
				boolean ventana = lado ? z % 4 == 2 && z < f : Math.abs(x) > e.puerta() + 1 && Math.abs(x) % 3 == 2 && Math.abs(x) < m - 1;
				boolean poste = lado && (frente || z % 4 == 0);
				for (int y = 1; y <= e.alto(); y++) {
					if (z == 0 && Math.abs(x) <= e.puerta() && y <= 2 + e.puerta() * 2) {
						continue;
					}
					if (poste) {
						obra.poner(x, y, z, e.esquina());
					} else if (y == e.alto()) {
						obra.poner(x, y, z, viga(Blocks.STRIPPED_DARK_OAK_LOG, lado ? Direction.Axis.Z : Direction.Axis.X));
					} else if (ventana && (y == 2 || y == 3)) {
						obra.poner(x, y, z, Blocks.STAINED_GLASS_PANE.pick(DyeColor.ORANGE));
					} else {
						obra.poner(x, y, z, gastado(obra, y == 1 ? e.base() : e.muro(), x, y, z));
					}
				}
				Direction afuera = lado ? (x < 0 ? Direction.WEST : Direction.EAST) : z == 0 ? Direction.NORTH : Direction.SOUTH;
				if (ventana) {
					for (int y = 2; y <= 3; y++) {
						for (int junto : new int[] {-1, 1}) {
							BlockState postigo = postigo(Blocks.DARK_OAK_TRAPDOOR, afuera);
							if (lado) {
								obra.poner(x + afuera.getStepX(), y, z + junto, postigo);
							} else {
								obra.poner(x + junto, y, z + afuera.getStepZ(), postigo);
							}
						}
					}
				}
				if (lado && poste) {
					// Ménsula que sostiene el alero.
					obra.poner(x + afuera.getStepX(), e.alto() - 1, z, invertida(Blocks.DARK_OAK_STAIRS, afuera.getOpposite()));
				}
			}
		}
		// Techo a dos aguas con alero; los bordes van en madera de otro tono.
		Block borde = e.techo() == Blocks.DARK_OAK_STAIRS && e.muro() != Blocks.SPRUCE_PLANKS ? Blocks.SPRUCE_STAIRS : Blocks.DARK_OAK_STAIRS;
		for (int i = 0; i <= m + 1; i++) {
			int x = m + 1 - i;
			int y = e.alto() + i;
			for (int z = -1; z <= f + 1; z++) {
				boolean orilla = z == -1 || z == f + 1;
				if (x == 0) {
					obra.poner(0, y, z, orilla ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z) : e.cumbre().defaultBlockState());
				} else {
					obra.poner(-x, y, z, escalera(orilla ? borde : gastado(obra, e.techo(), -x, y, z), Direction.EAST));
					obra.poner(x, y, z, escalera(orilla ? borde : gastado(obra, e.techo(), x, y, z), Direction.WEST));
					if (orilla && i > 0) {
						obra.poner(-x, y - 1, z, invertida(borde, Direction.WEST));
						obra.poner(x, y - 1, z, invertida(borde, Direction.EAST));
					}
				}
			}
			if (i > 0) {
				for (int g = -x + 1; g <= x - 1; g++) {
					for (int z : new int[] {0, f}) {
						if (g == 0 && i == 2) {
							obra.poner(g, y, z, Blocks.STAINED_GLASS_PANE.pick(DyeColor.ORANGE));
							for (int junto : new int[] {-1, 1}) {
								obra.poner(junto, y, z == 0 ? -1 : f + 1, postigo(Blocks.DARK_OAK_TRAPDOOR, z == 0 ? Direction.NORTH : Direction.SOUTH));
							}
						} else if (Math.abs(g) % 4 == 2) {
							obra.poner(g, y, z, Blocks.STRIPPED_DARK_OAK_LOG);
						} else {
							obra.poner(g, y, z, gastado(obra, e.muro(), g, y, z));
						}
					}
				}
			}
		}
		// Puntas cruzadas en la cumbrera, a la manera nórdica.
		int cumbre = e.alto() + m + 2;
		for (int z : new int[] {-1, f + 1}) {
			obra.poner(-1, cumbre, z, escalera(borde, Direction.WEST));
			obra.poner(1, cumbre, z, escalera(borde, Direction.EAST));
		}
		if (e.puerta() > 0) {
			for (int lado : new int[] {-1, 1}) {
				obra.poner(lado * (e.puerta() + 1), 3, -1, Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH));
			}
		} else {
			puerta(obra);
		}
	}

	/** Puerta de madera con un techito y un farol. */
	private static void puerta(Obra obra) {
		BlockState puerta = Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH);
		obra.poner(0, 1, 0, puerta.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
		obra.poner(0, 2, 0, puerta.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		for (int x = -1; x <= 1; x++) {
			obra.poner(x, 4, -1, escalera(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
		}
		obra.poner(0, 3, -1, farolColgante());
	}

	/** Viga interior con un farol colgando al centro. */
	private static void vigaConFarol(Obra obra, Estilo e, int z) {
		for (int x = -e.mitad() + 1; x < e.mitad(); x++) {
			obra.poner(x, e.alto() + 1, z, viga(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
		}
		obra.poner(0, e.alto(), z, farolColgante());
	}

	/** Chimenea contra el muro del fondo, con reja para que nadie pise el fuego. */
	private static void chimenea(Obra obra, int x, int fondo, int alto) {
		obra.caja(x - 1, 1, fondo, x + 1, 3, fondo, Blocks.DEEPSLATE_BRICKS);
		obra.poner(x, 1, fondo, Blocks.CAMPFIRE);
		obra.poner(x, 2, fondo, Blocks.AIR);
		obra.poner(x, 1, fondo - 1, Blocks.IRON_BARS);
		obra.caja(x, 4, fondo, x, alto, fondo, Blocks.DEEPSLATE_BRICKS);
		obra.poner(x, alto + 1, fondo, Blocks.DEEPSLATE_BRICK_WALL);
	}

	private static void mesa(Obra obra, int x, int z) {
		obra.poner(x, 1, z, Blocks.SPRUCE_FENCE);
		obra.poner(x, 2, z, Blocks.SPRUCE_PRESSURE_PLATE);
	}

	static void casa(Obra obra, int numero) {
		Block muro = switch (numero % 3) {
			case 0 -> Blocks.MUD_BRICKS;
			case 1 -> Blocks.SPRUCE_PLANKS;
			default -> Blocks.TUFF_BRICKS;
		};
		Block techo = numero % 2 == 0 ? Blocks.DEEPSLATE_TILE_STAIRS : Blocks.DARK_OAK_STAIRS;
		Block cumbre = numero % 2 == 0 ? Blocks.DEEPSLATE_TILES : Blocks.DARK_OAK_PLANKS;
		// Algunas casas tienen el interior en espejo.
		int s = numero % 4 < 2 ? 1 : -1;
		DyeColor color = COLORES[numero % COLORES.length];
		estructura(obra, new Estilo(4, 9, 4, Blocks.SPRUCE_LOG, Blocks.DEEPSLATE_BRICKS, muro, techo, cumbre, 0));
		frente(obra, numero, s);
		altillo(obra, numero, s, color);
		hogar(obra, s, color);
		switch (numero % 3) {
			case 0 -> cocina(obra, s);
			case 1 -> tallerDeMinero(obra, s);
			default -> estudio(obra, s, color);
		}
	}

	private static Direction este(int s) {
		return s > 0 ? Direction.EAST : Direction.WEST;
	}

	/** Jardineras de hongos bajo las ventanas y las cosas que cada familia deja junto a la puerta. */
	private static void frente(Obra obra, int numero, int s) {
		for (int x : new int[] {-2, 2}) {
			obra.poner(x, 1, -1, Blocks.MYCELIUM);
			obra.poner(x, 2, -1, x == 2 * s ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM);
			obra.poner(x, 1, -2, postigo(Blocks.SPRUCE_TRAPDOOR, Direction.NORTH));
		}
		switch (numero % 3) {
			case 0 -> {
				barril(obra, 3 * s, 1, -1, Direction.UP);
				obra.poner(-3 * s, 1, -1, Blocks.COMPOSTER);
			}
			case 1 -> {
				obra.poner(3 * s, 1, -1, Blocks.COAL_BLOCK);
				barril(obra, -3 * s, 1, -1, Direction.NORTH);
			}
			default -> {
				obra.poner(3 * s, 1, -1, escalera(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
				obra.poner(-3 * s, 1, -1, Blocks.DECORATED_POT);
			}
		}
		// Leña apilada atrás.
		for (int x = 1; x <= 3; x++) {
			obra.poner(-x * s, 1, 9, viga(Blocks.SPRUCE_LOG, Direction.Axis.Z));
			if (x > 1) {
				obra.poner(-x * s, 2, 9, viga(Blocks.SPRUCE_LOG, Direction.Axis.Z));
			}
		}
	}

	/** Segundo piso sobre la mitad de atrás, con las camas; se sube por una escalera de mano. */
	private static void altillo(Obra obra, int numero, int s, DyeColor color) {
		for (int x = -3; x <= 3; x++) {
			for (int z = 4; z <= 7; z++) {
				obra.poner(x, 4, z, z == 4 ? viga(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X) : Blocks.SPRUCE_PLANKS.defaultBlockState());
			}
			if (x * s > -2) {
				obra.poner(x, 5, 4, Blocks.SPRUCE_FENCE);
			}
		}
		obra.caja(-2 * s, 1, 4, -2 * s, 3, 4, Blocks.SPRUCE_LOG);
		for (int y = 1; y <= 4; y++) {
			obra.poner(-2 * s, y, 3, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
		}
		DyeColor otro = COLORES[(numero + 2) % COLORES.length];
		cama(obra, -s, 5, 6, color);
		cama(obra, 0, 5, 6, otro);
		if (numero % 3 == 0) {
			cofre(obra, -2 * s, 5, 7, Direction.NORTH);
		} else {
			barril(obra, -2 * s, 5, 7, Direction.UP);
		}
		obra.poner(-2 * s, 6, 7, vela(2));
		obra.poner(-s, 5, 5, Blocks.CARPET.pick(otro));
		obra.poner(0, 5, 5, Blocks.CARPET.pick(otro));
		// Viga alta con el farol de la entrada.
		for (int x = -2; x <= 2; x++) {
			obra.poner(x, 6, 2, viga(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
		}
		obra.poner(0, 5, 2, Blocks.IRON_CHAIN);
		obra.poner(0, 4, 2, farolColgante());
		obra.poner(0, 3, 5, farolColgante());
	}

	private static void cama(Obra obra, int x, int y, int z, DyeColor color) {
		BlockState cama = Blocks.BED.pick(color).defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH);
		obra.poner(x, y, z, cama.setValue(BedBlock.PART, BedPart.FOOT));
		obra.poner(x, y, z + 1, cama.setValue(BedBlock.PART, BedPart.HEAD));
	}

	private static BlockState vela(int cuantas) {
		return Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, cuantas).setValue(CandleBlock.LIT, true);
	}

	/** Chimenea que echa humo por el techo, alfombra y mesa con sillas. */
	private static void hogar(Obra obra, int s, DyeColor color) {
		int x = 2 * s;
		chimenea(obra, x, 7, 8);
		obra.poner(x, 9, 7, Blocks.CAMPFIRE);
		for (Direction lado : Direction.Plane.HORIZONTAL) {
			obra.poner(x + lado.getStepX(), 9, 7 + lado.getStepZ(), postigo(Blocks.DARK_OAK_TRAPDOOR, lado));
		}
		// Repisa sobre el fuego.
		for (int r = 1; r <= 3; r++) {
			obra.poner(r * s, 3, 6, Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
		}
		obra.caja(-1, 1, 5, 1, 1, 6, Blocks.CARPET.pick(color));
		for (int z = 2; z <= 3; z++) {
			obra.poner(3 * s, 1, z, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
			obra.poner(2 * s, 1, z, escalera(Blocks.SPRUCE_STAIRS, este(-s)));
		}
		obra.poner(3 * s, 2, 3, vela(3));
	}

	private static void cocina(Obra obra, int s) {
		obra.poner(3 * s, 2, 2, Blocks.CAKE);
		obra.poner(-3 * s, 1, 7, Blocks.SMOKER.defaultBlockState().setValue(SmokerBlock.FACING, Direction.NORTH));
		obra.poner(-2 * s, 1, 7, Blocks.CRAFTING_TABLE);
		obra.poner(-2 * s, 2, 7, Blocks.POTTED_BROWN_MUSHROOM);
		barril(obra, -s, 1, 7, Direction.NORTH);
		obra.poner(-3 * s, 1, 6, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
		barril(obra, -3 * s, 1, 5, este(s));
		obra.poner(-3 * s, 1, 1, Blocks.HAY_BLOCK);
		obra.poner(-3 * s, 3, 5, Blocks.SPRUCE_SHELF.defaultBlockState().setValue(ShelfBlock.FACING, este(s)));
	}

	private static void tallerDeMinero(Obra obra, int s) {
		obra.poner(3 * s, 2, 2, Blocks.POTTED_RED_MUSHROOM);
		obra.poner(-3 * s, 1, 7, Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, Direction.NORTH));
		obra.poner(-3 * s, 2, 7, Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, Direction.NORTH));
		obra.poner(-2 * s, 1, 7, Blocks.STONECUTTER.defaultBlockState().setValue(StonecutterBlock.FACING, Direction.NORTH));
		obra.poner(-s, 1, 7, Blocks.CRAFTING_TABLE);
		barril(obra, -3 * s, 1, 6, este(s));
		obra.poner(-3 * s, 1, 5, Blocks.RAW_COPPER_BLOCK);
		obra.poner(-3 * s, 1, 1, Blocks.DEEPSLATE_IRON_ORE);
		obra.poner(-3 * s, 2, 1, Blocks.LANTERN);
		obra.poner(-3 * s, 3, 5, Blocks.SPRUCE_SHELF.defaultBlockState().setValue(ShelfBlock.FACING, este(s)));
	}

	private static void estudio(Obra obra, int s, DyeColor color) {
		obra.poner(3 * s, 2, 2, Blocks.POTTED_BROWN_MUSHROOM);
		for (int x = 1; x <= 3; x++) {
			obra.caja(-x * s, 1, 7, -x * s, x == 2 ? 3 : 2, 7, Blocks.BOOKSHELF);
		}
		obra.poner(-3 * s, 1, 6, Blocks.BOOKSHELF);
		obra.poner(-3 * s, 2, 6, vela(4));
		obra.poner(-3 * s, 1, 5, Blocks.CARTOGRAPHY_TABLE);
		obra.poner(-3 * s, 1, 1, Blocks.LOOM.defaultBlockState().setValue(LoomBlock.FACING, este(s)));
		obra.poner(-3 * s, 2, 1, Blocks.WOOL.pick(color));
		obra.poner(-s, 1, 6, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.NORTH));
	}

	static void granSalon(Obra obra) {
		Estilo e = new Estilo(8, 19, 7, Blocks.DARK_OAK_LOG, Blocks.POLISHED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS,
			Blocks.CUT_COPPER_STAIRS.waxed().unaffected(), Blocks.CUT_COPPER.waxed().unaffected(), 1);
		estructura(obra, e);
		obra.caja(-1, 0, 0, 1, 0, 14, Blocks.POLISHED_BLACKSTONE_BRICKS);
		// Remate de la cumbrera, como proa de barco.
		int cumbre = e.alto() + e.mitad() + 1;
		for (int z : new int[] {-2, 20}) {
			obra.poner(0, cumbre, z, Blocks.DARK_OAK_PLANKS);
			obra.poner(0, cumbre + 1, z, escalera(Blocks.DARK_OAK_STAIRS, z < 0 ? Direction.NORTH : Direction.SOUTH));
		}
		for (int z = 3; z <= 15; z += 4) {
			for (int x : new int[] {-4, 4}) {
				obra.caja(x, 1, z, x, 8, z, Blocks.DARK_OAK_LOG);
				obra.poner(x, 1, z, Blocks.CHISELED_DEEPSLATE);
			}
			for (int x = -6; x <= 6; x++) {
				obra.poner(x, 9, z, viga(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
			}
			for (int x : new int[] {-2, 2}) {
				obra.poner(x, 8, z, Blocks.IRON_CHAIN);
				obra.poner(x, 7, z, farolColgante());
			}
		}
		// Fogón largo al centro.
		for (int z = 5; z <= 11; z++) {
			for (int x = -1; x <= 1; x++) {
				boolean fuego = x == 0 && z > 5 && z < 11;
				obra.poner(x, 1, z, fuego ? Blocks.CAMPFIRE : Blocks.POLISHED_DEEPSLATE_SLAB);
			}
		}
		for (int lado : new int[] {-1, 1}) {
			for (int z = 4; z <= 13; z++) {
				obra.poner(lado * 6, 1, z, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
				if (z % 4 != 3) {
					obra.poner(lado * 5, 1, z, escalera(Blocks.SPRUCE_STAIRS, lado > 0 ? Direction.WEST : Direction.EAST));
				}
			}
			obra.poner(lado * 6, 2, 6, Blocks.CAKE);
			obra.poner(lado * 6, 2, 11, Blocks.LANTERN);
			for (int z = 6; z <= 14; z += 4) {
				Direction hacia = lado > 0 ? Direction.WEST : Direction.EAST;
				obra.poner(lado * 7, 6, z, Blocks.WALL_BANNER.pick(z == 10 ? DyeColor.YELLOW : DyeColor.RED).defaultBlockState().setValue(WallBannerBlock.FACING, hacia));
			}
			cofre(obra, lado * 3, 2, 17, Direction.NORTH);
		}
		// Trono.
		for (int x = -3; x <= 3; x++) {
			obra.poner(x, 1, 15, escalera(Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.SOUTH));
			obra.poner(x, 1, 16, Blocks.POLISHED_BLACKSTONE);
			obra.poner(x, 1, 17, Blocks.POLISHED_BLACKSTONE);
		}
		obra.caja(-1, 2, 17, 1, 4, 17, Blocks.POLISHED_BLACKSTONE_BRICKS);
		obra.poner(0, 5, 17, Blocks.GOLD_BLOCK);
		obra.poner(0, 2, 16, escalera(Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.SOUTH));
		obra.poner(-1, 2, 16, Blocks.GILDED_BLACKSTONE);
		obra.poner(1, 2, 16, Blocks.GILDED_BLACKSTONE);
	}

	static void forja(Obra obra) {
		Estilo e = new Estilo(6, 11, 5, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.DEEPSLATE_BRICKS,
			Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILES, 1);
		estructura(obra, e);
		// Frente abierto y piso de piedra.
		obra.caja(-5, 1, 0, 5, 4, 0, Blocks.AIR);
		obra.caja(-5, 1, -1, 5, 3, -1, Blocks.AIR);
		obra.caja(-5, 0, 0, 5, 0, 9, Blocks.DEEPSLATE_TILES);
		for (int x : new int[] {-3, 3}) {
			obra.caja(x, 1, 0, x, 4, 0, Blocks.POLISHED_BLACKSTONE_BRICKS);
			obra.poner(x, 4, 4, farolColgante());
			obra.poner(x, 5, 4, Blocks.IRON_CHAIN);
			for (int viga = -5; viga <= 5; viga++) {
				obra.poner(viga, 6, 4, viga(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
			}
		}
		// Horno grande al fondo.
		obra.caja(-3, 1, 8, 3, 4, 9, Blocks.POLISHED_BLACKSTONE_BRICKS);
		obra.caja(-1, 5, 8, 1, 13, 9, Blocks.POLISHED_BLACKSTONE_BRICKS);
		obra.caja(-1, 2, 8, 1, 3, 8, Blocks.AIR);
		for (int x = -1; x <= 1; x++) {
			obra.poner(x, 1, 8, Blocks.LAVA_CAULDRON);
		}
		for (int x : new int[] {-3, -2, 2, 3}) {
			obra.poner(x, 2, 8, Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlastFurnaceBlock.FACING, Direction.NORTH));
		}
		obra.poner(-1, 1, 5, Blocks.ANVIL);
		obra.poner(2, 1, 5, Blocks.ANVIL);
		obra.poner(5, 1, 7, Blocks.SMITHING_TABLE);
		obra.poner(5, 1, 6, Blocks.SMITHING_TABLE);
		obra.poner(5, 1, 3, Blocks.GRINDSTONE);
		obra.poner(-5, 1, 6, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
		barril(obra, -5, 1, 7, Direction.UP);
		barril(obra, -5, 2, 7, Direction.NORTH);
		obra.poner(-5, 1, 3, Blocks.RAW_IRON_BLOCK);
		obra.poner(-5, 1, 4, Blocks.COAL_BLOCK);
	}

	static void taberna(Obra obra) {
		Estilo e = new Estilo(7, 11, 5, Blocks.SPRUCE_LOG, Blocks.COBBLED_DEEPSLATE, Blocks.MUD_BRICKS, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_PLANKS, 1);
		estructura(obra, e);
		vigaConFarol(obra, e, 3);
		vigaConFarol(obra, e, 7);
		chimenea(obra, -4, 9, 11);
		// Barra con barriles detrás.
		for (int x = 1; x <= 6; x++) {
			barril(obra, x, 1, 9, Direction.NORTH);
			barril(obra, x, 2, 9, Direction.NORTH);
			if (x > 1) {
				obra.poner(x, 1, 7, viga(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
			}
		}
		obra.poner(6, 1, 8, Blocks.SMOKER.defaultBlockState().setValue(SmokerBlock.FACING, Direction.WEST));
		obra.poner(3, 2, 7, Blocks.CAKE);
		obra.poner(5, 2, 7, Blocks.LANTERN);
		for (int[] lugar : new int[][] {{-5, 2}, {-5, 6}, {5, 3}}) {
			mesa(obra, lugar[0], lugar[1]);
			obra.poner(lugar[0], 1, lugar[1] - 1, escalera(Blocks.SPRUCE_STAIRS, Direction.NORTH));
			obra.poner(lugar[0], 1, lugar[1] + 1, escalera(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
		}
		// Letrero de barriles junto a la puerta.
		barril(obra, 4, 1, -1, Direction.UP);
		barril(obra, 5, 1, -1, Direction.UP);
		barril(obra, 5, 2, -1, Direction.NORTH);
	}

	static void almacen(Obra obra) {
		Estilo e = new Estilo(4, 9, 4, Blocks.POLISHED_DEEPSLATE, Blocks.COBBLED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILES, 0);
		estructura(obra, e);
		vigaConFarol(obra, e, 4);
		for (int z = 1; z <= 7; z++) {
			if (z != 4) {
				barril(obra, -3, 1, z, Direction.EAST);
				if (z % 3 != 0) {
					barril(obra, -3, 2, z, Direction.EAST);
				}
			}
		}
		obra.poner(3, 1, 7, Blocks.RAW_IRON_BLOCK);
		obra.poner(3, 1, 6, Blocks.RAW_COPPER_BLOCK);
		obra.poner(3, 2, 7, Blocks.RAW_COPPER_BLOCK);
		obra.poner(2, 1, 7, Blocks.COAL_BLOCK);
		cofre(obra, 3, 1, 2, Direction.WEST);
		cofre(obra, 0, 1, 7, Direction.NORTH);
	}

	/** Rey enano con su martillo, mirando a la puerta sur. */
	static void estatua(Obra obra) {
		obra.caja(-3, 1, -3, 3, 1, 3, Blocks.POLISHED_BLACKSTONE);
		obra.caja(-2, 2, -2, 2, 2, 2, Blocks.CHISELED_POLISHED_BLACKSTONE);
		for (int[] esquina : new int[][] {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}}) {
			obra.poner(esquina[0], 2, esquina[1], Blocks.LANTERN);
		}
		Block piedra = Blocks.POLISHED_DEEPSLATE;
		Block barba = Blocks.CUT_COPPER.waxed().unaffected();
		for (int x : new int[] {-1, 1}) {
			obra.caja(x, 3, -1, x, 4, 0, piedra);
			obra.poner(x, 3, 1, Blocks.POLISHED_DEEPSLATE_SLAB);
		}
		obra.caja(-1, 5, -1, 1, 8, 0, piedra);
		obra.caja(-1, 5, 0, 1, 5, 0, Blocks.GILDED_BLACKSTONE);
		for (int x : new int[] {-2, 2}) {
			obra.caja(x, 6, -1, x, 8, 0, piedra);
			obra.poner(x, 8, 0, Blocks.CHISELED_DEEPSLATE);
			obra.poner(x, 6, 1, piedra);
		}
		obra.caja(-1, 9, -1, 1, 10, 0, Blocks.POLISHED_TUFF);
		obra.poner(-1, 10, 0, Blocks.SHROOMLIGHT);
		obra.poner(1, 10, 0, Blocks.SHROOMLIGHT);
		obra.poner(0, 10, 1, Blocks.POLISHED_TUFF);
		obra.caja(-1, 8, 1, 1, 9, 1, barba);
		obra.caja(0, 6, 1, 0, 7, 1, barba);
		obra.poner(-1, 7, 1, escalera(Blocks.CUT_COPPER_STAIRS.waxed().unaffected(), Direction.EAST).setValue(StairBlock.HALF, Half.TOP));
		obra.poner(1, 7, 1, escalera(Blocks.CUT_COPPER_STAIRS.waxed().unaffected(), Direction.WEST).setValue(StairBlock.HALF, Half.TOP));
		obra.caja(-1, 11, -1, 1, 11, 0, Blocks.POLISHED_BLACKSTONE);
		obra.poner(0, 12, 0, Blocks.GOLD_BLOCK);
		// Martillo.
		obra.caja(2, 3, 2, 2, 8, 2, Blocks.DARK_OAK_LOG);
		obra.poner(2, 6, 2, Blocks.STRIPPED_DARK_OAK_LOG);
		obra.caja(1, 9, 2, 3, 10, 2, Blocks.POLISHED_BLACKSTONE_BRICKS);
		obra.caja(2, 9, 2, 2, 10, 2, Blocks.GILDED_BLACKSTONE);
	}

	static void puesto(Obra obra, boolean minerales) {
		Block tela = Blocks.WOOL.pick(minerales ? DyeColor.RED : DyeColor.YELLOW);
		for (int x : new int[] {-1, 1}) {
			obra.caja(x, 1, 1, x, 3, 1, Blocks.SPRUCE_FENCE);
			obra.caja(x, 1, -1, x, 3, -1, Blocks.SPRUCE_FENCE);
		}
		for (int x = -1; x <= 1; x++) {
			for (int z = -1; z <= 1; z++) {
				obra.poner(x, 4, z, x == 0 ? Blocks.WOOL.pick(DyeColor.WHITE) : tela);
			}
		}
		barril(obra, 0, 1, -1, Direction.UP);
		obra.poner(0, 2, -1, minerales ? Blocks.RAW_COPPER_BLOCK : Blocks.POTTED_BROWN_MUSHROOM);
		obra.poner(0, 3, 0, farolColgante());
	}

	/** Huerto de hongos con uno gigante al centro. */
	static void huerto(Obra obra) {
		for (int x = -6; x <= 6; x++) {
			for (int z = -6; z <= 6; z++) {
				boolean borde = Math.abs(x) == 6 || Math.abs(z) == 6;
				if (borde) {
					if (!(z == -6 && Math.abs(x) <= 1)) {
						obra.poner(x, 1, z, Blocks.SPRUCE_FENCE);
					}
					continue;
				}
				if (x == 0 && z < -1 || z % 3 == 0 && Math.abs(z) == 3) {
					obra.poner(x, 0, z, Blocks.PACKED_MUD);
					continue;
				}
				obra.poner(x, 0, z, Blocks.MYCELIUM);
				int dado = obra.dado(x, 1, z, 10);
				if (dado < 6) {
					obra.poner(x, 1, z, dado < 4 ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM);
				}
			}
		}
		for (int[] esquina : new int[][] {{-6, -6}, {6, -6}, {-6, 6}, {6, 6}}) {
			obra.poner(esquina[0], 2, esquina[1], Blocks.LANTERN);
		}
		obra.caja(0, 1, 0, 0, 5, 0, Blocks.MUSHROOM_STEM);
		for (int x = -2; x <= 2; x++) {
			for (int z = -2; z <= 2; z++) {
				boolean esquina = Math.abs(x) == 2 && Math.abs(z) == 2;
				boolean borde = Math.abs(x) == 2 || Math.abs(z) == 2;
				if (borde && !esquina) {
					obra.poner(x, 5, z, Blocks.RED_MUSHROOM_BLOCK);
				} else if (!borde) {
					obra.poner(x, 6, z, Blocks.RED_MUSHROOM_BLOCK);
				}
			}
		}
		obra.poner(0, 5, -1, Blocks.SHROOMLIGHT);
		obra.poner(0, 5, 1, Blocks.SHROOMLIGHT);
	}

	/** Cerro con vetas y la boca de una mina. */
	static void mina(Obra obra) {
		for (int x = -7; x <= 7; x++) {
			for (int z = -7; z <= 7; z++) {
				int alto = (int)Math.round(7.0 * (1.0 - (x * x + z * z) / 50.0)) + (obra.dado(x, 0, z, 3) == 0 ? 1 : 0);
				if (x * x + z * z > 49) {
					continue;
				}
				for (int y = 1; y <= alto; y++) {
					int dado = obra.dado(x, y, z, 40);
					obra.poner(x, y, z, dado < 3 ? Blocks.DEEPSLATE_IRON_ORE : dado < 6 ? Blocks.DEEPSLATE_COPPER_ORE : dado < 9 ? Blocks.DEEPSLATE_COAL_ORE
						: dado < 16 ? Blocks.TUFF : dado < 26 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE);
				}
			}
		}
		obra.caja(-1, 1, -7, 1, 3, 3, Blocks.AIR);
		for (int z = -7; z <= 3; z++) {
			obra.poner(0, 0, z, Blocks.PACKED_MUD);
			obra.poner(0, 1, z, Blocks.RAIL);
		}
		for (int z : new int[] {-5, -1, 3}) {
			obra.caja(-2, 1, z, -2, 3, z, Blocks.SPRUCE_LOG);
			obra.caja(2, 1, z, 2, 3, z, Blocks.SPRUCE_LOG);
			for (int x = -2; x <= 2; x++) {
				obra.poner(x, 4, z, viga(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
			}
			obra.poner(-1, 3, z, farolColgante());
		}
	}
}
