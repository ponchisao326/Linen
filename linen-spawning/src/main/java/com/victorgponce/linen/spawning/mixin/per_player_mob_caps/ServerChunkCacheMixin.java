package com.victorgponce.linen.spawning.mixin.per_player_mob_caps;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.spawning.PerPlayerMobCaps;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LocalMobCapCalculator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0991 Optional per player mob spawns in ServerChunkCache
@Mixin(ServerChunkCache.class)
abstract class ServerChunkCacheMixin {

    @Shadow
    @Final
    ServerLevel level;

    @WrapOperation(method = "tickChunks", at = @At(value = "NEW", target = "(Lnet/minecraft/server/level/ChunkMap;)Lnet/minecraft/world/level/LocalMobCapCalculator;"))
    private LocalMobCapCalculator linen$perPlayerMobCaps(ChunkMap chunkMap, Operation<LocalMobCapCalculator> original) {
        return PerPlayerMobCaps.create(chunkMap, this.level);
    }
}
