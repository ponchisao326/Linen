package com.victorgponce.linen.misc.mixin.lazy_criterion_context;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0906 Lazily create LootContext for criterions in SimpleCriterionTrigger
@Mixin(SimpleCriterionTrigger.class)
abstract class SimpleCriterionTriggerMixin {

    @WrapOperation(method = "trigger", at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/critereon/EntityPredicate;createContext(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/level/storage/loot/LootContext;"))
    private LootContext linen$deferContext(ServerPlayer player, Entity entity, Operation<LootContext> original) {
        return null;
    }

    @WrapOperation(method = "trigger", at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/critereon/ContextAwarePredicate;matches(Lnet/minecraft/world/level/storage/loot/LootContext;)Z"))
    private boolean linen$createContextOnDemand(ContextAwarePredicate predicate, LootContext deferred, Operation<Boolean> original, @Local LocalRef<LootContext> context, @Local(argsOnly = true) ServerPlayer player) {
        if (context.get() == null) {
            context.set(EntityPredicate.createContext(player, player));
        }
        return original.call(predicate, context.get());
    }
}
