package com.victorgponce.linen.io.mixin.disable_advancement_saving;

import net.minecraft.server.PlayerAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Spigot patch 0069 Configurable Advancement Disabling in PlayerAdvancements
@Mixin(PlayerAdvancements.class)
abstract class PlayerAdvancementsMixin {

    @Inject(method = "save", at = @At("HEAD"), cancellable = true)
    private void linen$skipAdvancementFile(CallbackInfo ci) {
        ci.cancel();
    }
}
