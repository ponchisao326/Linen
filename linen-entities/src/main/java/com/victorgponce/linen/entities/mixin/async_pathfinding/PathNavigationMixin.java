package com.victorgponce.linen.entities.mixin.async_pathfinding;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.entities.AsyncPathfinding;
import com.victorgponce.linen.entities.BlockChangeNotes;
import com.victorgponce.linen.entities.DeferringNavigation;
import com.victorgponce.linen.entities.LinenDeferredPath;
import com.victorgponce.linen.entities.PathPacing;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;
import java.util.stream.Stream;

// Petal patch Async Pathfinding in PathNavigation
@Mixin(PathNavigation.class)
abstract class PathNavigationMixin implements DeferringNavigation {

    @Shadow
    @Final
    protected Level level;

    @Shadow
    protected Path path;

    @Unique
    private int linen$syncDepth;

    @Unique
    private long linen$lastRequestTick = PathPacing.NEVER;

    @Unique
    private BlockChangeNotes linen$blockChanges;

    @Shadow
    protected abstract void trimPath();

    @Override
    public void linen$setPath(Path path) {
        this.path = path;
    }

    @Override
    public void linen$trimPath() {
        this.trimPath();
    }

    @Override
    public boolean linen$inSyncScope() {
        return this.linen$syncDepth > 0;
    }

    @Override
    public long linen$swapRequestTick(long tick) {
        long previous = this.linen$lastRequestTick;
        this.linen$lastRequestTick = tick;
        return previous;
    }

    @Override
    public long linen$gameTime() {
        return this.level.getGameTime();
    }

    @Override
    public BlockChangeNotes linen$blockChanges(boolean create) {
        if (create && this.linen$blockChanges == null) {
            this.linen$blockChanges = new BlockChangeNotes();
        }
        return this.linen$blockChanges;
    }

    @WrapMethod(method = "recomputePath()V")
    private void linen$recomputeOnMainThread(Operation<Void> original) {
        Path replaced = this.path;
        this.linen$syncDepth++;
        try {
            original.call();
        } finally {
            this.linen$syncDepth--;
        }
        if (this.path != replaced) {
            AsyncPathfinding.cancel(replaced);
        }
    }

    @WrapMethod(method = "createPath(Ljava/util/Set;I)Lnet/minecraft/world/level/pathfinder/Path;")
    private Path linen$searchPositionSetOnMainThread(Set<BlockPos> targets, int accuracy, Operation<Path> original) {
        this.linen$syncDepth++;
        try {
            return original.call(targets, accuracy);
        } finally {
            this.linen$syncDepth--;
        }
    }

    @WrapMethod(method = "createPath(Ljava/util/stream/Stream;I)Lnet/minecraft/world/level/pathfinder/Path;")
    private Path linen$searchPositionStreamOnMainThread(Stream<BlockPos> targets, int accuracy, Operation<Path> original) {
        this.linen$syncDepth++;
        try {
            return original.call(targets, accuracy);
        } finally {
            this.linen$syncDepth--;
        }
    }

    @WrapOperation(method = "createPath(Ljava/util/Set;IZIF)Lnet/minecraft/world/level/pathfinder/Path;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/pathfinder/PathFinder;findPath(Lnet/minecraft/world/level/PathNavigationRegion;Lnet/minecraft/world/entity/Mob;Ljava/util/Set;FIF)Lnet/minecraft/world/level/pathfinder/Path;"))
    private Path linen$deferSearch(PathFinder finder, PathNavigationRegion region, Mob mob, Set<BlockPos> targets, float maxRange, int accuracy, float multiplier, Operation<Path> original) {
        return AsyncPathfinding.findPath((PathNavigation) (Object) this, finder, region, mob, targets, maxRange, accuracy, multiplier, original);
    }

    @WrapOperation(method = "moveTo(Lnet/minecraft/world/level/pathfinder/Path;D)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/pathfinder/Path;sameAs(Lnet/minecraft/world/level/pathfinder/Path;)Z"))
    private boolean linen$compareWithoutSearching(Path next, Path current, Operation<Boolean> original) {
        return AsyncPathfinding.sameAs(next, current, original);
    }

    @WrapOperation(method = "moveTo(Lnet/minecraft/world/level/pathfinder/Path;D)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;trimPath()V"))
    private void linen$trimWhenApplied(PathNavigation navigation, Operation<Void> original) {
        if (!AsyncPathfinding.deferMove(navigation)) {
            original.call(navigation);
        }
    }

    @WrapOperation(method = "moveTo(Lnet/minecraft/world/level/pathfinder/Path;D)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/pathfinder/Path;getNodeCount()I"))
    private int linen$countPendingPathAsStarted(Path path, Operation<Integer> original) {
        return LinenDeferredPath.isPending(path) ? 1 : original.call(path);
    }

    @Inject(method = "tick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;isDone()Z", ordinal = 0), cancellable = true)
    private void linen$applyDeferredPath(CallbackInfo callback) {
        if (AsyncPathfinding.holdTick((PathNavigation) (Object) this)) {
            callback.cancel();
        }
    }

    @Inject(method = "shouldRecomputePath(Lnet/minecraft/core/BlockPos;)Z", at = @At("HEAD"), cancellable = true)
    private void linen$noteBlockChangeWhilePending(BlockPos pos, CallbackInfoReturnable<Boolean> callback) {
        if (AsyncPathfinding.noteBlockChange((PathNavigation) (Object) this, pos)) {
            callback.setReturnValue(false);
        }
    }

    @Inject(method = "stop()V", at = @At("HEAD"))
    private void linen$cancelDeferredPath(CallbackInfo callback) {
        AsyncPathfinding.cancel(this.path);
    }
}
