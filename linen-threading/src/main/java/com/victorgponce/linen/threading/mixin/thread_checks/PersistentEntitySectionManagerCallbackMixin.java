package com.victorgponce.linen.threading.mixin.thread_checks;

import com.victorgponce.linen.threading.ThreadCheck;
import com.victorgponce.linen.threading.ThreadChecks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 0597 Improve and expand AsyncCatcher in PersistentEntitySectionManager Callback
@Mixin(targets = "net.minecraft.world.level.entity.PersistentEntitySectionManager$Callback")
abstract class PersistentEntitySectionManagerCallbackMixin {

    @Inject(method = "onRemove(Lnet/minecraft/world/entity/Entity$RemovalReason;)V", at = @At("HEAD"))
    private void linen$checkEntityRemove(CallbackInfo ci) {
        ThreadChecks.check(ThreadCheck.ENTITY_REMOVE);
    }
}
