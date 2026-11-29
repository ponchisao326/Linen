package com.victorgponce.linen.moonrise.mixin.chunk_level_events;

import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.victorgponce.linen.moonrise.ChunkLevelEvents;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = NewChunkHolder.class, remap = false)
abstract class NewChunkHolderMixin {

    @Shadow
    @Final
    public ServerLevel world;

    @Shadow
    private ChunkAccess currentChunk;

    @Shadow
    private FullChunkStatus currentFullChunkStatus;

    @WrapMethod(method = "updateCurrentState")
    private void linen$fireLevelTypeChange(FullChunkStatus to, Operation<Void> original) {
        FullChunkStatus previous = this.currentFullChunkStatus;
        original.call(to);
        ChunkLevelEvents.fire(this.world, this.currentChunk, previous, to);
    }
}
