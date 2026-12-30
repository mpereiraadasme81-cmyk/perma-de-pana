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
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** El salón, la arena común y las arenas de duelo. Se levantan una sola vez, al crear el mundo. */
final class Construccion {
	static final int ARENAS_DE_DUELO = 4;
	static final Vec3 LLEGADA = new Vec3(0.5, 65.0, 16.5);

	private static final int SUELO = 64;
	private static final int SIN_AVISAR = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

	private static final int ANCHO = 13;
	private static final int NORTE = -41;
	private static final int SUR = 21;
	private static final int ALTO_MURO = 11;

	private static final int ARENA_Z = 54;
	private static final int ARENA_RADIO = 18;

	private static final int DUELO_SEPARACION = 300;
	private static final int DUELO_RADIO = 17;

	private final ServerLevel level;
	private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

	private Construccion(ServerLevel level) {
		this.level = level;
	}

	static void construir(ServerLevel level) {
		Construccion obra = new Construccion(level);
		obra.isla(0, 14, 44, 76, 16);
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
		for (int z = -20; z <= 10; z += 5) {
			platos.add(new BlockPos(-7, SUELO + 2, z));
			platos.add(new BlockPos(7, SUELO + 2, z));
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

	private void salon() {
		BlockState vidrio = Blocks.STAINED_GLASS.yellow().defaultBlockState();
		for (int x = -ANCHO; x <= ANCHO; x++) {
			for (int z = NORTE; z <= SUR; z++) {
				boolean alfombra = Math.abs(x) == 3 && z > -30;
				this.poner(x, SUELO, z, alfombra ? Blocks.GOLD_BLOCK : (x + z) % 2 == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.DEEPSLATE_TILES);

				boolean lateral = Math.abs(x) == ANCHO;
				boolean frente = z == NORTE || z == SUR;
				if (!lateral && !frente) {
					continue;
				}
				boolean pilar = lateral ? (z - NORTE) % 6 == 0 || frente : Math.abs(x) % 6 == 1;
				int alto = ALTO_MURO + (frente ? ANCHO - Math.abs(x) : 0);
				for (int y = 1; y <= alto; y++) {
					boolean puerta = z == SUR && Math.abs(x) <= 2 && y <= 7;
					if (puerta) {
						continue;
					}
					boolean ventana = !pilar && y >= 5 && y <= 9;
					this.poner(x, SUELO + y, z, pilar ? Blocks.DARK_OAK_LOG.defaultBlockState()
						: ventana ? vidrio
						: (y <= 2 ? Blocks.DEEPSLATE_BRICKS : Blocks.SPRUCE_PLANKS).defaultBlockState());
				}
			}
		}

		// El techo de escudos dorados.
		for (int z = NORTE - 2; z <= SUR + 2; z++) {
			for (int x = -ANCHO - 2; x <= ANCHO + 2; x++) {
				int y = SUELO + ALTO_MURO + 1 + ANCHO - Math.abs(x);
				boolean borde = z == NORTE - 2 || z == SUR + 2;
				boolean viga = (z - NORTE) % 6 == 0;
				this.poner(x, y, z, borde || viga ? Blocks.DARK_OAK_PLANKS : (Math.abs(x) + Math.floorMod(z, 6)) % 3 == 0 ? Blocks.RAW_GOLD_BLOCK : Blocks.GOLD_BLOCK);
			}
		}

		BlockState farol = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
		for (int z = NORTE + 6; z < SUR; z += 6) {
			for (int x = -ANCHO + 1; x < ANCHO; x++) {
				this.poner(x, SUELO + ALTO_MURO, z, Blocks.DARK_OAK_PLANKS);
			}
			for (int x : new int[] {-7, 0, 7}) {
				this.poner(x, SUELO + ALTO_MURO - 1, z, Blocks.IRON_CHAIN);
				this.poner(x, SUELO + ALTO_MURO - 2, z, Blocks.IRON_CHAIN);
				this.poner(x, SUELO + ALTO_MURO - 3, z, farol);
			}
			this.estandarte(-ANCHO + 1, SUELO + 7, z, Direction.EAST);
			this.estandarte(ANCHO - 1, SUELO + 7, z, Direction.WEST);
		}
	}

	private void estandarte(int x, int y, int z, Direction hacia) {
		Block color = Math.floorMod(z, 12) < 6 ? Blocks.WALL_BANNER.red() : Blocks.WALL_BANNER.yellow();
		this.poner(x, y, z, color.defaultBlockState().setValue(WallBannerBlock.FACING, hacia));
	}

	private void muebles() {
		// El fuego largo al centro del salón.
		for (int z = -18; z <= 8; z++) {
			this.poner(-1, SUELO + 1, z, Blocks.DEEPSLATE_BRICK_SLAB);
			this.poner(1, SUELO + 1, z, Blocks.DEEPSLATE_BRICK_SLAB);
			this.poner(0, SUELO, z, Blocks.DEEPSLATE_BRICKS);
			this.poner(0, SUELO + 1, z, z == -18 || z == 8 ? Blocks.DEEPSLATE_BRICK_SLAB : Blocks.CAMPFIRE);
		}

		BlockState mesa = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
		BlockState vela = Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true);
		for (int lado : new int[] {-1, 1}) {
			for (int z = -21; z <= 11; z++) {
				this.poner(lado * 7, SUELO + 1, z, mesa);
				this.poner(lado * 5, SUELO + 1, z, asiento(lado > 0 ? Direction.WEST : Direction.EAST));
				this.poner(lado * 9, SUELO + 1, z, asiento(lado > 0 ? Direction.EAST : Direction.WEST));
				if (Math.floorMod(z, 5) == 2) {
					this.poner(lado * 7, SUELO + 2, z, vela);
				}
			}
		}
	}

	/** El respaldo de una escalera queda hacia donde mira. */
	private static BlockState asiento(Direction respaldo) {
		return Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, respaldo);
	}

	private void trono() {
		for (int escalon = 0; escalon < 3; escalon++) {
			for (int x = -7 + escalon; x <= 7 - escalon; x++) {
				for (int z = NORTE + 1; z <= -32 - escalon; z++) {
					this.poner(x, SUELO + 1 + escalon, z, z == -32 - escalon
						? Blocks.POLISHED_BLACKSTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH)
						: Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
				}
			}
		}

		int base = SUELO + 4;
		int fondo = NORTE + 2;
		for (int x = -2; x <= 2; x++) {
			int alto = 7 - Math.abs(x);
			for (int y = 0; y < alto; y++) {
				this.poner(x, base + y, fondo, Math.abs(x) == 2 ? Blocks.DARK_OAK_LOG : Blocks.GOLD_BLOCK);
			}
		}
		for (int x = -1; x <= 1; x++) {
			this.poner(x, base, fondo + 1, asiento(Direction.NORTH));
		}
		this.poner(-2, base, fondo + 1, Blocks.GOLD_BLOCK);
		this.poner(2, base, fondo + 1, Blocks.GOLD_BLOCK);
		for (int x : new int[] {-5, 5}) {
			this.poner(x, base, fondo + 1, Blocks.GOLD_BLOCK);
			this.poner(x, base + 1, fondo + 1, Blocks.CAMPFIRE);
		}

		// La campana del reto, al pie del trono.
		this.poner(0, SUELO + 1, -28, Blocks.CHISELED_DEEPSLATE);
		this.poner(0, SUELO + 2, -28, Blocks.BELL);
		this.cartel(new Vec3(0.5, SUELO + 4.2, -27.5), 1.4F, Component.empty()
			.append(Component.literal("Toca la campana").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
			.append("\npara retar al guerrero de Odín\ny volver a la vida"));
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
				this.poner(x, SUELO, z, Math.abs(x) == 3 ? Blocks.GOLD_BLOCK : Blocks.DEEPSLATE_TILES);
			}
			if ((z - SUR) % 5 == 0) {
				for (int x : new int[] {-4, 4}) {
					this.poner(x, SUELO + 1, z, Blocks.DEEPSLATE_BRICK_WALL);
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
					int alto = 3 + (int)((r - ARENA_RADIO - 0.5) / 2);
					for (int y = 0; y <= alto; y++) {
						this.poner(x, SUELO + y, z, y == alto ? Blocks.SPRUCE_PLANKS : Blocks.DEEPSLATE_BRICKS);
					}
				} else if (r <= borde) {
					this.poner(x, SUELO, z, Blocks.DEEPSLATE_TILES);
				}
			}
		}
		// Escaleras a las graderías, a los dos lados de la entrada.
		for (int lado : new int[] {-1, 1}) {
			for (int i = 0; i < 6; i++) {
				for (int ancho = 0; ancho < 2; ancho++) {
					int x = lado * (4 + i);
					int z = ARENA_Z - borde - 1 - ancho;
					for (int y = 1; y <= i; y++) {
						this.poner(x, SUELO + y, z, Blocks.DEEPSLATE_BRICKS);
					}
					this.poner(x, SUELO + i + 1, z, Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState()
						.setValue(StairBlock.FACING, lado > 0 ? Direction.EAST : Direction.WEST));
				}
			}
			for (int z = ARENA_Z - borde - 2; z <= ARENA_Z - borde + 3; z++) {
				for (int x = 10; x <= 11; x++) {
					for (int y = 1; y <= 6; y++) {
						this.poner(lado * x, SUELO + y, z, y == 6 ? Blocks.SPRUCE_PLANKS : Blocks.DEEPSLATE_BRICKS);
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
						this.poner(cx + x, SUELO + y, z, y <= 3 ? Blocks.DEEPSLATE_BRICKS : Blocks.BARRIER);
					}
				}
			}
		}
		for (int x : new int[] {-10, 10}) {
			for (int z : new int[] {-10, 10}) {
				for (int y = 1; y <= 4; y++) {
					this.poner(cx + x, SUELO + y, z, y == 4 ? Blocks.SHROOMLIGHT : Blocks.DARK_OAK_LOG);
				}
			}
		}
	}
}
