package cl.permadepana.practica;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;

/** Lo que el mod recuerda de cada jugador mientras practica. */
final class Estado {
	private static final Map<UUID, Estado> ESTADOS = new HashMap<>();

	static Estado de(UUID id) {
		return ESTADOS.computeIfAbsent(id, k -> new Estado());
	}

	// Preferencias
	boolean hud = true;
	boolean registro = false;

	// Movimiento
	boolean tienePos;
	double x, y, z;
	double velocidad;
	int altura;
	int ticksAire;
	int alturaMaxVuelo;
	int ticksAireUltimo;
	int alturaMaxUltimo;
	boolean planeando;

	// Swaps: slot al final del tick anterior y cuándo cambió por última vez
	int slotFinTick = -1;
	long tickCambio = -1000;
	Component itemAntesDelCambio = Component.empty();

	// Último golpe
	long tickGolpe = -1000;
	Component arma = Component.empty();
	Component armaAnterior = Component.empty();
	int ticksDesdeSwap = -1; // 0 = mismo tick
	int carga;
	double velocidadGolpe;
	int caidaGolpe;
	boolean golpeEnElytra;
	float danio = -1;
	boolean bloqueado;
	float vidaObjetivo;
	int totemsObjetivo;

	// Entrenador de elytra
	boolean elytraActivo;
	long elytraInicio;
	int elytraGolpes;
	float elytraDanioTotal;
	float elytraDanioMax;
	double elytraVelMax;
}
