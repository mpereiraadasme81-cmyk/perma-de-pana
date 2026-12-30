package cl.permadepana.mixin;

import cl.permadepana.valhalla.Valhalla;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerGamePacketListenerImplMixin {
	/** En Hardcore el juego deja a los muertos como espectadores; en Valhalla siguen jugando. */
	@WrapOperation(
		method = "handleClientCommand",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;setGameMode(Lnet/minecraft/world/level/GameType;)Z")
	)
	private boolean perma$sinEspectador(ServerPlayer jugador, GameType modo, Operation<Boolean> original) {
		return !Valhalla.esMuerto(jugador) && original.call(jugador, modo);
	}
}
