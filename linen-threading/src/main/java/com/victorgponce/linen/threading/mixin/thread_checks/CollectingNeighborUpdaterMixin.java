package com.victorgponce.linen.threading.mixin.thread_checks;

import com.victorgponce.linen.threading.ThreadCheck;
import com.victorgponce.linen.threading.ThreadChecks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.CollectingNeighborUpdater;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Folia patch 0003 Threaded Regions TickThread checks in CollectingNeighborUpdater
@Mixin(CollectingNeighborUpdater.class)
abstract class CollectingNeighborUpdaterMixin {

    @Shadow
    @Final
    private Level level;

    @Inject(method = "addAndRun(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/redstone/CollectingNeighborUpdater$NeighborUpdates;)V", at = @At("HEAD"))
    private void linen$checkNeighborUpdate(CallbackInfo ci) {
        ThreadChecks.check(this.level, ThreadCheck.NEIGHBOR_UPDATE);
    }
}
