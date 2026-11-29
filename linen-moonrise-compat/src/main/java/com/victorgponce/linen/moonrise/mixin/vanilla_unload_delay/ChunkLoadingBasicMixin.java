package com.victorgponce.linen.moonrise.mixin.vanilla_unload_delay;

import com.victorgponce.linen.moonrise.UnloadDelayDefaults;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "ca.spottedleaf.moonrise.common.config.moonrise.MoonriseConfig$ChunkLoading$Basic", remap = false)
abstract class ChunkLoadingBasicMixin {

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lca/spottedleaf/moonrise/libs/ca/spottedleaf/yamlconfig/type/Duration;parse(Ljava/lang/String;)Lca/spottedleaf/moonrise/libs/ca/spottedleaf/yamlconfig/type/Duration;"))
    private String linen$useVanillaUnloadDelay(String configuredDefault) {
        return UnloadDelayDefaults.vanillaFor(configuredDefault);
    }
}
