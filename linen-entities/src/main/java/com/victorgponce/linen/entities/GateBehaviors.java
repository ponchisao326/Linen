package com.victorgponce.linen.entities;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;

// Paper patch 1003 Remove streams from hot code
public final class GateBehaviors {

    private GateBehaviors() {
    }

    public static <E extends LivingEntity> void start(Iterable<BehaviorControl<? super E>> behaviors, boolean firstOnly, ServerLevel level, E entity, long time) {
        for (BehaviorControl<? super E> behavior : behaviors) {
            if (behavior.getStatus() == Behavior.Status.STOPPED && behavior.tryStart(level, entity, time) && firstOnly) {
                return;
            }
        }
    }

    public static <E extends LivingEntity> void tickRunning(Iterable<BehaviorControl<? super E>> behaviors, ServerLevel level, E entity, long time) {
        for (BehaviorControl<? super E> behavior : behaviors) {
            if (behavior.getStatus() == Behavior.Status.RUNNING) {
                behavior.tickOrStop(level, entity, time);
            }
        }
    }

    public static <E extends LivingEntity> void stopRunning(Iterable<BehaviorControl<? super E>> behaviors, ServerLevel level, E entity, long time) {
        for (BehaviorControl<? super E> behavior : behaviors) {
            if (behavior.getStatus() == Behavior.Status.RUNNING) {
                behavior.doStop(level, entity, time);
            }
        }
    }

    public static <E extends LivingEntity> boolean anyRunning(Iterable<BehaviorControl<? super E>> behaviors) {
        for (BehaviorControl<? super E> behavior : behaviors) {
            if (behavior.getStatus() == Behavior.Status.RUNNING) {
                return true;
            }
        }
        return false;
    }
}
