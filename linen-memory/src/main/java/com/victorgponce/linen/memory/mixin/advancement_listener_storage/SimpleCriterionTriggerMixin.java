package com.victorgponce.linen.memory.mixin.advancement_listener_storage;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.memory.CriterionListenerHolder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.PlayerAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

// Paper patch 0388 Fix AdvancementDataPlayer leak due from quitting early in SimpleCriterionTrigger
@Mixin(SimpleCriterionTrigger.class)
abstract class SimpleCriterionTriggerMixin<T extends SimpleCriterionTrigger.SimpleInstance> {

    @WrapMethod(method = "addPlayerListener")
    private void linen$addToPlayer(PlayerAdvancements advancements, CriterionTrigger.Listener<T> listener, Operation<Void> original) {
        CriterionListenerHolder.of(advancements).add(this.linen$self(), listener);
    }

    @WrapMethod(method = "removePlayerListener")
    private void linen$removeFromPlayer(PlayerAdvancements advancements, CriterionTrigger.Listener<T> listener, Operation<Void> original) {
        CriterionListenerHolder.of(advancements).remove(this.linen$self(), listener);
    }

    @WrapMethod(method = "removePlayerListeners")
    private void linen$removeAllFromPlayer(PlayerAdvancements advancements, Operation<Void> original) {
        CriterionListenerHolder.of(advancements).removeAll(this.linen$self());
    }

    @WrapOperation(method = "trigger", at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object linen$playerListeners(Map<?, ?> players, Object advancements, Operation<Object> original) {
        return CriterionListenerHolder.of((PlayerAdvancements) advancements).get(this.linen$self());
    }

    @Unique
    private SimpleCriterionTrigger<?> linen$self() {
        return (SimpleCriterionTrigger<?>) (Object) this;
    }
}
