package cl.permadepana.nidavellir;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Enano pacífico. Si lo golpean, él y los enanos cercanos se defienden durante un rato. */
public abstract class Enano extends AbstractVillager implements NeutralMob {
	private static final double RADIO_DE_AYUDA = 16.0;
	private static final int TICKS_DE_ENOJO = 20 * 30;

	private long finDelEnojo = NO_ANGER_END_TIME;
	private @Nullable EntityReference<LivingEntity> enojadoCon;

	protected Enano(EntityType<? extends Enano> tipo, Level mundo) {
		super(tipo, mundo);
		this.getNavigation().setCanOpenDoors(true);
	}

	public static AttributeSupplier.Builder atributos() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 30.0)
			.add(Attributes.MOVEMENT_SPEED, 0.3)
			.add(Attributes.ATTACK_DAMAGE, 5.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
			.add(Attributes.FOLLOW_RANGE, 20.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
		this.goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(3, new OpenDoorGoal(this, true));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.6));
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new DefensaGoal(this));
	}

	@Override
	protected void customServerAiStep(ServerLevel mundo) {
		this.updatePersistentAnger(mundo, false);
		super.customServerAiStep(mundo);
	}

	@Override
	public void setTarget(@Nullable LivingEntity objetivo) {
		super.setTarget(objetivo);
		if (objetivo != null && this.getTradingPlayer() instanceof ServerPlayer jugador) {
			jugador.closeContainer();
			this.stopTrading();
		}
	}

	@Override
	public boolean removeWhenFarAway(double distancia) {
		return false;
	}

	@Override
	public boolean showProgressBar() {
		return false;
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel mundo, AgeableMob pareja) {
		return null;
	}

	@Override
	public InteractionResult mobInteract(Player jugador, InteractionHand mano) {
		if (!this.isAlive() || this.isTrading() || this.isAggressive()) {
			return super.mobInteract(jugador, mano);
		}
		if (this.level() instanceof ServerLevel mundo) {
			if (this.isAngryAt(jugador, mundo)) {
				return InteractionResult.CONSUME;
			}
			this.atender(jugador, jugador.getItemInHand(mano));
		}
		return InteractionResult.SUCCESS_SERVER;
	}

	/** Abre lo que este enano ofrece al jugador. */
	protected void atender(Player jugador, ItemStack enMano) {
		this.setTradingPlayer(jugador);
		this.openTradingScreen(jugador, this.getDisplayName(), 1);
	}

	@Override
	protected void rewardTradeXp(MerchantOffer oferta) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput salida) {
		super.addAdditionalSaveData(salida);
		this.addPersistentAngerSaveData(salida);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput entrada) {
		super.readAdditionalSaveData(entrada);
		this.readPersistentAngerSaveData(this.level(), entrada);
	}

	@Override
	public void startPersistentAngerTimer() {
		this.setTimeToRemainAngry(TICKS_DE_ENOJO);
	}

	@Override
	public long getPersistentAngerEndTime() {
		return this.finDelEnojo;
	}

	@Override
	public void setPersistentAngerEndTime(long fin) {
		this.finDelEnojo = fin;
	}

	@Override
	public @Nullable EntityReference<LivingEntity> getPersistentAngerTarget() {
		return this.enojadoCon;
	}

	@Override
	public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> objetivo) {
		this.enojadoCon = objetivo;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 0.7F;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.isTrading() ? SoundEvents.WANDERING_TRADER_TRADE : SoundEvents.WANDERING_TRADER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource fuente) {
		return SoundEvents.WANDERING_TRADER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.WANDERING_TRADER_DEATH;
	}

	/** Como HurtByTargetGoal, pero avisa a los enanos de todos los oficios. */
	private static class DefensaGoal extends HurtByTargetGoal {
		DefensaGoal(Enano enano) {
			super(enano, Enano.class);
			this.setAlertOthers();
		}

		@Override
		protected void alertOthers() {
			LivingEntity agresor = this.mob.getLastHurtByMob();
			for (Enano otro : this.mob.level().getEntitiesOfClass(Enano.class, this.mob.getBoundingBox().inflate(RADIO_DE_AYUDA, 8.0, RADIO_DE_AYUDA))) {
				if (otro != this.mob && otro.getTarget() == null) {
					this.alertOther(otro, agresor);
				}
			}
		}
	}
}
