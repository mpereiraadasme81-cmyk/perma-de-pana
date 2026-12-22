package cl.permadepana.mixin;

import cl.permadepana.eventos.Eventos;
import cl.permadepana.eventos.LimiteDeMobs;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerChunkCache.class)
abstract class ServerChunkCacheMixin {
	@Shadow
	@Final
	private ServerLevel level;

	@Inject(method = "tickChunks(Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("HEAD"))
	private void perma$subirLimite(ProfilerFiller profiler, CallbackInfo ci) {
		LimiteDeMobs.aumentar(Eventos.lunaDeSangreActiva(this.level));
	}

	@Inject(method = "tickChunks(Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("RETURN"))
	private void perma$restaurarLimite(ProfilerFiller profiler, CallbackInfo ci) {
		LimiteDeMobs.aumentar(false);
	}
}
