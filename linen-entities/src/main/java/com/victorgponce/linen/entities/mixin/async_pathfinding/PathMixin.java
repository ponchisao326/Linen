package com.victorgponce.linen.entities.mixin.async_pathfinding;

import com.victorgponce.linen.entities.LinenDeferredPath;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Petal patch Async Pathfinding in Path
@Mixin(Path.class)
abstract class PathMixin {

    @Inject(method = "sameAs(Lnet/minecraft/world/level/pathfinder/Path;)Z", at = @At("HEAD"))
    private void linen$materializeComparedPath(Path other, CallbackInfoReturnable<Boolean> callback) {
        if (other instanceof LinenDeferredPath deferred) {
            deferred.materialize();
        }
    }
}
