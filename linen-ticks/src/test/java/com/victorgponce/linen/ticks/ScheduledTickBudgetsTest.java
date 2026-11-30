package com.victorgponce.linen.ticks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.LevelTicks;
import net.minecraft.world.ticks.ScheduledTick;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScheduledTickBudgetsTest {

    private static final String REDSTONE = "redstone";

    @Test
    void defaultsToTheVanillaLimitForBothQueues() {
        assertEquals(65536, TicksFeatures.MAX_BLOCK_TICKS.defaultValue());
        assertEquals(65536, TicksFeatures.MAX_FLUID_TICKS.defaultValue());
        assertEquals(65536, ScheduledTickBudgets.blockTicks());
        assertEquals(65536, ScheduledTickBudgets.fluidTicks());
    }

    @Test
    void defersTicksOverTheBudgetToTheNextTickInScheduleOrder() {
        LevelTicks<String> ticks = new LevelTicks<>(chunk -> true, () -> InactiveProfiler.INSTANCE);
        ticks.addContainer(new ChunkPos(0, 0), new LevelChunkTicks<>());
        for (int order = 0; order < 5; order++) {
            ticks.schedule(new ScheduledTick<>(REDSTONE, new BlockPos(order, 64, 0), 1L, order));
        }
        List<Integer> ran = new ArrayList<>();

        ticks.tick(1L, 3, (pos, type) -> ran.add(pos.getX()));
        List<Integer> firstTick = List.copyOf(ran);
        ticks.tick(2L, 3, (pos, type) -> ran.add(pos.getX()));

        assertEquals(List.of(0, 1, 2), firstTick);
        assertEquals(List.of(0, 1, 2, 3, 4), ran);
        assertEquals(0, ticks.count());
    }
}
