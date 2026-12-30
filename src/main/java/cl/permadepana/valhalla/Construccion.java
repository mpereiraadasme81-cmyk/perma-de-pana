package cl.permadepana.valhalla;

import cl.permadepana.PermaDePana;
import com.mojang.math.Transformation;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Lo que se agrega una sola vez sobre el salón generado: el trono de Odín, la campana y los tapices. */
final class Construccion {
	static final Vec3 LLEGADA = new Vec3(0.5, 65.0, 16.5);

	private static final int SUELO = Salon.SUELO;
	static final BlockPos CAMPANA = new BlockPos(0, SUELO + 2, -48);
	private static final int SIN_AVISAR = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

	/** Hay que cambiarla al cambiar el salón, para que los mundos que ya tienen Valhalla la generen de nuevo. */
	private static final String VERSION = "salon-3";

	private final ServerLevel level;
	private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

	private Construccion(ServerLevel level) {
		this.level = level;
	}

	private static Path carpeta(MinecraftServer server) {
		Identifier id = Valhalla.DIMENSION.identifier();
		return server.getWorldPath(LevelResource.ROOT).resolve("dimensions").resolve(id.getNamespace()).resolve(id.getPath());
	}

	/** Antes de cargar los mundos: aparta la Valhalla de una versión anterior del mod, sin borrarla. */
	static void apartarAnterior(MinecraftServer server) {
		Path carpeta = carpeta(server);
		if (!Files.isDirectory(carpeta) || Files.exists(carpeta.resolve(VERSION))) {
			return;
		}
		try {
			Path destino = carpeta.resolveSibling(carpeta.getFileName() + "_anterior_" + System.currentTimeMillis());
			Files.move(carpeta, destino);
			PermaDePana.LOGGER.info("Valhalla cambió: se genera de nuevo y la anterior queda en {}", destino);
		} catch (IOException e) {
			throw new UncheckedIOException("No se pudo apartar la Valhalla anterior", e);
		}
	}

	static void construir(MinecraftServer server) {
		Path marca = carpeta(server).resolve(VERSION);
		if (Files.exists(marca)) {
			return;
		}
		Construccion obra = new Construccion(Valhalla.nivel(server));
		obra.trono();
		obra.tapices();
		try {
			Files.createDirectories(marca.getParent());
			Files.createFile(marca);
		} catch (IOException e) {
			throw new UncheckedIOException("No se pudo marcar la construcción de Valhalla", e);
		}
	}

	static boolean enArena(Vec3 pos) {
		return Math.hypot(pos.x - 0.5, pos.z - 0.5 - Salon.ARENA_Z) <= Salon.ARENA_RADIO + 0.5 && pos.y < SUELO - 2;
	}

	static boolean enZonaDeDuelos(Vec3 pos) {
		for (int arena = 0; arena < Salon.ARENAS_DE_DUELO; arena++) {
			if (pos.distanceTo(centroDeDuelo(arena)) < Salon.DUELO_RADIO * 2) {
				return true;
			}
		}
		return false;
	}

	static Vec3 centroDeDuelo(int arena) {
		return new Vec3(Salon.centroDeDueloX(arena) + 0.5, SUELO + 1, 0.5);
	}

	/** Repone las tortas de las mesas cercanas. */
	static void servirBanquete(ServerLevel level, BlockPos cerca) {
		for (BlockPos pos : BlockPos.betweenClosed(cerca.getX() - 40, SUELO + 2, cerca.getZ() - 40, cerca.getX() + 40, SUELO + 2, cerca.getZ() + 40)) {
			if (Salon.esPlato(pos.getX(), pos.getZ()) && level.isLoaded(pos)) {
				level.setBlock(pos, Blocks.CAKE.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}
	}

	private void poner(int x, int y, int z, BlockState estado) {
		this.level.setBlock(this.cursor.set(x, y, z), estado, SIN_AVISAR);
	}

	private void poner(int x, int y, int z, Block bloque) {
		this.poner(x, y, z, bloque.defaultBlockState());
	}

	private void tapices() {
		for (int z = Salon.TRONO_NORTE + 8; z <= 32; z += Salon.TRAMO) {
			for (int lado : new int[] {-1, 1}) {
				for (int alto : new int[] {10, 13, 18}) {
					this.poner(lado * (Salon.NAVE - 3), SUELO + alto, z, Salon.tapiz(z / Salon.TRAMO).defaultBlockState()
						.setValue(WallBannerBlock.FACING, lado > 0 ? Direction.WEST : Direction.EAST));
				}
			}
		}
	}

	/** Cierra la nave detrás del trono, con un vitral redondo. */
	private void muroDelTrono() {
		for (int x = -Salon.NAVE; x <= Salon.NAVE; x++) {
			int lejos = Math.abs(x);
			for (int y = 1; y < Salon.altoBoveda(lejos); y++) {
				double vitral = Math.hypot(x, y - 32);
				Block bloque = Blocks.GOLD_BLOCK;
				if (vitral < 10.5) {
					bloque = vitral < 2 ? Blocks.OCHRE_FROGLIGHT : vitral >= 9.5 ? Blocks.QUARTZ_BRICKS
						: x == 0 || y == 32 || lejos == Math.abs(y - 32) ? Blocks.STAINED_GLASS.orange()
						: vitral < 5.5 ? Blocks.STAINED_GLASS.red() : Blocks.STAINED_GLASS.yellow();
				} else if (lejos == 7 || lejos == 13) {
					bloque = Blocks.QUARTZ_PILLAR;
				} else if (y == 20 || y <= 2) {
					bloque = Blocks.QUARTZ_BRICKS;
				}
				this.poner(x, SUELO + y, Salon.TRONO_NORTE, bloque);
				if (vitral < 9.5) {
					// Una pared de luz detrás del vitral, porque del otro lado sigue el salón.
					this.poner(x, SUELO + y, Salon.TRONO_NORTE - 1, Blocks.OCHRE_FROGLIGHT);
				}
			}
		}
	}

	private void trono() {
		this.muroDelTrono();
		int escalones = 5;
		int frente = Salon.TRONO_NORTE + 18;
		for (int escalon = 0; escalon < escalones; escalon++) {
			int ancho = Salon.NAVE - 3 - escalon;
			for (int x = -ancho; x <= ancho; x++) {
				for (int z = Salon.TRONO_NORTE + 1; z <= frente - escalon; z++) {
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
		int fondo = Salon.TRONO_NORTE + 4;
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
			for (int z : new int[] {Salon.TRONO_NORTE + 5, Salon.TRONO_NORTE + 11}) {
				this.poner(x, base, z, Blocks.GOLD_BLOCK);
				this.poner(x, base + 1, z, Blocks.CHISELED_QUARTZ_BLOCK);
				this.poner(x, base + 2, z, Blocks.CAMPFIRE);
			}
		}

		for (int lado : new int[] {-1, 1}) {
			this.tesoro(lado * 11, base - 1, Salon.TRONO_NORTE + 4, 4);
			this.tesoro(lado * 12, SUELO, Salon.TRONO_NORTE + 23, 4);
		}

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

	private void tesoro(int cx, int piso, int cz, int radio) {
		for (int x = -radio; x <= radio; x++) {
			for (int z = -radio; z <= radio; z++) {
				int azar = Math.floorMod((cx + x) * 73 + (cz + z) * 151 + x * z * 31, 17);
				for (int y = 1; y <= radio + 2; y++) {
					BlockState estado = Salon.monton(x, y, z, radio, azar);
					if (estado != null && this.level.getBlockState(this.cursor.set(cx + x, piso + y, cz + z)).isAir()) {
						this.poner(cx + x, piso + y, cz + z, estado);
					}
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
}
