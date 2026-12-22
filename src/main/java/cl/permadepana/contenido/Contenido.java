package cl.permadepana.contenido;

import cl.permadepana.PermaDePana;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.levelgen.Heightmap;

/** Mobs, ítems y efectos que no existen en Minecraft. */
public final class Contenido {
	private static final int DURACION_SACIEDAD = 10 * 60 * 20;

	public static final Holder<MobEffect> SACIEDAD = Registry.registerForHolder(
		BuiltInRegistries.MOB_EFFECT, PermaDePana.id("saciedad"), new EfectoSaciedad(MobEffectCategory.BENEFICIAL, 0xD9A441)
	);

	private static final ResourceKey<EntityType<?>> FAMELICO_ID = ResourceKey.create(Registries.ENTITY_TYPE, PermaDePana.id("famelico"));
	public static final EntityType<Famelico> FAMELICO = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		FAMELICO_ID,
		FabricEntityType.Builder.createMob(Famelico::new, MobCategory.MONSTER, mob -> mob
				.defaultAttributes(Famelico::crearAtributos)
				.spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules))
			.sized(0.6F, 1.95F)
			.eyeHeight(1.74F)
			.ridingOffset(-0.7F)
			.clientTrackingRange(8)
			.build(FAMELICO_ID)
	);

	public static final Item RACION = item("racion", Item::new, new Item.Properties().stacksTo(16).food(
		new FoodProperties.Builder().nutrition(8).saturationModifier(0.8F).alwaysEdible().build(),
		Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(SACIEDAD, DURACION_SACIEDAD))).build()
	));
	public static final Item HUEVO_FAMELICO = item("famelico_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(FAMELICO));

	private Contenido() {
	}

	private static Item item(String nombre, Function<Item.Properties, Item> fabrica, Item.Properties propiedades) {
		ResourceKey<Item> id = ResourceKey.create(Registries.ITEM, PermaDePana.id(nombre));
		return Registry.register(BuiltInRegistries.ITEM, id, fabrica.apply(propiedades.setId(id)));
	}

	public static void registrar() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(salida -> salida.accept(RACION));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(salida -> salida.accept(HUEVO_FAMELICO));
	}

	/** No hace nada por sí solo: Dificultad.ajustarHambre revisa si el jugador lo tiene. */
	private static class EfectoSaciedad extends MobEffect {
		EfectoSaciedad(MobEffectCategory categoria, int color) {
			super(categoria, color);
		}
	}
}
