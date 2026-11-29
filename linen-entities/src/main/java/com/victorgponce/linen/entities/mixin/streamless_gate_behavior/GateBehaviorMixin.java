package com.victorgponce.linen.entities.mixin.streamless_gate_behavior;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.victorgponce.linen.entities.GateBehaviors;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.GateBehavior;
import net.minecraft.world.entity.ai.behavior.ShufflingList;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Set;

// Paper patch 1003 Remove streams from hot code in GateBehavior
@Mixin(GateBehavior.class)
abstract class GateBehaviorMixin<E extends LivingEntity> {

    @Shadow
    @Final
    private Set<MemoryModuleType<?>> exitErasedMemories;

    @Shadow
    @Final
    private GateBehavior.OrderPolicy orderPolicy;

    @Shadow
    @Final
    private GateBehavior.RunningPolicy runningPolicy;

    @Shadow
    @Final
    private ShufflingList<BehaviorControl<? super E>> behaviors;

    @Shadow
    private Behavior.Status status;

    @Shadow
    private boolean hasRequiredMemories(E entity) {
        throw new AssertionError();
    }

    @WrapMethod(method = "tryStart")
    private boolean linen$tryStartWithoutStreams(ServerLevel level, E entity, long time, Operation<Boolean> original) {
        boolean firstOnly = this.runningPolicy == GateBehavior.RunningPolicy.RUN_ONE;
        if (!firstOnly && this.runningPolicy != GateBehavior.RunningPolicy.TRY_ALL) {
            return original.call(level, entity, time);
        }
        if (!this.hasRequiredMemories(entity)) {
            return false;
        }
        this.status = Behavior.Status.RUNNING;
        this.orderPolicy.apply(this.behaviors);
        GateBehaviors.start(this.behaviors, firstOnly, level, entity, time);
        return true;
    }

    @WrapMethod(method = "tickOrStop")
    private void linen$tickOrStopWithoutStreams(ServerLevel level, E entity, long time, Operation<Void> original) {
        GateBehaviors.tickRunning(this.behaviors, level, entity, time);
        if (!GateBehaviors.anyRunning(this.behaviors)) {
            ((GateBehavior<E>) (Object) this).doStop(level, entity, time);
        }
    }

    @WrapMethod(method = "doStop")
    private void linen$doStopWithoutStreams(ServerLevel level, E entity, long time, Operation<Void> original) {
        this.status = Behavior.Status.STOPPED;
        GateBehaviors.stopRunning(this.behaviors, level, entity, time);
        for (MemoryModuleType<?> memory : this.exitErasedMemories) {
            entity.getBrain().eraseMemory(memory);
        }
    }
}
