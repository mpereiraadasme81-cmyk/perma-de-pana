package cl.permadepana.nidavellir;

import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;

/**
 * El único que trabaja la netherita: funde lingotes y mejora equipo de diamante. Los jugadores no pueden hacerlo por su cuenta.
 * También forjará los ítems nuevos cuando estén definidos.
 */
public class EnanoHerrero extends Enano {
	public EnanoHerrero(EntityType<? extends EnanoHerrero> tipo, Level mundo) {
		super(tipo, mundo);
	}

	@Override
	protected void updateTrades(ServerLevel mundo) {
		// Mismo costo que tenía la receta original.
		this.offers.add(new MerchantOffer(new ItemCost(Items.NETHERITE_SCRAP, 4), Optional.of(new ItemCost(Items.GOLD_INGOT, 4)),
			new ItemStack(Items.NETHERITE_INGOT), Integer.MAX_VALUE, 0, 0.0F));
	}

	/** Con equipo o la plantilla en la mano abre la forja; si no, ofrece fundir lingotes. */
	@Override
	protected void atender(Player jugador, ItemStack enMano) {
		if (enMano.is(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)
			|| this.level().recipeAccess().propertySet(RecipePropertySet.SMITHING_BASE).test(enMano)) {
			this.setTradingPlayer(jugador);
			jugador.openMenu(new SimpleMenuProvider((id, inventario, quien) -> new ForjaEnana(id, inventario, this), this.getDisplayName()));
		} else {
			super.atender(jugador, enMano);
		}
	}
}
