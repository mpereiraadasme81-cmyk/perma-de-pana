package cl.permadepana.nidavellir;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SmithingMenu;

/** La mesa de herrería del enano herrero: la única donde se puede mejorar equipo a netherita. */
public class ForjaEnana extends SmithingMenu {
	private final EnanoHerrero herrero;

	public ForjaEnana(int id, Inventory inventario, EnanoHerrero herrero) {
		super(id, inventario, ContainerLevelAccess.create(herrero.level(), herrero.blockPosition()));
		this.herrero = herrero;
	}

	@Override
	public boolean stillValid(Player jugador) {
		return this.herrero.stillValid(jugador);
	}

	@Override
	public void removed(Player jugador) {
		super.removed(jugador);
		this.herrero.setTradingPlayer(null);
	}
}
