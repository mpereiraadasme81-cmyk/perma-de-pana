package cl.permadepana.nidavellir;

import cl.permadepana.PermaDePana;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/** Los habitantes de Nidavellir: enanos (pacíficos) y elfos oscuros (hostiles). */
public final class Nidavellir {
	public static final EntityType<EnanoHerrero> ENANO_HERRERO = tipo("enano_herrero",
		EntityType.Builder.of(EnanoHerrero::new, MobCategory.CREATURE).sized(0.8F, 1.6F).eyeHeight(1.25F).clientTrackingRange(10));
	public static final EntityType<EnanoMinero> ENANO_MINERO = tipo("enano_minero",
		EntityType.Builder.of(EnanoMinero::new, MobCategory.CREATURE).sized(0.8F, 1.7F).eyeHeight(1.25F).clientTrackingRange(10));
	public static final EntityType<ElfoGuerrero> ELFO_GUERRERO = tipo("elfo_guerrero",
		EntityType.Builder.of(ElfoGuerrero::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.7F).clientTrackingRange(8).notInPeaceful());
	public static final EntityType<ElfoHechicero> ELFO_HECHICERO = tipo("elfo_hechicero",
		EntityType.Builder.of(ElfoHechicero::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.7F).clientTrackingRange(8).notInPeaceful());
	public static final EntityType<OrbeOscuro> ORBE_OSCURO = tipo("orbe_oscuro",
		EntityType.Builder.<OrbeOscuro>of(OrbeOscuro::new, MobCategory.MISC).noLootTable().sized(0.35F, 0.35F).clientTrackingRange(4).updateInterval(10));

	public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, PermaDePana.id("nidavellir"));
	public static final StructurePieceType SALON_PIEZA = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, PermaDePana.id("salon_enano"),
		(StructurePieceType.ContextlessType)SalonEnanoPieza::new);
	public static final StructureType<SalonEnano> SALON = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, PermaDePana.id("salon_enano"),
		() -> SalonEnano.CODEC);

	public static final StructurePieceType PUEBLO_PIEZA = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, PermaDePana.id("pueblo_enano"),
		(StructurePieceType.ContextlessType)PuebloEnanoPieza::new);
	public static final StructurePieceType CAMINO_PIEZA = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, PermaDePana.id("camino_enano"),
		(StructurePieceType.ContextlessType)CaminoEnanoPieza::new);
	public static final StructureType<PuebloEnano> PUEBLO = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, PermaDePana.id("pueblo_enano"),
		() -> PuebloEnano.CODEC);

	private Nidavellir() {
	}

	private static <T extends Entity> EntityType<T> tipo(String nombre, EntityType.Builder<T> constructor) {
		ResourceKey<EntityType<?>> clave = ResourceKey.create(Registries.ENTITY_TYPE, PermaDePana.id(nombre));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, clave, constructor.build(clave));
	}

	private static Item huevo(String nombre, EntityType<?> tipo) {
		ResourceKey<Item> clave = ResourceKey.create(Registries.ITEM, PermaDePana.id(nombre + "_spawn_egg"));
		return Registry.register(BuiltInRegistries.ITEM, clave, new SpawnEggItem(new Item.Properties().spawns(tipo).setId(clave)));
	}

	public static void registrar() {
		FabricDefaultAttributeRegistry.register(ENANO_HERRERO, Enano.atributos());
		FabricDefaultAttributeRegistry.register(ENANO_MINERO, Enano.atributos());
		FabricDefaultAttributeRegistry.register(ELFO_GUERRERO, ElfoGuerrero.atributos());
		FabricDefaultAttributeRegistry.register(ELFO_HECHICERO, ElfoHechicero.atributos());

		SpawnPlacements.register(ENANO_HERRERO, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ENANO_MINERO, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ELFO_GUERRERO, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
		SpawnPlacements.register(ELFO_HECHICERO, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
		PortalNidavellir.registrar();
		Registry.register(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, PermaDePana.id("fuera_del_pueblo"), FueraDelPueblo.CODEC);

		Item[] huevos = {
			huevo("enano_herrero", ENANO_HERRERO), huevo("enano_minero", ENANO_MINERO),
			huevo("elfo_guerrero", ELFO_GUERRERO), huevo("elfo_hechicero", ELFO_HECHICERO)
		};
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(salida -> {
			for (Item huevo : huevos) {
				salida.accept(huevo);
			}
		});
	}
}
