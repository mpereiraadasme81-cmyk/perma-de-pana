package cl.permadepana.valhalla;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.jspecify.annotations.Nullable;

/**
 * El plano del salón, que ocupa toda la dimensión: dice qué bloque va en cada posición.
 * Las naves corren de norte a sur y se repiten sin fin; al centro están la rotonda de la arena y el espacio del trono.
 */
final class Salon {
	static final int SUELO = 64;
	/** Límites de lo construido, para no recorrer la altura entera del mundo. */
	static final int FONDO = SUELO - 9;
	static final int CIMA = SUELO + 66;

	/** Distancia entre los centros de dos naves. */
	private static final int NAVES = 48;
	static final int NAVE = 17;
	static final int TRAMO = 16;
	static final int ALTO = 30;

	static final int TRONO_NORTE = -72;
	static final int TRONO_SUR = -40;

	static final int ARENA_Z = 72;
	static final int ARENA_RADIO = 18;
	private static final int GRADAS = 6;
	private static final int ROTONDA = 36;

	static final int ARENAS_DE_DUELO = 4;
	static final int DUELO_RADIO = 17;
	private static final int DUELO_X = 20000;
	private static final int DUELO_SEPARACION = 192;
	private static final int CAMARA = DUELO_RADIO + 4;

	private static final BlockState ORO = Blocks.GOLD_BLOCK.defaultBlockState();
	private static final BlockState ORO_BRUTO = Blocks.RAW_GOLD_BLOCK.defaultBlockState();
	private static final BlockState LUZ = Blocks.OCHRE_FROGLIGHT.defaultBlockState();
	private static final BlockState MARMOL = Blocks.SMOOTH_QUARTZ.defaultBlockState();
	private static final BlockState LADRILLO = Blocks.QUARTZ_BRICKS.defaultBlockState();
	private static final BlockState PILAR = Blocks.QUARTZ_PILLAR.defaultBlockState();
	private static final BlockState ALFOMBRA = Blocks.WOOL.red().defaultBlockState();
	private static final BlockState LAPISLAZULI = Blocks.LAPIS_BLOCK.defaultBlockState();
	private static final BlockState ARENA = Blocks.SAND.defaultBlockState();
	private static final BlockState CADENA = Blocks.IRON_CHAIN.defaultBlockState();
	private static final BlockState FAROL = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
	private static final BlockState MESA = Blocks.QUARTZ_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
	private static final BlockState VIDRIO_ROJO = Blocks.STAINED_GLASS.red().defaultBlockState();
	private static final BlockState VIDRIO_AMARILLO = Blocks.STAINED_GLASS.yellow().defaultBlockState();
	private static final BlockState VIDRIO_NARANJO = Blocks.STAINED_GLASS.orange().defaultBlockState();

	private Salon() {
	}

	static int centroDeDueloX(int arena) {
		return DUELO_X + DUELO_SEPARACION * arena;
	}

	static boolean esPlato(int x, int z) {
		return lejosDeNave(x) == 9 && hayMesa(x, z) && Math.floorMod(z, 5) == 2;
	}

	/** El bloque de esa posición, o null si es aire. */
	static @Nullable BlockState bloque(int x, int y, int z) {
		int h = y - SUELO;
		if (x > DUELO_X - CAMARA - 1) {
			int arena = Math.floorDiv(x - DUELO_X + DUELO_SEPARACION / 2, DUELO_SEPARACION);
			if (arena < ARENAS_DE_DUELO) {
				int dx = x - centroDeDueloX(arena);
				double r = Math.hypot(dx, z);
				if (r <= CAMARA) {
					return camara(dx, h, z, r);
				}
			}
		}

		double r = Math.hypot(x, z - ARENA_Z);
		if (h <= 0) {
			return r < ROTONDA ? gradas(x, h, z, r) : h < -2 ? null : h < 0 ? ORO : piso(x, z);
		}

		BlockState columna = columna(x, h, z);
		if (columna != null) {
			return columna;
		}
		return r < ROTONDA ? cupula(x, h, z - ARENA_Z, r) : nave(x, h, z);
	}

	private static int nave(int x) {
		return Math.floorDiv(x + NAVES / 2, NAVES);
	}

	private static int lejosDeNave(int x) {
		return Math.abs(x - nave(x) * NAVES);
	}

	/** Distancia a la fila de columnas más cercana hacia el norte o el sur. */
	private static int lejosDeFila(int z) {
		int w = Math.floorMod(z, TRAMO);
		return Math.min(w, TRAMO - w);
	}

	/** Distancia al pasillo que cruza las naves cada cuatro tramos. */
	private static int lejosDeCruce(int z) {
		return Math.abs(Math.floorMod(z - 8 + 32, 64) - 32);
	}

	private static BlockState piso(int x, int z) {
		int lejos = lejosDeNave(x);
		int cruce = lejosDeCruce(z);
		if (lejos <= 2 || cruce <= 1) {
			return ALFOMBRA;
		}
		if (lejos == 3 || cruce == 2) {
			return ORO;
		}
		int suma = Math.floorMod(x + z, 8);
		int resta = Math.floorMod(x - z, 8);
		return suma == 0 || resta == 0 ? ORO : suma == 4 && resta == 4 ? LAPISLAZULI : MARMOL;
	}

	private static @Nullable BlockState columna(int x, int h, int z) {
		if (h > ALTO) {
			return null;
		}
		int centro = nave(x);
		int cx = centro * NAVES + (x >= centro * NAVES ? NAVE : -NAVE);
		int cz = Math.floorDiv(z + TRAMO / 2, TRAMO) * TRAMO;
		int a = Math.abs(x - cx);
		int b = Math.abs(z - cz);
		if (a > 2 || b > 2 || Math.hypot(cx, cz - ARENA_Z) < ROTONDA) {
			return null;
		}
		if (h <= 3 || h >= ALTO - 4) {
			return h == 3 || h == ALTO - 4 ? LUZ : ORO;
		}
		if (a + b == 4) {
			return null;
		}
		return h % 8 == 0 ? ORO : PILAR;
	}

	static int altoBoveda(int lejos) {
		double r = NAVE + 0.5;
		return ALTO + (int)Math.round(Math.sqrt(Math.max(0.0, r * r - lejos * lejos)));
	}

	private static @Nullable BlockState nave(int x, int h, int z) {
		int lejos = lejosDeNave(x);
		int fila = lejosDeFila(z);
		int alMedio = TRAMO / 2 - fila;

		if (lejos > NAVE) {
			if (h == ALTO) {
				// Un vitral redondo en el techo de cada tramo.
				double vitral = Math.hypot(NAVES / 2 - lejos, alMedio);
				return vitral < 1.5 ? LUZ : vitral < 3 ? VIDRIO_ROJO : vitral < 4.5 ? VIDRIO_AMARILLO : vitral < 5.5 ? LADRILLO
					: Math.floorMod(x + z, 4) == 0 ? LUZ : ORO;
			}
			return tesoro(x, h, z, lejos);
		}

		if (h >= ALTO) {
			int desde = lejos == NAVE ? ALTO : Math.min(altoBoveda(lejos + 1) + 1, altoBoveda(lejos));
			if (h >= desde && h <= altoBoveda(lejos)) {
				if (fila == 0) {
					return LADRILLO;
				}
				// Cada escudo es un rombo de oro bruto con una luz al centro.
				int rombo = Math.abs(Math.floorMod(z, 8) - 4) + Math.abs(lejos % 6 - 3);
				return rombo == 0 ? LUZ : rombo == 2 ? ORO_BRUTO : ORO;
			}
		} else if (lejos == NAVE) {
			int arco = 21 + (int)Math.round(7.0 * Math.sqrt(Math.max(0.0, 1.0 - alMedio * alMedio / 64.0)));
			return h < arco ? null : h == arco ? LADRILLO : ORO;
		}

		if (h >= 24) {
			return candelabro(x - nave(x) * NAVES, h - 26, Math.floorMod(z - 8 + 16, 32) - 16, 6, altoBoveda(0) - 26);
		}
		return h <= 2 ? mesa(x, h, z, lejos) : null;
	}

	/** Un aro de oro con velas y faroles, colgado de una cadena. */
	private static @Nullable BlockState candelabro(int x, int h, int z, int radio, int techo) {
		if (x == 0 && z == 0) {
			return h == -1 ? Blocks.DIAMOND_BLOCK.defaultBlockState() : h == 0 ? LUZ : h > 0 && h < techo ? CADENA : null;
		}
		double r = Math.hypot(x, z);
		boolean aro = Math.abs(r - radio) < 0.5;
		if (!aro && !((x == 0 || z == 0) && r < radio)) {
			return null;
		}
		if (h == 0) {
			return ORO;
		}
		return !aro ? null : h == 1 ? velas(4) : h == -1 && (x + z) % 2 == 0 ? FAROL : null;
	}

	static BlockState velas(int cuantas) {
		return Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, cuantas).setValue(CandleBlock.LIT, true);
	}

	private static boolean hayMesa(int x, int z) {
		boolean espacioDelTrono = nave(x) == 0 && z >= TRONO_NORTE - 2 && z <= TRONO_SUR;
		return !espacioDelTrono && lejosDeCruce(z) >= 6 && Math.hypot(x, z - ARENA_Z) > ROTONDA + 3;
	}

	/** Mesas largas a los dos lados de la alfombra, puestas para el banquete. */
	private static @Nullable BlockState mesa(int x, int h, int z, int lejos) {
		if (lejos < 7 || lejos > 11 || !hayMesa(x, z)) {
			return null;
		}
		boolean pata = Math.floorMod(z, 5) == 0;
		if (h == 2) {
			return lejos != 9 ? null : pata ? velas(3) : esPlato(x, z) ? Blocks.CAKE.defaultBlockState() : null;
		}
		boolean este = x > nave(x) * NAVES;
		if (lejos == 7 || lejos == 11) {
			return asiento(este == (lejos == 11) ? Direction.EAST : Direction.WEST);
		}
		return pata ? ORO : MESA;
	}

	/** El respaldo de una escalera queda hacia donde mira. */
	private static BlockState asiento(Direction respaldo) {
		return Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, respaldo);
	}

	/** Montones de oro con gemas, repartidos entre las naves. */
	private static @Nullable BlockState tesoro(int x, int h, int z, int lejos) {
		int pasillo = Math.floorDiv(x, NAVES);
		int tramo = Math.floorDiv(z, TRAMO);
		if (h > 5 || Math.floorMod(pasillo * 31 + tramo * 17 + pasillo * tramo * 7, 3) != 0 || lejosDeCruce(z) <= 6) {
			return null;
		}
		return monton(NAVES / 2 - lejos, h, TRAMO / 2 - lejosDeFila(z), 4, Math.floorMod(x * 73 + z * 151 + x * z * 31, 17));
	}

	static @Nullable BlockState monton(int x, int h, int z, int radio, int azar) {
		int alto = (int)Math.round((radio - Math.hypot(x, z)) * 1.1 + azar % 3 * 0.5 - 0.5);
		if (h < 1 || h > alto) {
			return null;
		}
		if (h == alto) {
			switch (azar) {
				case 3: return Blocks.EMERALD_BLOCK.defaultBlockState();
				case 8: return Blocks.DIAMOND_BLOCK.defaultBlockState();
				case 12: return Blocks.REDSTONE_BLOCK.defaultBlockState();
				default: break;
			}
		}
		return azar % 3 == 0 ? ORO_BRUTO : ORO;
	}

	/** La arena, hundida en el piso, con gradas de un bloque para bajar y mirar. */
	private static @Nullable BlockState gradas(int x, int h, int z, double r) {
		int hondo = (int)Math.max(0, Math.min(GRADAS, Math.ceil((ARENA_RADIO + 0.5 + GRADAS * 1.7 - r) / 1.7)));
		if (r <= ARENA_RADIO + 0.5) {
			hondo = GRADAS;
		}
		if (h > -hondo || h < -GRADAS - 2) {
			return null;
		}
		if (h < -hondo) {
			return ORO;
		}
		if (r <= ARENA_RADIO + 0.5) {
			return Math.abs(r - 6) < 0.5 || r > ARENA_RADIO - 0.5 ? ORO : ARENA;
		}
		if (hondo > 0) {
			return Math.min(Math.abs(x), Math.abs(z - ARENA_Z)) <= 2 ? ALFOMBRA : hondo % 2 == 0 ? ORO : MARMOL;
		}
		return piso(x, z);
	}

	private static int altoCupula(double r) {
		return 40 + (int)Math.round(24.0 * Math.sqrt(Math.max(0.0, 1.0 - r * r / ((ROTONDA - 1.5) * (ROTONDA - 1.5)))));
	}

	private static @Nullable BlockState cupula(int x, int h, int z, double r) {
		if (r >= ROTONDA - 2) {
			// El tambor que sostiene la cúpula, y cuatro pares de columnas propias.
			double pilar = Math.hypot(Math.abs(x) - 32, Math.abs(z) - 14);
			if (h < 22) {
				return pilar > 2.3 ? null : h <= 2 ? ORO : h == 3 ? LUZ : h % 8 == 0 ? ORO : PILAR;
			}
			return h > altoBoveda(0) + 1 ? null : h == 22 || h == 32 ? LADRILLO : h == 27 && Math.floorMod(x + z, 3) == 0 ? LUZ : ORO;
		}
		int techo = altoCupula(r);
		if (h <= techo && h >= Math.min(altoCupula(r + 1.5) + 1, techo)) {
			double angulo = Math.atan2(z, x) / Math.PI * 8;
			boolean nervio = Math.abs(angulo - Math.round(angulo)) * r < 1.6;
			return r < 3 ? VIDRIO_ROJO : r < 6 ? VIDRIO_NARANJO : r < 7 ? LADRILLO : nervio ? LADRILLO
				: Math.floorMod((int)r, 6) == 3 && Math.floorMod(x + z, 3) == 0 ? LUZ : Math.floorMod((int)r, 6) == 0 ? ORO_BRUTO : ORO;
		}
		return candelabro(x, h - 30, z, 11, altoCupula(0) - 30);
	}

	/** Un recinto cerrado para el duelo, lejos del resto del salón. */
	private static @Nullable BlockState camara(int x, int h, int z, double r) {
		if (h < -2) {
			return null;
		}
		if (h <= 0) {
			return h < 0 ? ORO : Math.abs(r - 12) < 0.5 ? Math.floorMod(x + z, 3) == 0 ? LUZ : ORO : r < 1.5 ? LUZ : Math.abs(r - 6) < 0.5 ? ORO : MARMOL;
		}
		if (r > DUELO_RADIO) {
			return h > altoBoveda(0) + 1 ? null : h <= 14 && h % 6 == 0 ? LADRILLO : h == 9 && Math.floorMod(x + z, 4) == 0 ? LUZ : ORO;
		}
		if (Math.abs(x) == 10 && Math.abs(z) == 10 && h <= 5) {
			return h == 5 ? LUZ : PILAR;
		}
		int techo = 14 + (int)Math.round(12.0 * Math.sqrt(Math.max(0.0, 1.0 - r * r / (17.5 * 17.5))));
		if (h >= techo && h <= techo + 4) {
			return r < 2 ? LUZ : Math.floorMod((int)r, 5) == 0 ? LADRILLO : ORO;
		}
		return candelabro(x, h - 17, z, 6, 9);
	}

	static Block tapiz(int fila) {
		return fila % 2 == 0 ? Blocks.WALL_BANNER.red() : Blocks.WALL_BANNER.yellow();
	}
}
