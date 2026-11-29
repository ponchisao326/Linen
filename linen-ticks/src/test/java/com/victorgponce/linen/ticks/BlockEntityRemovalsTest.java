package com.victorgponce.linen.ticks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BlockEntityRemovalsTest {

    @Test
    void removesDeferredTickersInOnePassAndKeepsTheOrderOfTheRest() {
        TickingBlockEntity first = ticker("first");
        TickingBlockEntity second = ticker("second");
        TickingBlockEntity third = ticker("third");
        List<TickingBlockEntity> tickers = new ArrayList<>(List.of(first, second, third));
        BlockEntityRemovals removals = new BlockEntityRemovals();

        removals.defer(second);
        removals.applyTo(tickers);
        removals.applyTo(tickers);

        assertEquals(List.of(first, third), tickers);
    }

    private static TickingBlockEntity ticker(String type) {
        return new TickingBlockEntity() {
            @Override
            public void tick() {
            }

            @Override
            public boolean isRemoved() {
                return false;
            }

            @Override
            public BlockPos getPos() {
                return BlockPos.ZERO;
            }

            @Override
            public String getType() {
                return type;
            }
        };
    }
}
