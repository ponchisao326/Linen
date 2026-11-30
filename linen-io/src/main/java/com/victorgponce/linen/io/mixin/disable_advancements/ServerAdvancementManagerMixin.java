package com.victorgponce.linen.io.mixin.disable_advancements;

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.io.AdvancementFilter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerAdvancementManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.function.BiConsumer;

// Spigot patch 0069 Configurable Advancement Disabling in ServerAdvancementManager
@Mixin(ServerAdvancementManager.class)
abstract class ServerAdvancementManagerMixin {

    @WrapOperation(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At(value = "INVOKE", target = "Ljava/util/Map;forEach(Ljava/util/function/BiConsumer;)V"))
    private void linen$skipDisabledAdvancements(Map<ResourceLocation, JsonElement> advancements, BiConsumer<ResourceLocation, JsonElement> parse, Operation<Void> original) {
        original.call(advancements, AdvancementFilter.skippingDisabled(parse));
    }
}
