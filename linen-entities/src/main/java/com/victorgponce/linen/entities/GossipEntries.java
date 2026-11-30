package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.Linen;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import net.minecraft.world.entity.ai.gossip.GossipType;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;
import java.util.UUID;

public final class GossipEntries {

    private static final MethodType FACTORY = MethodType.methodType(Object.class, UUID.class, GossipType.class, int.class);
    private static final MethodHandle CONSTRUCTOR = constructor();

    private GossipEntries() {
    }

    public static boolean available() {
        return CONSTRUCTOR != null;
    }

    public static Object create(UUID target, GossipType type, int value) {
        try {
            return CONSTRUCTOR.invokeExact(target, type, value);
        } catch (Throwable failure) {
            throw new IllegalStateException("Linen could not create a gossip entry", failure);
        }
    }

    private static MethodHandle constructor() {
        for (Class<?> nested : GossipContainer.class.getDeclaredClasses()) {
            if (!nested.isRecord()) {
                continue;
            }
            try {
                Constructor<?> constructor = nested.getDeclaredConstructor(UUID.class, GossipType.class, int.class);
                constructor.setAccessible(true);
                return MethodHandles.lookup().unreflectConstructor(constructor).asType(FACTORY);
            } catch (ReflectiveOperationException | RuntimeException unavailable) {
                Linen.LOGGER.warn("Linen streamless gossips keep the vanilla streams because the gossip entry constructor is not reachable", unavailable);
                return null;
            }
        }
        Linen.LOGGER.warn("Linen streamless gossips keep the vanilla streams because GossipContainer has no gossip entry record");
        return null;
    }
}
