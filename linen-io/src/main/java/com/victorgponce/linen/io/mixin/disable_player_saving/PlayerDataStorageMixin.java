package com.victorgponce.linen.io.mixin.disable_player_saving;

import net.minecraft.world.level.storage.PlayerDataStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Spigot patch 0073 Allow Disabling Player Data Saving in PlayerDataStorage
@Mixin(PlayerDataStorage.class)
abstract class PlayerDataStorageMixin {

    @Inject(method = "save", at = @At("HEAD"), cancellable = true)
    private void linen$skipPlayerFile(CallbackInfo ci) {
        ci.cancel();
    }
}
