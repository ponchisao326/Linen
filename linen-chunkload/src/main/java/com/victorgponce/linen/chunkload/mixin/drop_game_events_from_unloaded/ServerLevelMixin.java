package com.victorgponce.linen.chunkload.mixin.drop_game_events_from_unloaded;

import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 0807 Prevent GameEvents being fired from unloaded chunks in ServerLevel
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {

    @Inject(method = "gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V", at = @At("HEAD"), cancellable = true)
    private void linen$dropEventFromUnloadedChunk(Holder<GameEvent> event, Vec3 emitterPos, GameEvent.Context emitter, CallbackInfo ci) {
        if (!ChunkLoadHelper.isChunkLoadedAt((ServerLevel) (Object) this, emitterPos)) {
            ci.cancel();
        }
    }
}
