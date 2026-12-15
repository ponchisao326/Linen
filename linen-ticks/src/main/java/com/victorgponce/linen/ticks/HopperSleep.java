package com.victorgponce.linen.ticks;

import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.ticks.mixin.hopper_sleep.CompoundContainerAccessor;
import com.victorgponce.linen.ticks.mixin.hopper_sleep.HopperBlockEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public final class HopperSleep {

    private static final int RETRY_TICKS = 20;
    private static final int MAX_ENTITY_COLUMNS = 64;
    private static final AtomicInteger EPOCH = new AtomicInteger();
    private static final HopperSleepSources.Halves HALVES = new HopperSleepSources.Halves() {
        @Override
        public Container first(CompoundContainer container) {
            return ((CompoundContainerAccessor) container).linen$sleepFirstHalf();
        }

        @Override
        public Container second(CompoundContainer container) {
            return ((CompoundContainerAccessor) container).linen$sleepSecondHalf();
        }
    };

    private HopperSleep() {
    }

    public static int epoch() {
        return EPOCH.get();
    }

    public static boolean asleep(HopperBlockEntity hopper) {
        SleepingHopper sleeper = (SleepingHopper) hopper;
        HopperSleepState state = sleeper.linen$sleepState();
        if (state == null) {
            return false;
        }
        if (state.epoch() != EPOCH.get()) {
            sleeper.linen$setSleepState(null);
            return false;
        }
        return !Linen.DEBUG || stillIdle(hopper);
    }

    public static void afterFailedPass(Level level, BlockPos pos, BlockState state, HopperBlockEntity hopper) {
        if (!(level instanceof ServerLevel serverLevel) || !state.getValue(HopperBlock.ENABLED) || !HopperSleepSources.idleHopper(hopper)) {
            return;
        }
        SleepingHopper sleeper = (SleepingHopper) hopper;
        long now = level.getGameTime();
        if (now < sleeper.linen$retryAt() || !serverLevel.getServer().isSameThread()) {
            return;
        }
        watch(level, pos, hopper).ifPresentOrElse(watch -> sleep(serverLevel, pos, hopper, watch), () -> sleeper.linen$setRetryAt(now + RETRY_TICKS));
    }

    public static void wakeAt(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!serverLevel.getServer().isSameThread()) {
            EPOCH.incrementAndGet();
            return;
        }
        HopperSleepIndex<HopperBlockEntity> index = index(serverLevel);
        if (!index.isEmpty()) {
            index.forEachAt(pos.asLong(), HopperSleep::wake);
        }
    }

    public static void wakeNear(Entity entity) {
        if (!(entity instanceof ItemEntity) && !(entity instanceof Container) || !(entity.level() instanceof ServerLevel level)) {
            return;
        }
        if (!level.getServer().isSameThread()) {
            EPOCH.incrementAndGet();
            return;
        }
        HopperSleepIndex<HopperBlockEntity> index = index(level);
        if (index.watchesEntities()) {
            wakeAround(index, entity.getBoundingBox());
        }
    }

    public static void forget(HopperBlockEntity hopper) {
        if (((SleepingHopper) hopper).linen$sleepState() == null) {
            return;
        }
        if (hopper.getLevel() instanceof ServerLevel level && level.getServer().isSameThread()) {
            wake(hopper);
        } else {
            EPOCH.incrementAndGet();
        }
    }

    private static Optional<HopperWatch> watch(Level level, BlockPos pos, HopperBlockEntity hopper) {
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        Container source = HopperBlockEntityAccessor.linen$sleepSourceAt(level, above, aboveState);
        return source != null ? containerWatch(pos, aboveState, source) : openWatch(level, pos, above, aboveState, hopper);
    }

    private static Optional<HopperWatch> containerWatch(BlockPos pos, BlockState aboveState, Container source) {
        if (splitChest(aboveState, source)) {
            return Optional.empty();
        }
        long[] sources = HopperSleepSources.idlePositions(source, HALVES);
        if (sources.length == 0) {
            return Optional.empty();
        }
        long[] positions = new long[sources.length + 1];
        positions[0] = pos.asLong();
        System.arraycopy(sources, 0, positions, 1, sources.length);
        return Optional.of(new HopperWatch(positions, false));
    }

    private static boolean splitChest(BlockState state, Container source) {
        return state.hasProperty(ChestBlock.TYPE) && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE && source.getClass() != CompoundContainer.class;
    }

    private static Optional<HopperWatch> openWatch(Level level, BlockPos pos, BlockPos above, BlockState aboveState, HopperBlockEntity hopper) {
        if (aboveState.getBlock() instanceof WorldlyContainerHolder || aboveState.hasBlockEntity()) {
            return Optional.empty();
        }
        if (HopperStorageLookup.exposesItems(level, above) || !HopperBlockEntity.getItemsAtAndAbove(level, hopper).isEmpty()) {
            return Optional.empty();
        }
        if (!level.getEntities((Entity) null, new AABB(above), EntitySelector.CONTAINER_ENTITY_SELECTOR).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new HopperWatch(new long[]{pos.asLong(), above.asLong()}, true));
    }

    private static void sleep(ServerLevel level, BlockPos pos, HopperBlockEntity hopper, HopperWatch watch) {
        HopperSleepIndex<HopperBlockEntity> index = index(level);
        for (long position : watch.positions()) {
            index.watch(position, hopper);
        }
        if (watch.entities()) {
            index.watchColumn(column(pos), hopper);
        }
        ((SleepingHopper) hopper).linen$setSleepState(new HopperSleepState(index, index.epoch(), watch));
    }

    private static void wake(HopperBlockEntity hopper) {
        SleepingHopper sleeper = (SleepingHopper) hopper;
        HopperSleepState state = sleeper.linen$sleepState();
        if (state == null) {
            return;
        }
        sleeper.linen$setSleepState(null);
        HopperSleepIndex<HopperBlockEntity> index = state.index();
        if (index.epoch() != state.epoch()) {
            return;
        }
        for (long position : state.watch().positions()) {
            index.unwatch(position, hopper);
        }
        if (state.watch().entities()) {
            index.unwatchColumn(column(hopper.getBlockPos()), hopper);
        }
    }

    private static void wakeAround(HopperSleepIndex<HopperBlockEntity> index, AABB box) {
        int firstX = HopperSleepArea.firstColumn(box.minX);
        int lastX = HopperSleepArea.lastColumn(box.maxX);
        int firstZ = HopperSleepArea.firstColumn(box.minZ);
        int lastZ = HopperSleepArea.lastColumn(box.maxZ);
        if ((long) lastX - firstX > MAX_ENTITY_COLUMNS || (long) lastZ - firstZ > MAX_ENTITY_COLUMNS) {
            EPOCH.incrementAndGet();
            return;
        }
        for (int x = firstX; x <= lastX; x++) {
            for (int z = firstZ; z <= lastZ; z++) {
                index.forEachInColumn(HopperSleepArea.columnKey(x, z), box, HopperSleep::wakeIfReached);
            }
        }
    }

    private static void wakeIfReached(HopperBlockEntity hopper, AABB box) {
        if (HopperSleepArea.reachesHeight(hopper.getBlockPos().getY(), box.minY, box.maxY)) {
            wake(hopper);
        }
    }

    private static HopperSleepIndex<HopperBlockEntity> index(ServerLevel level) {
        HopperSleepIndex<HopperBlockEntity> index = ((SleepingHopperLevel) level).linen$sleepingHoppers();
        index.sync(EPOCH.get());
        return index;
    }

    private static long column(BlockPos pos) {
        return HopperSleepArea.columnKey(pos.getX(), pos.getZ());
    }

    private static boolean stillIdle(HopperBlockEntity hopper) {
        Level level = hopper.getLevel();
        BlockPos pos = hopper.getBlockPos();
        boolean idle = hopper.getBlockState().getValue(HopperBlock.ENABLED) && HopperSleepSources.idleHopper(hopper) && watch(level, pos, hopper).isPresent();
        if (!idle) {
            Linen.LOGGER.warn("Linen hopper sleep missed a wake-up for the hopper at {} in {}", pos, level.dimension().location());
            wake(hopper);
        }
        return idle;
    }
}
