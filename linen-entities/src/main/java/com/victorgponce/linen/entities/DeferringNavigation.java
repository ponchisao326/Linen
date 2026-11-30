package com.victorgponce.linen.entities;

import net.minecraft.world.level.pathfinder.Path;

public interface DeferringNavigation {

    void linen$setPath(Path path);

    void linen$trimPath();

    boolean linen$inSyncScope();

    long linen$swapRequestTick(long tick);

    long linen$gameTime();

    BlockChangeNotes linen$blockChanges(boolean create);
}
