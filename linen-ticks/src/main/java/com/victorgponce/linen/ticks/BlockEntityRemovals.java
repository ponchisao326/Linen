package com.victorgponce.linen.ticks;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.world.level.block.entity.TickingBlockEntity;

import java.util.List;
import java.util.Set;

// Paper patch 0158 Fix MC-117075 Block entity unload lag spike in Level
public final class BlockEntityRemovals {

    private final Set<TickingBlockEntity> pending = new ReferenceOpenHashSet<>();

    public void defer(TickingBlockEntity ticker) {
        this.pending.add(ticker);
    }

    public void applyTo(List<TickingBlockEntity> tickers) {
        if (this.pending.isEmpty()) {
            return;
        }
        tickers.removeAll(this.pending);
        this.pending.clear();
    }
}
