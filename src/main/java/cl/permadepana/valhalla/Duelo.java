package cl.permadepana.valhalla;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Un muerto contra el guerrero de Odín, solos en una arena propia. */
final class Duelo {
	enum Resultado { EN_CURSO, VICTORIA, ANULADO }

	private static final int TICKS_DE_PREPARACION = 60;

	private final ServerPlayer jugador;
	private final int arena;
	private final ServerBossEvent barra = new ServerBossEvent(
		UUID.randomUUID(), Component.literal("Guerrero de Odín"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10
	);
	private int preparacion = TICKS_DE_PREPARACION;
	private @Nullable GuerreroDeOdin guerrero;

	Duelo(ServerPlayer jugador, int arena) {
		this.jugador = jugador;
		this.arena = arena;
		this.barra.addPlayer(jugador);
	}

	ServerPlayer jugador() {
		return this.jugador;
	}

	int arena() {
		return this.arena;
	}

	Resultado tick() {
		if (this.guerrero == null) {
			if (--this.preparacion <= 0) {
				this.aparecer();
			}
			return Resultado.EN_CURSO;
		}
		if (this.guerrero.isDeadOrDying()) {
			return Resultado.VICTORIA;
		}
		if (this.guerrero.isRemoved()) {
			return Resultado.ANULADO;
		}
		this.barra.setProgress(this.guerrero.getHealth() / this.guerrero.getMaxHealth());
		return Resultado.EN_CURSO;
	}

	private void aparecer() {
		ServerLevel level = Valhalla.nivel(this.jugador.level().getServer());
		Vec3 lugar = Construccion.centroDeDuelo(this.arena).add(0.0, 0.0, -9.0);
		this.guerrero = new GuerreroDeOdin(GuerreroDeOdin.TIPO, level);
		this.guerrero.snapTo(lugar.x, lugar.y, lugar.z, 0.0F, 0.0F);
		this.guerrero.armar();
		this.guerrero.setTarget(this.jugador);
		level.addFreshEntity(this.guerrero);
		level.playSound(null, lugar.x, lugar.y, lugar.z, SoundEvents.RAID_HORN, SoundSource.HOSTILE, 16.0F, 1.0F);
	}

	void cerrar() {
		this.barra.removeAllPlayers();
		if (this.guerrero != null && !this.guerrero.isDeadOrDying()) {
			this.guerrero.discard();
		}
	}
}
