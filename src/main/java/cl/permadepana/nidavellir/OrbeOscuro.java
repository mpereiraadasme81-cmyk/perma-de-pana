package cl.permadepana.nidavellir;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Proyectil mágico del elfo hechicero. No rompe bloques ni daña a otros elfos oscuros. */
public class OrbeOscuro extends AbstractHurtingProjectile {
	private static final float DANO = 5.0F;
	private static final int VIDA_EN_TICKS = 100;

	public OrbeOscuro(EntityType<? extends OrbeOscuro> tipo, Level mundo) {
		super(tipo, mundo);
	}

	public OrbeOscuro(ElfoHechicero lanzador, Vec3 origen, Vec3 direccion) {
		super(Nidavellir.ORBE_OSCURO, origen.x, origen.y, origen.z, direccion, lanzador.level());
		this.setOwner(lanzador);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			this.level().addParticle(ParticleTypes.WITCH, this.getX(), this.getY(0.5), this.getZ(), 0.0, 0.0, 0.0);
		} else if (this.tickCount > VIDA_EN_TICKS) {
			this.discard();
		}
	}

	@Override
	protected boolean canHitEntity(Entity entidad) {
		return super.canHitEntity(entidad) && !(entidad instanceof ElfoOscuro);
	}

	@Override
	protected void onHitEntity(EntityHitResult golpe) {
		super.onHitEntity(golpe);
		if (this.level() instanceof ServerLevel mundo) {
			DamageSource fuente = this.damageSources().mobProjectile(this, this.getOwner() instanceof LivingEntity vivo ? vivo : null);
			golpe.getEntity().hurtServer(mundo, fuente, DANO);
		}
	}

	@Override
	protected void onHit(HitResult golpe) {
		super.onHit(golpe);
		if (this.level() instanceof ServerLevel mundo) {
			mundo.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY(), this.getZ(), 12, 0.2, 0.2, 0.2, 0.0);
			this.discard();
		}
	}

	@Override
	protected float getInertia() {
		return 0.89F;
	}

	@Override
	protected boolean shouldBurn() {
		return false;
	}

	@Override
	protected @Nullable ParticleOptions getTrailParticle() {
		return null;
	}
}
