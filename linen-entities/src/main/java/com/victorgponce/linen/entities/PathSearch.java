package com.victorgponce.linen.entities;

import com.victorgponce.linen.entities.mixin.async_pathfinding.NodeEvaluatorAccessor;
import com.victorgponce.linen.entities.mixin.async_pathfinding.PathFinderAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.Target;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

import java.util.Map;
import java.util.Set;

final class PathSearch {

    private static final int REGION_MARGIN = 16;

    private final PathFinder navigationFinder;
    private final PathNavigationRegion region;
    private final Mob mob;
    private final Set<BlockPos> targets;
    private final float maxRange;
    private final int accuracy;
    private final float multiplier;
    private final WalkNodeEvaluator evaluator;
    private final Node start;
    private final int noteRadius;
    private final PathRequest<Path> request;

    private PathSearch(PathFinder navigationFinder, PathNavigationRegion region, Mob mob, Set<BlockPos> targets, float maxRange, int accuracy, float multiplier, WalkNodeEvaluator evaluator, Node start, Map<Target, BlockPos> goals, int maxVisitedNodes) {
        this.navigationFinder = navigationFinder;
        this.region = region;
        this.mob = mob;
        this.targets = targets;
        this.maxRange = maxRange;
        this.accuracy = accuracy;
        this.multiplier = multiplier;
        this.evaluator = evaluator;
        this.start = start;
        this.noteRadius = 2 * Mth.ceil(maxRange) + REGION_MARGIN;
        this.request = new PathRequest<>(() -> ((PathFinderAccessor) new PathFinder(evaluator, maxVisitedNodes)).linen$findPath(InactiveProfiler.INSTANCE, start, goals, maxRange, accuracy, multiplier));
    }

    static Path prepare(PathFinder navigationFinder, PathNavigationRegion region, Mob mob, Set<BlockPos> targets, float maxRange, int accuracy, float multiplier) {
        PathFinderAccessor finder = (PathFinderAccessor) navigationFinder;
        NodeEvaluator template = finder.linen$nodeEvaluator();
        WalkNodeEvaluator evaluator = new WalkNodeEvaluator();
        evaluator.setCanPassDoors(template.canPassDoors());
        evaluator.setCanOpenDoors(template.canOpenDoors());
        evaluator.setCanFloat(template.canFloat());
        evaluator.setCanWalkOverFences(template.canWalkOverFences());
        evaluator.prepare(region, mob);
        Node start = evaluator.getStart();
        if (start == null) {
            evaluator.done();
            return null;
        }
        BlockPos target = targets.iterator().next();
        Map<Target, BlockPos> goals = Map.of(evaluator.getTarget(target.getX(), target.getY(), target.getZ()), target);
        return LinenDeferredPath.create(target, new PathSearch(navigationFinder, region, mob, targets, maxRange, accuracy, multiplier, evaluator, start, goals, finder.linen$maxVisitedNodes()));
    }

    boolean holdsTick(long now) {
        return this.request.holdsTick(now);
    }

    void submit(long now) {
        if (this.request.state() != PathRequest.State.REQUESTED || !AsyncPathfinding.reserveWorker()) {
            return;
        }
        ((SnapshotNodeEvaluator) this.evaluator).linen$useSnapshot(PathMobSnapshot.of(this.mob));
        ((DetachablePathContext) ((NodeEvaluatorAccessor) this.evaluator).linen$currentContext()).linen$detach();
        if (!this.request.submit(now, AsyncPathfinding::execute)) {
            AsyncPathfinding.releaseWorker();
        }
    }

    void supersede() {
        this.request.supersede();
    }

    boolean mayCross(BlockPos pos) {
        int distance = Math.max(Math.abs(pos.getX() - this.start.x), Math.max(Math.abs(pos.getY() - this.start.y), Math.abs(pos.getZ() - this.start.z)));
        return distance <= this.noteRadius;
    }

    Path resolve() {
        PathRequest.Resolution<Path> resolution = this.request.resolve(this.mob.level().getGameTime(), AsyncPathfinding.maxWaitNanos(), this::searchOnMainThread);
        if (resolution.outcome() == PathRequest.Outcome.FAILED) {
            AsyncPathfinding.reportFailure(resolution.failure());
        }
        if (this.request.workerReleased()) {
            this.evaluator.done();
        }
        return resolution.value();
    }

    private Path searchOnMainThread() {
        return this.navigationFinder.findPath(this.region, this.mob, this.targets, this.maxRange, this.accuracy, this.multiplier);
    }
}
