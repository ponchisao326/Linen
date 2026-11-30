package com.victorgponce.linen.entities.mixin.async_pathfinding;

import net.minecraft.core.BlockPos;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.Target;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Map;

@Mixin(PathFinder.class)
public interface PathFinderAccessor {

    @Accessor("nodeEvaluator")
    NodeEvaluator linen$nodeEvaluator();

    @Accessor("maxVisitedNodes")
    int linen$maxVisitedNodes();

    @Invoker("findPath")
    Path linen$findPath(ProfilerFiller profiler, Node start, Map<Target, BlockPos> targets, float maxRange, int accuracy, float searchDepthMultiplier);
}
