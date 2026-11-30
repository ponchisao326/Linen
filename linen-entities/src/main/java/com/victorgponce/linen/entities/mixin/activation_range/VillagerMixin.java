package com.victorgponce.linen.entities.mixin.activation_range;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.entities.InactiveTicks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 0990 Entity Activation Range 2.0 in Villager
@Mixin(Villager.class)
abstract class VillagerMixin {

    @WrapOperation(method = "customServerAiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/Brain;tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;)V"))
    private void linen$skipBrainWhileInactive(Brain<?> brain, ServerLevel level, LivingEntity entity, Operation<Void> original) {
        if (!InactiveTicks.inInactiveAiStep((Entity) (Object) this)) {
            original.call(brain, level, entity);
        }
    }

    @ModifyExpressionValue(method = "customServerAiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/npc/Villager;isNoAi()Z"))
    private boolean linen$skipRaidCheckWhileInactive(boolean noAi) {
        return noAi || InactiveTicks.inInactiveAiStep((Entity) (Object) this);
    }

    @Inject(method = "customServerAiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/npc/AbstractVillager;customServerAiStep()V"), cancellable = true)
    private void linen$stopBeforeMobAiWhileInactive(CallbackInfo callback) {
        if (InactiveTicks.inInactiveAiStep((Entity) (Object) this)) {
            callback.cancel();
        }
    }
}
