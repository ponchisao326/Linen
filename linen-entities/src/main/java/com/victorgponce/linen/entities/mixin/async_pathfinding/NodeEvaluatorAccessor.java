package com.victorgponce.linen.entities.mixin.async_pathfinding;

import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(NodeEvaluator.class)
public interface NodeEvaluatorAccessor {

    @Accessor("currentContext")
    PathfindingContext linen$currentContext();
}
