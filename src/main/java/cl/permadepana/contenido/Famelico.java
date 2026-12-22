package cl.permadepana.contenido;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Zombi rápido que roba comida al golpear y la suelta al morir. */
public class Famelico extends Zombie {
	private static final int ROBO_MAXIMO = 3;

	private final List<ItemStack> robado = new ArrayList<>();

	public Famelico(EntityType<? extends Famelico> tipo, Level level) {
		super(tipo, level);
	}

	public static AttributeSupplier.Builder crearAtributos() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 16.0)
			.add(Attributes.MOVEMENT_SPEED, 0.32)
			.add(Attributes.ARMOR, 0.0);
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity objetivo) {
		boolean golpeo = super.doHurtTarget(level, objetivo);
		if (golpeo && objetivo instanceof ServerPlayer jugador && !jugador.hasInfiniteMaterials()) {
			this.robarComida(level, jugador);
		}
		return golpeo;
	}

	private void robarComida(ServerLevel level, ServerPlayer jugador) {
		Inventory inventario = jugador.getInventory();
		List<Integer> conComida = new ArrayList<>();
		for (int i = 0; i < inventario.getContainerSize(); i++) {
			if (inventario.getItem(i).has(DataComponents.FOOD)) {
				conComida.add(i);
			}
		}
		if (conComida.isEmpty()) {
			return;
		}

		int espacio = conComida.get(this.random.nextInt(conComida.size()));
		ItemStack comida = inventario.removeItem(espacio, 1 + this.random.nextInt(ROBO_MAXIMO));
		if (comida.isEmpty()) {
			return;
		}
		jugador.sendOverlayMessage(
			Component.literal("Un Famélico te robó ").append(comida.getHoverName()).append(" ×" + comida.getCount()).withStyle(ChatFormatting.RED)
		);
		level.playSound(null, this.blockPosition(), SoundEvents.PLAYER_BURP, this.getSoundSource(), 1.0F, 0.6F);
		this.robado.add(comida);
	}

	public List<ItemStack> robado() {
		return this.robado;
	}

	@Override
	protected void dropCustomDeathLoot(ServerLevel level, DamageSource fuente, boolean muertoPorJugador) {
		super.dropCustomDeathLoot(level, fuente, muertoPorJugador);
		this.robado.forEach(stack -> this.spawnAtLocation(level, stack));
		this.robado.clear();
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance dificultad, EntitySpawnReason motivo, @Nullable SpawnGroupData grupo) {
		// Siempre adulto y sin montura.
		return super.finalizeSpawn(level, dificultad, motivo, grupo == null ? new ZombieGroupData(false, false) : grupo);
	}

	@Override
	protected boolean convertsInWater() {
		return false;
	}

	@Override
	protected boolean convertsWhenFreezing() {
		return false;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput salida) {
		super.addAdditionalSaveData(salida);
		ValueOutput.TypedOutputList<ItemStack> lista = salida.list("Robado", ItemStack.CODEC);
		this.robado.forEach(lista::add);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput entrada) {
		super.readAdditionalSaveData(entrada);
		this.robado.clear();
		for (ItemStack stack : entrada.listOrEmpty("Robado", ItemStack.CODEC)) {
			this.robado.add(stack);
		}
	}
}
