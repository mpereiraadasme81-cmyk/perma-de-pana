package cl.permadepana.nidavellir;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Recorre las cavernas e intercambia minerales. Repone sus ofertas una vez por día de juego. */
public class EnanoMinero extends Enano {
	private static final int USOS_POR_DIA = 4;
	private static final int TICKS_PARA_REPONER = 24000;

	private int ticksSinReponer;

	public EnanoMinero(EntityType<? extends EnanoMinero> tipo, Level mundo) {
		super(tipo, mundo);
	}

	@Override
	protected void updateTrades(ServerLevel mundo) {
		this.ofrecer(Items.COAL, 16, Items.RAW_IRON, 4);
		this.ofrecer(Items.RAW_IRON, 8, Items.RAW_GOLD, 4);
		this.ofrecer(Items.RAW_GOLD, 12, Items.EMERALD, 2);
		this.ofrecer(Items.LAPIS_LAZULI, 12, Items.REDSTONE, 16);
		this.ofrecer(Items.EMERALD, 10, Items.DIAMOND, 1);
	}

	private void ofrecer(Item pide, int cuantos, Item entrega, int cantidad) {
		this.offers.add(new MerchantOffer(new ItemCost(pide, cuantos), new ItemStack(entrega, cantidad), USOS_POR_DIA, 0, 0.0F));
	}

	@Override
	protected void customServerAiStep(ServerLevel mundo) {
		super.customServerAiStep(mundo);
		if (++this.ticksSinReponer >= TICKS_PARA_REPONER && !this.isTrading()) {
			this.ticksSinReponer = 0;
			this.getOffers().forEach(MerchantOffer::resetUses);
		}
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput salida) {
		super.addAdditionalSaveData(salida);
		salida.putInt("ticks_sin_reponer", this.ticksSinReponer);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput entrada) {
		super.readAdditionalSaveData(entrada);
		this.ticksSinReponer = entrada.getIntOr("ticks_sin_reponer", 0);
	}
}
