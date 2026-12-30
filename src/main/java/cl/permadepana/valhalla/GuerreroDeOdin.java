package cl.permadepana.valhalla;

import cl.permadepana.PermaDePana;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** El jefe de Valhalla. Bajo la mitad de la vida se enfurece: corre más y golpea el suelo a su alrededor. */
public class GuerreroDeOdin extends Monster {
	private static final double VIDA = 120.0;
	private static final double VELOCIDAD = 0.29;
	private static final double VELOCIDAD_FURIOSO = 0.35;
	private static final int TICKS_ENTRE_GOLPES = 140;
	private static final int TICKS_DE_AVISO = 25;
	private static final double RADIO_DEL_GOLPE = 5.0;
	private static final float DANO_DEL_GOLPE = 8.0F;

	private static final ResourceKey<EntityType<?>> ID = ResourceKey.create(Registries.ENTITY_TYPE, PermaDePana.id("guerrero_de_odin"));
	public static final EntityType<GuerreroDeOdin> TIPO = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ID,
		FabricEntityType.Builder.createMob(GuerreroDeOdin::new, MobCategory.MONSTER, mob -> mob.defaultAttributes(GuerreroDeOdin::crearAtributos))
			.sized(0.6F, 1.95F)
			.eyeHeight(1.74F)
			.clientTrackingRange(8)
			.noLootTable()
			.build(ID)
	);

	private int proximoGolpe = TICKS_ENTRE_GOLPES / 2;
	private int aviso;

	public GuerreroDeOdin(EntityType<? extends GuerreroDeOdin> tipo, Level level) {
		super(tipo, level);
		this.xpReward = 0;
	}

	/** Obliga a que la clase se cargue y el tipo quede registrado al iniciar. */
	public static void registrar() {
	}

	private static AttributeSupplier.Builder crearAtributos() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, VIDA)
			.add(Attributes.ATTACK_DAMAGE, 7.0)
			.add(Attributes.ARMOR, 6.0)
			.add(Attributes.MOVEMENT_SPEED, VELOCIDAD)
			.add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
			.add(Attributes.FOLLOW_RANGE, 64.0)
			.add(Attributes.SCALE, 1.25);
	}

	void armar() {
		// El hacha suma su propio daño e inutiliza el escudo un momento al golpearlo.
		this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_AXE));
		this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
		this.setHealth(this.getMaxHealth());
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 32.0F));
		this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	public boolean furioso() {
		return this.getHealth() < this.getMaxHealth() / 2.0F;
	}

	/** Si está por golpear el suelo. */
	public boolean avisando() {
		return this.aviso > 0;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (!this.furioso()) {
			return;
		}

		AttributeInstance velocidad = this.getAttribute(Attributes.MOVEMENT_SPEED);
		if (velocidad != null) {
			velocidad.setBaseValue(this.aviso > 0 ? 0.0 : VELOCIDAD_FURIOSO);
		}

		if (this.aviso > 0) {
			level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.1, this.getZ(), 12, RADIO_DEL_GOLPE / 2, 0.05, RADIO_DEL_GOLPE / 2, 0.02);
			if (--this.aviso == 0) {
				this.golpearSuelo(level);
			}
			return;
		}

		LivingEntity objetivo = this.getTarget();
		if (--this.proximoGolpe <= 0 && objetivo != null && this.distanceTo(objetivo) < RADIO_DEL_GOLPE) {
			this.proximoGolpe = TICKS_ENTRE_GOLPES;
			this.aviso = TICKS_DE_AVISO;
			this.playSound(SoundEvents.RAVAGER_ROAR, 2.0F, 0.8F);
		}
	}

	/** Se esquiva alejándose o saltando justo cuando golpea. */
	private void golpearSuelo(ServerLevel level) {
		level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.3, this.getZ(), 15, RADIO_DEL_GOLPE / 2, 0.1, RADIO_DEL_GOLPE / 2, 0.0);
		this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.5F, 0.8F);
		DamageSource fuente = level.damageSources().mobAttack(this);
		for (ServerPlayer jugador : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(RADIO_DEL_GOLPE))) {
			if (jugador.onGround() && this.distanceTo(jugador) <= RADIO_DEL_GOLPE && jugador.hurtServer(level, fuente, DANO_DEL_GOLPE)) {
				jugador.knockback(1.2, this.getX() - jugador.getX(), this.getZ() - jugador.getZ(), fuente, DANO_DEL_GOLPE);
			}
		}
	}

	/** Pertenece a un duelo en curso, que no sobrevive a un reinicio. */
	@Override
	public boolean shouldBeSaved() {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distancia) {
		return false;
	}

	@Override
	protected void dropCustomDeathLoot(ServerLevel level, DamageSource fuente, boolean muertoPorJugador) {
	}
}
