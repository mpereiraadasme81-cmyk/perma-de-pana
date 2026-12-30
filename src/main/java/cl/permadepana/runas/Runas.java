package cl.permadepana.runas;

import cl.permadepana.PermaDePana;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jspecify.annotations.Nullable;

/** Registro y efectos de las runas. */
public final class Runas {
	public static final TagKey<Item> ARMAS = TagKey.create(Registries.ITEM, PermaDePana.id("armas"));
	public static final DataComponentType<Runa> COMPONENTE = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, PermaDePana.id("runa"),
		DataComponentType.<Runa>builder().persistent(Runa.CODEC).networkSynchronized(Runa.STREAM_CODEC).build());
	public static final Item FEHU = piedra("runa_fehu", Runa.FEHU);

	private Runas() {
	}

	private static Item piedra(String nombre, Runa runa) {
		ResourceKey<Item> clave = ResourceKey.create(Registries.ITEM, PermaDePana.id(nombre));
		return Registry.register(BuiltInRegistries.ITEM, clave, new Item(new Item.Properties().component(COMPONENTE, runa).setId(clave)));
	}

	public static void registrar() {
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, PermaDePana.id("grabar_runa"), GrabarRuna.SERIALIZER);
		ItemComponentTooltipProviderRegistry.addAfter(DataComponents.ENCHANTMENTS, COMPONENTE);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(salida -> salida.accept(FEHU));
	}

	/** Niveles de botín que suma la runa del arma que dio el golpe final. */
	public static int botin(@Nullable DamageSource golpe, @Nullable Entity atacante) {
		// Flechas y tridentes recuerdan su arma, aunque el jugador ya tenga otra cosa en la mano.
		ItemStack arma = golpe != null ? golpe.getWeaponItem() : null;
		if (arma == null && atacante instanceof LivingEntity vivo) {
			arma = vivo.getMainHandItem();
		}
		Runa runa = arma != null && arma.is(ARMAS) ? arma.get(COMPONENTE) : null;
		return runa != null ? runa.botin() : 0;
	}

	/** Nivel del encantamiento para una tabla de botín, con la runa sumada si el encantamiento es Botín. */
	public static int sumarBotin(int nivel, Holder<Enchantment> encantamiento, LootContext contexto) {
		if (!encantamiento.is(Enchantments.LOOTING)) {
			return nivel;
		}
		return nivel + botin(contexto.getOptional(LootContextParams.DAMAGE_SOURCE), contexto.getOptional(LootContextParams.ATTACKING_ENTITY));
	}
}
