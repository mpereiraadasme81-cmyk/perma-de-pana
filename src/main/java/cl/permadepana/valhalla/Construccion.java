package cl.permadepana.valhalla;

import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** El salón, la arena común y las arenas de duelo. Se levantan una vez por mundo y se renuevan cuando sube VERSION. */
final class Construccion {
	/** Hay que subirla al cambiar la construcción, para que los mundos que ya la tienen la renueven. */
	static final int VERSION = 2;
	static final int ARENAS_DE_DUELO = 4;
	static final Vec3 LLEGADA = new Vec3(0.5, 65.0, 16.5);

	private static final int SUELO = 64;
	private static final int SIN_AVISAR = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

	private static final int ANCHO = 22;
	private static final int NAVE = 13;
	private static final int NORTE = -75;
	private static final int SUR = 21;
	private static final int TRAMO = 8;
	private static final int ALTO_MURO = 18;
	private static final int MESA_NORTE = -44;
	private static final int MESA_SUR = 6;
	static final BlockPos CAMPANA = new BlockPos(0, SUELO + 2, -52);

	private static final int ARENA_Z = 54;
	private static final int ARENA_RADIO = 18;

	private static final int DUELO_SEPARACION = 300;
	private static final int DUELO_RADIO = 17;

	private final ServerLevel level;
	private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

	private Construccion(ServerLevel level) {
		this.level = level;
	}

	static void construir(ServerLevel level, boolean habiaOtra) {
		Construccion obra = new Construccion(level);
		if (habiaOtra) {
			obra.despejar();
		}
		obra.isla(0, 1, 54, 98, 20);
		obra.salon();
		obra.muebles();
		obra.trono();
		obra.camino();
		obra.arena();
		obra.glasir(-26, 27);
		obra.glasir(26, 27);
		for (int i = 0; i < ARENAS_DE_DUELO; i++) {
			obra.arenaDeDuelo(DUELO_SEPARACION * (i + 1));
		}
		servirBanquete(level);
	}

	private void despejar() {
		for (BlockPos pos : BlockPos.betweenClosed(-60, 40, -100, 60, 110, 100)) {
			if (!this.level.getBlockState(pos).isAir()) {
				this.level.setBlock(pos, Blocks.AIR.defaultBlockState(), SIN_AVISAR);
			}
		}
	}

	/** Los carteles se guardan con el mundo; este borra el de la construcción anterior. */
	static void quitarCartelesViejos(ServerLevel level) {
		level.getEntitiesOfClass(Display.TextDisplay.class, new AABB(-5, SUELO, -100, 5, SUELO + 20, 30),
			cartel -> Math.abs(cartel.getZ() - CAMPANA.getZ() - 0.5) > 0.1).forEach(Display.TextDisplay::discard);
	}

	static boolean enArena(Vec3 pos) {
		double x = pos.x - 0.5;
		double z = pos.z - 0.5 - ARENA_Z;
		return x * x + z * z <= (ARENA_RADIO + 0.5) * (ARENA_RADIO + 0.5) && pos.y >= SUELO;
	}

	static boolean enZonaDeDuelos(Vec3 pos) {
		return pos.x > DUELO_SEPARACION / 2.0;
	}

	static Vec3 centroDeDuelo(int arena) {
		return new Vec3(DUELO_SEPARACION * (arena + 1) + 0.5, SUELO + 1, 0.5);
	}

	static void servirBanquete(ServerLevel level) {
		for (BlockPos pos : platos()) {
			level.setBlock(pos, Blocks.CAKE.defaultBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	private static List<BlockPos> platos() {
		List<BlockPos> platos = new ArrayList<>();
		for (int z = MESA_NORTE + 2; z <= MESA_SUR; z += 5) {
			platos.add(new BlockPos(-6, SUELO + 2, z));
			platos.add(new BlockPos(6, SUELO + 2, z));
		}
		return platos;
	}

	private void poner(int x, int y, int z, BlockState estado) {
		this.level.setBlock(this.cursor.set(x, y, z), estado, SIN_AVISAR);
	}

	private void poner(int x, int y, int z, Block bloque) {
		this.poner(x, y, z, bloque.defaultBlockState());
	}

	private void isla(int cx, int cz, int rx, int rz, int profundidad) {
		for (int x = -rx; x <= rx; x++) {
			for (int z = -rz; z <= rz; z++) {
				double r = (double)(x * x) / (rx * rx) + (double)(z * z) / (rz * rz);
				if (r > 1.0) {
					continue;
				}
				int fondo = 2 + (int)(profundidad * (1.0 - r) + 2.0 * Math.sin(x * 0.7) * Math.cos(z * 0.6));
				for (int d = Math.max(fondo, 1); d >= 0; d--) {
					this.poner(cx + x, SUELO - d, cz + z, d == 0 ? Blocks.GRASS_BLOCK : d < 3 ? Blocks.DIRT : Blocks.STONE);
				}
			}
		}
	}

	/** Una nave de oro con bóveda, columnas de cuarzo a los lados y naves laterales más bajas. */
	private void salon() {
		for (int x = -ANCHO; x <= ANCHO; x++) {
			for (int z = NORTE; z <= SUR; z++) {
				this.poner(x, SUELO, z, piso(x, z));
				if (Math.abs(x) > NAVE) {
					this.poner(x, SUELO + ALTO_MURO, z, (x + z) % 4 == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.GOLD_BLOCK);
				}
				if (Math.abs(x) == ANCHO) {
					this.poner(x, SUELO + ALTO_MURO + 1, z, z % 2 == 0 ? Blocks.QUARTZ_BRICKS : Blocks.GOLD_BLOCK);
					this.muroLateral(x, z);
				}
			}
		}
		this.boveda();
		for (int z = NORTE + 1; z < SUR; z++) {
			for (int lado : new int[] {-1, 1}) {
				this.arcada(lado * NAVE, z);
			}
		}
		for (int z = NORTE + TRAMO; z < SUR; z += TRAMO) {
			for (int lado : new int[] {-1, 1}) {
				this.columna(lado * NAVE, z);
				this.poner(lado * (NAVE - 2), SUELO + 9, z, (z / TRAMO % 2 == 0 ? Blocks.WALL_BANNER.red() : Blocks.WALL_BANNER.yellow()).defaultBlockState()
					.setValue(WallBannerBlock.FACING, lado > 0 ? Direction.WEST : Direction.EAST));
			}
		}
		this.fachada(NORTE);
		this.fachada(SUR);
		for (int z = NORTE + 3 * TRAMO + 4; z < SUR; z += 2 * TRAMO) {
			this.candelabro(z);
		}
	}

	private static Block piso(int x, int z) {
		int lejos = Math.abs(x);
		if (lejos <= 2) {
			return Blocks.WOOL.red();
		}
		if (lejos == 3 || lejos == NAVE - 2) {
			return Blocks.GOLD_BLOCK;
		}
		if (Math.floorMod(x + z, TRAMO) == 0 || Math.floorMod(x - z, TRAMO) == 0) {
			return Blocks.GOLD_BLOCK;
		}
		return Math.floorMod(x + z, TRAMO) == TRAMO / 2 && Math.floorMod(x - z, TRAMO) == TRAMO / 2 ? Blocks.LAPIS_BLOCK : Blocks.SMOOTH_QUARTZ;
	}

	private void muroLateral(int x, int z) {
		int tramo = Math.floorMod(z - NORTE, TRAMO);
		int alMedio = Math.abs(tramo - TRAMO / 2);
		for (int y = 1; y < ALTO_MURO; y++) {
			Block bloque = Blocks.GOLD_BLOCK;
			if (tramo == 0) {
				bloque = y == 1 || y == ALTO_MURO - 1 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.QUARTZ_PILLAR;
			} else if (y <= 2) {
				bloque = Blocks.QUARTZ_BRICKS;
			} else if (y >= 5 && y <= 14 - alMedio && alMedio <= 1) {
				bloque = alMedio == 0 ? Blocks.STAINED_GLASS.red() : Blocks.STAINED_GLASS.yellow();
			}
			this.poner(x, SUELO + y, z, bloque);
		}
	}

	/** Alto de la bóveda sobre el suelo, a esa distancia del centro. */
	private static int altoBoveda(int x) {
		double r = NAVE + 0.5;
		return ALTO_MURO + (int)Math.round(Math.sqrt(Math.max(0.0, r * r - x * x)));
	}

	private void boveda() {
		for (int z = NORTE; z <= SUR; z++) {
			int tramo = Math.floorMod(z - NORTE, TRAMO);
			for (int x = -NAVE; x <= NAVE; x++) {
				int lejos = Math.abs(x);
				int desde = lejos == NAVE ? ALTO_MURO : Math.min(altoBoveda(lejos + 1) + 1, altoBoveda(lejos));
				for (int y = desde; y <= altoBoveda(lejos); y++) {
					// Cada escudo es un rombo de oro bruto con una luz al centro.
					int rombo = Math.abs(tramo - TRAMO / 2) + Math.abs(Math.floorMod(lejos, 6) - 3);
					this.poner(x, SUELO + y, z, tramo == 0 ? Blocks.QUARTZ_BRICKS
						: rombo == 0 ? Blocks.OCHRE_FROGLIGHT
						: rombo == 2 ? Blocks.RAW_GOLD_BLOCK : Blocks.GOLD_BLOCK);
				}
			}
		}
	}

	/** El arco entre dos columnas. */
	private void arcada(int x, int z) {
		int alMedio = Math.abs(Math.floorMod(z - NORTE, TRAMO) - TRAMO / 2);
		int desde = 11 + (int)Math.round(4.0 * Math.sqrt(Math.max(0.0, 1.0 - alMedio * alMedio / 16.0)));
		for (int y = desde; y < ALTO_MURO; y++) {
			this.poner(x, SUELO + y, z, y == desde ? Blocks.QUARTZ_BRICKS : Blocks.GOLD_BLOCK);
		}
	}

	private void columna(int cx, int cz) {
		for (int x = -1; x <= 1; x++) {
			for (int z = -1; z <= 1; z++) {
				boolean esquina = x != 0 && z != 0;
				for (int y = 1; y < ALTO_MURO; y++) {
					boolean remate = y <= 2 || y >= ALTO_MURO - 3;
					if (esquina && !remate) {
						continue;
					}
					Block bloque = y == 2 || y == ALTO_MURO - 3 ? Blocks.OCHRE_FROGLIGHT : remate ? Blocks.GOLD_BLOCK : Blocks.QUARTZ_PILLAR;
					this.poner(cx + x, SUELO + y, cz + z, bloque);
				}
			}
		}
	}

	private void fachada(int z) {
		for (int x = -ANCHO; x <= ANCHO; x++) {
			int lejos = Math.abs(x);
			int alto = lejos <= NAVE ? altoBoveda(lejos) + 1 : ALTO_MURO + 1;
			for (int y = 1; y <= alto; y++) {
				double roseton = Math.hypot(x, y - 21);
				Block bloque = Blocks.GOLD_BLOCK;
				if (z == SUR && lejos <= 4 && y <= 11 - (lejos >= 3 ? lejos - 2 : 0)) {
					continue;
				} else if (roseton < 6.5) {
					bloque = roseton < 1.5 ? Blocks.OCHRE_FROGLIGHT : roseton >= 5.5 ? Blocks.QUARTZ_BRICKS
						: x == 0 || y == 21 || lejos == Math.abs(y - 21) ? Blocks.STAINED_GLASS.orange()
						: roseton < 3.5 ? Blocks.STAINED_GLASS.red() : Blocks.STAINED_GLASS.yellow();
				} else if (lejos == NAVE || lejos == ANCHO || lejos == 5 && y <= 12) {
					bloque = Blocks.QUARTZ_PILLAR;
				} else if (y == alto || y == ALTO_MURO - 5 || y <= 2) {
					bloque = Blocks.QUARTZ_BRICKS;
				}
				this.poner(x, SUELO + y, z, bloque);
			}
		}
	}

	private void candelabro(int z) {
		int y = SUELO + 19;
		for (int cadena = y + 1; cadena < SUELO + altoBoveda(0); cadena++) {
			this.poner(0, cadena, z, Blocks.IRON_CHAIN);
		}
		BlockState farol = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
		for (int x = -4; x <= 4; x++) {
			for (int dz = -4; dz <= 4; dz++) {
				double r = Math.hypot(x, dz);
				boolean aro = Math.abs(r - 4) < 0.5;
				if (!aro && !((x == 0 || dz == 0) && r <= 4)) {
					continue;
				}
				this.poner(x, y, z + dz, r < 0.5 ? Blocks.OCHRE_FROGLIGHT : Blocks.GOLD_BLOCK);
				if (aro) {
					this.poner(x, y + 1, z + dz, velas(4));
					if ((x + dz) % 2 == 0) {
						this.poner(x, y - 1, z + dz, farol);
					}
				}
			}
		}
		this.poner(0, y - 1, z, Blocks.DIAMOND_BLOCK);
	}

	private static BlockState velas(int cuantas) {
		return Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, cuantas).setValue(CandleBlock.LIT, true);
	}

	/** Dos mesas largas con patas de oro, puestas para el banquete. */
	private void muebles() {
		BlockState mesa = Blocks.QUARTZ_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
		for (int lado : new int[] {-1, 1}) {
			for (int z = MESA_NORTE; z <= MESA_SUR; z++) {
				boolean pata = Math.floorMod(z - MESA_NORTE, 5) == 0;
				for (int x = 6; x <= 7; x++) {
					this.poner(lado * x, SUELO + 1, z, pata ? Blocks.GOLD_BLOCK.defaultBlockState() : mesa);
				}
				this.poner(lado * 5, SUELO + 1, z, asiento(lado > 0 ? Direction.WEST : Direction.EAST));
				this.poner(lado * 8, SUELO + 1, z, asiento(lado > 0 ? Direction.EAST : Direction.WEST));
				if (pata) {
					this.poner(lado * 7, SUELO + 2, z, velas(3));
				}
			}
		}
	}

	/** El respaldo de una escalera queda hacia donde mira. */
	private static BlockState asiento(Direction respaldo) {
		return Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, respaldo);
	}

	private void trono() {
		int escalones = 5;
		int frente = NORTE + 18;
		for (int escalon = 0; escalon < escalones; escalon++) {
			int ancho = NAVE - 2 - escalon;
			for (int x = -ancho; x <= ancho; x++) {
				for (int z = NORTE + 1; z <= frente - escalon; z++) {
					boolean alfombra = Math.abs(x) <= 2;
					BlockState estado = z < frente - escalon
						? (alfombra ? Blocks.WOOL.red() : Math.abs(x) == 3 || Math.abs(x) == ancho ? Blocks.GOLD_BLOCK : Blocks.SMOOTH_QUARTZ).defaultBlockState()
						: (alfombra ? Blocks.SMOOTH_QUARTZ_STAIRS : Blocks.QUARTZ_STAIRS).defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
					this.poner(x, SUELO + 1 + escalon, z, estado);
				}
			}
		}

		// El trono de Odín, en grande.
		int base = SUELO + escalones + 1;
		int fondo = NORTE + 4;
		for (int x = -4; x <= 4; x++) {
			int lejos = Math.abs(x);
			int alto = lejos == 4 ? 12 : 11 - lejos;
			for (int y = 0; y < alto; y++) {
				boolean gema = lejos == 0 && y == 8;
				this.poner(x, base + y, fondo, gema ? Blocks.DIAMOND_BLOCK
					: lejos == 4 ? (y == alto - 1 ? Blocks.OCHRE_FROGLIGHT : Blocks.QUARTZ_PILLAR)
					: lejos <= 1 && y >= 3 && y <= 6 ? Blocks.WOOL.red() : Blocks.GOLD_BLOCK);
			}
			for (int z = 1; z <= 3; z++) {
				if (lejos == 4) {
					this.poner(x, base, fondo + z, Blocks.GOLD_BLOCK);
				} else if (lejos == 3) {
					for (int y = 0; y <= 3; y++) {
						this.poner(x, base + y, fondo + z, y == 3 && z == 3 ? Blocks.EMERALD_BLOCK : Blocks.GOLD_BLOCK);
					}
				} else {
					this.poner(x, base, fondo + z, Blocks.GOLD_BLOCK);
					this.poner(x, base + 1, fondo + z, z == 3 ? Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH)
						: Blocks.WOOL.red().defaultBlockState());
				}
			}
		}
		for (int x : new int[] {-7, 7}) {
			for (int z : new int[] {NORTE + 5, NORTE + 11}) {
				this.poner(x, base, z, Blocks.GOLD_BLOCK);
				this.poner(x, base + 1, z, Blocks.CHISELED_QUARTZ_BLOCK);
				this.poner(x, base + 2, z, Blocks.CAMPFIRE);
			}
		}

		this.tesoro(-ANCHO + 4, NORTE + 5, 6);
		this.tesoro(ANCHO - 4, NORTE + 5, 6);
		this.tesoro(-ANCHO + 3, NORTE + 17, 4);
		this.tesoro(ANCHO - 3, NORTE + 17, 4);
		this.tesoro(-ANCHO + 3, SUR - 5, 4);
		this.tesoro(ANCHO - 3, SUR - 5, 4);

		// La campana del reto, al pie del trono.
		for (int x = -1; x <= 1; x++) {
			for (int z = -1; z <= 1; z++) {
				this.poner(x, SUELO, CAMPANA.getZ() + z, Blocks.GOLD_BLOCK);
			}
		}
		this.poner(0, SUELO + 1, CAMPANA.getZ(), Blocks.CHISELED_QUARTZ_BLOCK);
		this.level.setBlock(CAMPANA, Blocks.BELL.defaultBlockState(), SIN_AVISAR);
		this.cartel(new Vec3(0.5, SUELO + 4.2, CAMPANA.getZ() + 0.5), 1.4F, Component.empty()
			.append(Component.literal("Toca la campana").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
			.append("\npara retar al guerrero de Odín\ny volver a la vida"));
	}

	/** Un montón de oro con gemas. */
	private void tesoro(int cx, int cz, int radio) {
		for (int x = -radio; x <= radio; x++) {
			for (int z = -radio; z <= radio; z++) {
				int azar = Math.floorMod((cx + x) * 73 + (cz + z) * 151 + x * z * 31, 17);
				int alto = (int)Math.round((radio - Math.hypot(x, z)) * 1.1 + azar % 3 * 0.5 - 0.5);
				for (int y = 1; y <= alto; y++) {
					this.cursor.set(cx + x, SUELO + y, cz + z);
					if (Math.abs(cx + x) >= ANCHO || cz + z <= NORTE || cz + z >= SUR || !this.level.getBlockState(this.cursor).isAir()) {
						continue;
					}
					boolean cima = y == alto;
					this.poner(cx + x, SUELO + y, cz + z, cima && azar == 3 ? Blocks.EMERALD_BLOCK : cima && azar == 8 ? Blocks.DIAMOND_BLOCK
						: cima && azar == 12 ? Blocks.REDSTONE_BLOCK : azar % 3 == 0 ? Blocks.RAW_GOLD_BLOCK : Blocks.GOLD_BLOCK);
				}
			}
		}
	}

	private void cartel(Vec3 pos, float tamano, Component texto) {
		Display.TextDisplay cartel = new Display.TextDisplay(EntityTypes.TEXT_DISPLAY, this.level);
		cartel.snapTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
		cartel.setText(texto);
		cartel.setBillboardConstraints(Display.BillboardConstraints.VERTICAL);
		cartel.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(tamano), new Quaternionf()));
		this.level.addFreshEntity(cartel);
	}

	private void camino() {
		for (int z = SUR + 1; z <= ARENA_Z - ARENA_RADIO; z++) {
			for (int x = -3; x <= 3; x++) {
				this.poner(x, SUELO, z, Math.abs(x) == 3 ? Blocks.GOLD_BLOCK : Blocks.SMOOTH_QUARTZ);
			}
			if ((z - SUR) % 5 == 0) {
				for (int x : new int[] {-4, 4}) {
					this.poner(x, SUELO + 1, z, Blocks.GOLD_BLOCK);
					this.poner(x, SUELO + 2, z, Blocks.LANTERN);
				}
			}
		}
	}

	private void arena() {
		int borde = ARENA_RADIO + 7;
		for (int x = -borde; x <= borde; x++) {
			for (int dz = -borde; dz <= borde; dz++) {
				double r = Math.sqrt(x * x + dz * dz);
				int z = ARENA_Z + dz;
				boolean entrada = Math.abs(x) <= 3 && dz < 0;
				if (r <= ARENA_RADIO + 0.5) {
					this.poner(x, SUELO, z, Math.abs(r - 6) < 0.5 ? Blocks.GOLD_BLOCK : Blocks.SAND);
				} else if (r <= borde && !entrada) {
					// Muro y graderías para mirar los combates.
					int alto = Math.min(5, 3 + (int)((r - ARENA_RADIO - 0.5) / 2));
					for (int y = 0; y <= alto; y++) {
						this.poner(x, SUELO + y, z, y == alto ? Blocks.SMOOTH_QUARTZ : Blocks.GOLD_BLOCK);
					}
				} else if (r <= borde) {
					this.poner(x, SUELO, z, Blocks.SMOOTH_QUARTZ);
				}
			}
		}
		// Escaleras a las graderías, a los dos lados de la entrada.
		for (int lado : new int[] {-1, 1}) {
			for (int i = 0; i < 5; i++) {
				for (int ancho = 0; ancho < 2; ancho++) {
					int x = lado * (4 + i);
					int z = ARENA_Z - borde - 1 - ancho;
					for (int y = 1; y <= i; y++) {
						this.poner(x, SUELO + y, z, Blocks.GOLD_BLOCK);
					}
					this.poner(x, SUELO + i + 1, z, Blocks.QUARTZ_STAIRS.defaultBlockState()
						.setValue(StairBlock.FACING, lado > 0 ? Direction.EAST : Direction.WEST));
				}
			}
			for (int z = ARENA_Z - borde - 2; z <= ARENA_Z - borde + 3; z++) {
				for (int x = 9; x <= 10; x++) {
					for (int y = 1; y <= 5; y++) {
						this.poner(lado * x, SUELO + y, z, y == 5 ? Blocks.SMOOTH_QUARTZ : Blocks.GOLD_BLOCK);
					}
				}
			}
		}
	}

	/** El árbol de hojas doradas que crece frente a Valhalla. */
	private void glasir(int cx, int cz) {
		int copa = SUELO + 11;
		for (int x = -5; x <= 5; x++) {
			for (int y = -4; y <= 4; y++) {
				for (int z = -5; z <= 5; z++) {
					double r = x * x + y * y * 1.5 + z * z;
					if (r <= 27) {
						this.poner(cx + x, copa + y, cz + z, Math.floorMod(x * 7 + y * 5 + z * 3, 11) == 0 ? Blocks.SHROOMLIGHT : Blocks.WOOL.yellow());
					}
				}
			}
		}
		for (int y = SUELO + 1; y <= copa; y++) {
			this.poner(cx, y, cz, Blocks.DARK_OAK_LOG);
			this.poner(cx + 1, y, cz, Blocks.DARK_OAK_LOG);
			this.poner(cx, y, cz + 1, Blocks.DARK_OAK_LOG);
			this.poner(cx + 1, y, cz + 1, Blocks.DARK_OAK_LOG);
		}
	}

	private void arenaDeDuelo(int cx) {
		int borde = DUELO_RADIO + 1;
		for (int x = -borde; x <= borde; x++) {
			for (int z = -borde; z <= borde; z++) {
				double r = Math.sqrt(x * x + z * z);
				if (r > borde + 0.5) {
					continue;
				}
				boolean muro = r > DUELO_RADIO - 0.5;
				for (int d = 1; d <= 2 + (int)(borde - r) / 2; d++) {
					this.poner(cx + x, SUELO - d, z, Blocks.DEEPSLATE);
				}
				this.poner(cx + x, SUELO, z, Math.abs(r - 12) < 0.5 || r < 1.5 ? Blocks.GOLD_BLOCK : Blocks.POLISHED_BLACKSTONE_BRICKS);
				if (muro) {
					for (int y = 1; y <= 12; y++) {
						this.poner(cx + x, SUELO + y, z, y == 3 ? Blocks.QUARTZ_BRICKS : y < 3 ? Blocks.GOLD_BLOCK : Blocks.BARRIER);
					}
				}
			}
		}
		for (int x : new int[] {-10, 10}) {
			for (int z : new int[] {-10, 10}) {
				for (int y = 1; y <= 4; y++) {
					this.poner(cx + x, SUELO + y, z, y == 4 ? Blocks.OCHRE_FROGLIGHT : Blocks.QUARTZ_PILLAR);
				}
			}
		}
	}
}
