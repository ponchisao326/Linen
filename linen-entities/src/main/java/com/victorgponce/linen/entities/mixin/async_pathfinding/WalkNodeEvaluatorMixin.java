package com.victorgponce.linen.entities.mixin.async_pathfinding;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.entities.PathMobSnapshot;
import com.victorgponce.linen.entities.SnapshotNodeEvaluator;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

// Petal patch Async Pathfinding in WalkNodeEvaluator
@Mixin(WalkNodeEvaluator.class)
abstract class WalkNodeEvaluatorMixin implements SnapshotNodeEvaluator {

    @Unique
    private PathMobSnapshot linen$snapshot;

    @Override
    public void linen$useSnapshot(PathMobSnapshot snapshot) {
        this.linen$snapshot = snapshot;
    }

    @WrapOperation(method = {"getNeighbors([Lnet/minecraft/world/level/pathfinder/Node;Lnet/minecraft/world/level/pathfinder/Node;)I", "findAcceptedNode(IIIIDLnet/minecraft/core/Direction;Lnet/minecraft/world/level/pathfinder/PathType;)Lnet/minecraft/world/level/pathfinder/Node;", "tryFindFirstNonWaterBelow(IIILnet/minecraft/world/level/pathfinder/Node;)Lnet/minecraft/world/level/pathfinder/Node;", "tryFindFirstGroundNodeBelow(III)Lnet/minecraft/world/level/pathfinder/Node;", "getPathTypeOfMob(Lnet/minecraft/world/level/pathfinder/PathfindingContext;IIILnet/minecraft/world/entity/Mob;)Lnet/minecraft/world/level/pathfinder/PathType;"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getPathfindingMalus(Lnet/minecraft/world/level/pathfinder/PathType;)F"), require = 8)
    private float linen$snapshotMalus(Mob mob, PathType type, Operation<Float> original) {
        PathMobSnapshot snapshot = this.linen$snapshot;
        return snapshot != null ? snapshot.malus(type) : original.call(mob, type);
    }

    @WrapOperation(method = {"getNeighbors([Lnet/minecraft/world/level/pathfinder/Node;Lnet/minecraft/world/level/pathfinder/Node;)I", "getMobJumpHeight()D"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;maxUpStep()F"), require = 2)
    private float linen$snapshotStepHeight(Mob mob, Operation<Float> original) {
        PathMobSnapshot snapshot = this.linen$snapshot;
        return snapshot != null ? snapshot.maxUpStep() : original.call(mob);
    }

    @WrapOperation(method = "tryFindFirstGroundNodeBelow(III)Lnet/minecraft/world/level/pathfinder/Node;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getMaxFallDistance()I"), require = 1)
    private int linen$snapshotFallDistance(Mob mob, Operation<Integer> original) {
        PathMobSnapshot snapshot = this.linen$snapshot;
        return snapshot != null ? snapshot.maxFallDistance() : original.call(mob);
    }

    @WrapOperation(method = "canReachWithoutCollision(Lnet/minecraft/world/level/pathfinder/Node;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getBoundingBox()Lnet/minecraft/world/phys/AABB;"), require = 1)
    private AABB linen$snapshotBoundingBox(Mob mob, Operation<AABB> original) {
        PathMobSnapshot snapshot = this.linen$snapshot;
        return snapshot != null ? snapshot.boundingBox() : original.call(mob);
    }

    @WrapOperation(method = "canReachWithoutCollision(Lnet/minecraft/world/level/pathfinder/Node;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getX()D"), require = 1)
    private double linen$snapshotX(Mob mob, Operation<Double> original) {
        PathMobSnapshot snapshot = this.linen$snapshot;
        return snapshot != null ? snapshot.x() : original.call(mob);
    }

    @WrapOperation(method = "canReachWithoutCollision(Lnet/minecraft/world/level/pathfinder/Node;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getY()D"), require = 1)
    private double linen$snapshotY(Mob mob, Operation<Double> original) {
        PathMobSnapshot snapshot = this.linen$snapshot;
        return snapshot != null ? snapshot.y() : original.call(mob);
    }

    @WrapOperation(method = "canReachWithoutCollision(Lnet/minecraft/world/level/pathfinder/Node;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getZ()D"), require = 1)
    private double linen$snapshotZ(Mob mob, Operation<Double> original) {
        PathMobSnapshot snapshot = this.linen$snapshot;
        return snapshot != null ? snapshot.z() : original.call(mob);
    }
}
