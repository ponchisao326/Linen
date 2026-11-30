package com.victorgponce.linen.entities;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.concurrent.LinenExecutors;
import com.victorgponce.linen.entities.mixin.async_pathfinding.PathFinderAccessor;
import net.fabricmc.fabric.api.registry.LandPathNodeTypesRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class AsyncPathfinding {

    private static final String EXECUTOR = "pathfinding";
    private static final String INTERMEDIARY = "intermediary";
    private static final String MOB = "net.minecraft.class_1308";
    private static final String LIVING_ENTITY = "net.minecraft.class_1309";
    private static final String VANILLA_PACKAGE = "net.minecraft.";
    private static final String VANILLA_NAMESPACE = "minecraft";
    private static final ThreadLocal<Boolean> WORKER = new ThreadLocal<>();
    private static final WorkerBudget BUDGET = new WorkerBudget();
    private static final AtomicBoolean FAILURE_LOGGED = new AtomicBoolean();

    private static volatile PathEligibility eligibility;

    private AsyncPathfinding() {
    }

    public static boolean onWorker() {
        return WORKER.get() != null;
    }

    public static Path findPath(PathNavigation navigation, PathFinder finder, PathNavigationRegion region, Mob mob, Set<BlockPos> targets, float maxRange, int accuracy, float multiplier, Operation<Path> original) {
        PathEligibility rules = eligibility;
        DeferringNavigation deferring = (DeferringNavigation) navigation;
        if (rules == null || deferring.linen$inSyncScope() || !rules.accepts(navigation.getClass(), finder.getClass(), ((PathFinderAccessor) finder).linen$nodeEvaluator().getClass(), mob.getClass(), targets.size()) || !rules.acceptsNamespace(EntityType.getKey(mob.getType()).getNamespace())) {
            return original.call(finder, region, mob, targets, maxRange, accuracy, multiplier);
        }
        long now = deferring.linen$gameTime();
        long previous = deferring.linen$swapRequestTick(now);
        if (!PathPacing.defers(now, previous, LinenDeferredPath.isPending(navigation.getPath()), AsyncPathfindingSettings.MIN_GAP_TICKS.get()) || !BUDGET.hasRoom(AsyncPathfindingSettings.MAX_QUEUED.get())) {
            return original.call(finder, region, mob, targets, maxRange, accuracy, multiplier);
        }
        return PathSearch.prepare(finder, region, mob, targets, maxRange, accuracy, multiplier);
    }

    public static boolean sameAs(Path next, Path current, Operation<Boolean> original) {
        if (next instanceof LinenDeferredPath deferred && deferred.pending()) {
            if (next == current) {
                return true;
            }
            deferred.replacing(current);
            cancel(current);
            return false;
        }
        if (LinenDeferredPath.isPending(current)) {
            cancel(current);
            return false;
        }
        return original.call(next, current);
    }

    public static boolean deferMove(PathNavigation navigation) {
        if (navigation.getPath() instanceof LinenDeferredPath deferred && deferred.pending()) {
            deferred.deferMove(navigation, ((DeferringNavigation) navigation).linen$gameTime());
            return true;
        }
        return false;
    }

    public static boolean holdTick(PathNavigation navigation) {
        DeferringNavigation deferring = (DeferringNavigation) navigation;
        if (navigation.getPath() instanceof LinenDeferredPath deferred && deferred.pending()) {
            if (deferred.holdsTick(deferring.linen$gameTime())) {
                return true;
            }
            deferred.materialize();
        }
        BlockChangeNotes notes = deferring.linen$blockChanges(false);
        if (notes != null && !notes.isEmpty() && notes.drain(position -> navigation.shouldRecomputePath(BlockPos.of(position)))) {
            navigation.recomputePath();
        }
        return false;
    }

    public static boolean noteBlockChange(PathNavigation navigation, BlockPos pos) {
        if (navigation.getPath() instanceof LinenDeferredPath deferred && deferred.pending()) {
            if (deferred.mayCross(pos)) {
                ((DeferringNavigation) navigation).linen$blockChanges(true).note(pos.asLong());
            }
            return true;
        }
        return false;
    }

    public static void cancel(Path path) {
        if (path instanceof LinenDeferredPath deferred) {
            deferred.cancel();
        }
    }

    static boolean reserveWorker() {
        return eligibility != null && BUDGET.tryAcquire(AsyncPathfindingSettings.MAX_QUEUED.get());
    }

    static void releaseWorker() {
        BUDGET.release();
    }

    static void execute(Runnable task) {
        LinenExecutors.fixed(EXECUTOR, AsyncPathfindingSettings.workerThreads()).execute(() -> {
            WORKER.set(Boolean.TRUE);
            try {
                task.run();
            } finally {
                BUDGET.release();
            }
        });
    }

    static long maxWaitNanos() {
        return TimeUnit.MILLISECONDS.toNanos(AsyncPathfindingSettings.MAX_WAIT_MILLIS.get());
    }

    static void reportFailure(Throwable failure) {
        if (FAILURE_LOGGED.compareAndSet(false, true)) {
            Linen.LOGGER.warn("Linen async pathfinding computed a path on the main thread after a worker failure, later failures are not logged", failure);
        }
    }

    static void start() {
        int dynamicProviders = dynamicNodeProviders();
        if (dynamicProviders > 0 && !AsyncPathfindingSettings.ALLOW_DYNAMIC_NODE_PROVIDERS.get()) {
            Linen.LOGGER.warn("Linen async pathfinding stays off because {} blocks use fabric-api dynamic path node providers", dynamicProviders);
            return;
        }
        PathEligibility rules = vanillaEligibility();
        if (rules == null) {
            Linen.LOGGER.warn("Linen async pathfinding stays off because the pathfinding hook methods of Mob did not resolve");
            return;
        }
        eligibility = rules;
        Linen.LOGGER.info("Linen async pathfinding runs on {} worker threads", AsyncPathfindingSettings.workerThreads());
    }

    static void stop() {
        eligibility = null;
    }

    private static int dynamicNodeProviders() {
        int count = 0;
        for (Block block : BuiltInRegistries.BLOCK) {
            if (LandPathNodeTypesRegistry.getPathNodeTypeProvider(block) instanceof LandPathNodeTypesRegistry.DynamicPathNodeTypeProvider) {
                count++;
            }
        }
        return count;
    }

    private static PathEligibility vanillaEligibility() {
        MappingResolver resolver = FabricLoader.getInstance().getMappingResolver();
        String start = resolver.mapMethodName(INTERMEDIARY, MOB, "method_51504", "()V");
        String done = resolver.mapMethodName(INTERMEDIARY, MOB, "method_51503", "()V");
        String brain = resolver.mapMethodName(INTERMEDIARY, LIVING_ENTITY, "method_18867", "(Lcom/mojang/serialization/Dynamic;)Lnet/minecraft/class_4095;");
        if (!declares(Mob.class, start) || !declares(Mob.class, done) || !declares(LivingEntity.class, brain)) {
            return null;
        }
        return new PathEligibility(GroundPathNavigation.class, PathFinder.class, WalkNodeEvaluator.class, Mob.class, VANILLA_PACKAGE, VANILLA_NAMESPACE, Set.of(start, done, brain), List.of(AbstractVillager.class));
    }

    private static boolean declares(Class<?> owner, String name) {
        for (Method method : owner.getDeclaredMethods()) {
            if (method.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }
}
