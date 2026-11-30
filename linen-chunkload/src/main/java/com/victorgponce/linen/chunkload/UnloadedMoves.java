package com.victorgponce.linen.chunkload;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Paper patch 0258 Add option to prevent players from moving into unloaded chunks
public final class UnloadedMoves {

    private UnloadedMoves() {
    }

    public static AABB sweep(AABB box, Vec3 position, double toX, double toY, double toZ) {
        return box.expandTowards(new Vec3(toX, toY, toZ).subtract(position));
    }

    public static <L> boolean rejectsPlayerMove(L level, ChunkProbe<? super L> probe, AABB box, Vec3 position, double toX, double toY, double toZ) {
        boolean horizontal = position.x != toX || position.z != toZ;
        return horizontal && !ChunkReads.loadedForMove(level, probe, sweep(box, position, toX, toY, toZ));
    }

    public static <L> boolean rejectsVehicleMove(L level, ChunkProbe<? super L> probe, AABB playerBox, Vec3 playerPosition, AABB vehicleBox, Vec3 vehiclePosition, double toX, double toY, double toZ) {
        return !ChunkReads.loadedForMove(level, probe, sweep(playerBox, playerPosition, toX, toY, toZ)) || !ChunkReads.loadedForMove(level, probe, sweep(vehicleBox, vehiclePosition, toX, toY, toZ));
    }
}
