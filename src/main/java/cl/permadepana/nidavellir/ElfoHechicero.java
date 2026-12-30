package cl.permadepana.nidavellir;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Ataca a distancia lanzando orbes oscuros con su bastón. */
public class ElfoHechicero extends ElfoOscuro implements RangedAttackMob {
	public ElfoHechicero(EntityType<? extends ElfoHechicero> tipo, Level mundo) {
		super(tipo, mundo);
	}

	public static AttributeSupplier.Builder atributos() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 20.0)
			.add(Attributes.MOVEMENT_SPEED, 0.27)
			.add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 50, 14.0F));
	}

	@Override
	public void performRangedAttack(LivingEntity objetivo, float fuerza) {
		Vec3 frente = Vec3.directionFromRotation(0.0F, this.yBodyRot);
		Vec3 derecha = new Vec3(-frente.z, 0.0, frente.x);
		Vec3 origen = this.position().add(0.0, 1.8, 0.0).add(frente.scale(0.6)).add(derecha.scale(0.4));
		Vec3 destino = new Vec3(objetivo.getX(), objetivo.getY(0.6), objetivo.getZ());
		this.level().addFreshEntity(new OrbeOscuro(this, origen, destino.subtract(origen)));
		this.swing(InteractionHand.MAIN_HAND, new SwingAnimation(SwingAnimationType.WHACK, 12));
		this.playSound(SoundEvents.ILLUSIONER_CAST_SPELL, 1.0F, 1.2F);
	}
}
