package com.victorgponce.linen.chunkload;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnloadedMovesTest {

    private static final Vec3 PLAYER = new Vec3(8.5, 64.0, 8.5);
    private static final AABB PLAYER_BOX = new AABB(8.25, 64.0, 8.25, 8.75, 65.75, 8.75);

    @Test
    void sweepsTheBoxTowardsTheTarget() {
        AABB swept = UnloadedMoves.sweep(PLAYER_BOX, PLAYER, 30.5, 60.0, 8.5);

        assertEquals(new AABB(8.25, 60.0, 8.25, 30.75, 65.75, 8.75), swept);
    }

    @Test
    void acceptsMovesThatStayInsideLoadedChunks() {
        FakeLevel level = new FakeLevel().load(0, 0);

        assertFalse(UnloadedMoves.rejectsPlayerMove(level, FakeLevel.PROBE, PLAYER_BOX, PLAYER, 9.5, 64.0, 9.0));
    }

    @Test
    void rejectsMovesWhoseSweepReachesAnUnloadedChunk() {
        FakeLevel level = new FakeLevel().load(0, 0).load(1, 0);

        assertTrue(UnloadedMoves.rejectsPlayerMove(level, FakeLevel.PROBE, PLAYER_BOX, PLAYER, 30.5, 64.0, 8.5));
        assertEquals(Set.of(new ChunkPos(0, 0), new ChunkPos(1, 0), new ChunkPos(2, 0)), Set.copyOf(level.probed()));
    }

    @Test
    void ignoresVerticalMovesWithoutLookingUpChunks() {
        FakeLevel level = new FakeLevel();

        assertFalse(UnloadedMoves.rejectsPlayerMove(level, FakeLevel.PROBE, PLAYER_BOX, PLAYER, 8.5, 90.0, 8.5));
        assertTrue(level.probed().isEmpty());
    }

    @Test
    void rejectsVehicleMovesWhenOnlyTheVehicleReachesAnUnloadedChunk() {
        FakeLevel level = new FakeLevel().load(0, 0);
        Vec3 boat = new Vec3(10.0, 64.0, 8.5);
        AABB boatBox = new AABB(9.3, 64.0, 7.8, 10.7, 64.6, 9.2);
        AABB longBoat = new AABB(9.3, 64.0, 7.8, 12.7, 64.6, 9.2);

        assertFalse(UnloadedMoves.rejectsVehicleMove(level, FakeLevel.PROBE, PLAYER_BOX, PLAYER, boatBox, boat, 10.5, 64.0, 8.5));
        assertTrue(UnloadedMoves.rejectsVehicleMove(level, FakeLevel.PROBE, PLAYER_BOX, PLAYER, longBoat, boat, 10.5, 64.0, 8.5));
    }
}
