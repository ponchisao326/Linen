package com.victorgponce.linen.ticks;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HopperOcclusionTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void hidesEntitiesInsideFullConductingBlocks() {
        assertTrue(HopperOcclusion.hidesEntities(Blocks.STONE.defaultBlockState()));
        assertTrue(HopperOcclusion.hidesEntities(Blocks.BARREL.defaultBlockState()));
        assertTrue(HopperOcclusion.hidesEntities(Blocks.OAK_PLANKS.defaultBlockState()));
    }

    @Test
    void keepsSearchingEntitiesInsideOpenBlocks() {
        assertFalse(HopperOcclusion.hidesEntities(Blocks.AIR.defaultBlockState()));
        assertFalse(HopperOcclusion.hidesEntities(Blocks.GLASS.defaultBlockState()));
        assertFalse(HopperOcclusion.hidesEntities(Blocks.CHEST.defaultBlockState()));
        assertFalse(HopperOcclusion.hidesEntities(Blocks.HOPPER.defaultBlockState()));
        assertFalse(HopperOcclusion.hidesEntities(Blocks.RAIL.defaultBlockState()));
        assertFalse(HopperOcclusion.hidesEntities(Blocks.WATER.defaultBlockState()));
    }

    @Test
    void judgesTheBlockTypeLikeBukkitMaterialRatherThanTheCurrentState() {
        BlockState doubleSlab = Blocks.STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE);
        assertTrue(doubleSlab.isRedstoneConductor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
        assertFalse(HopperOcclusion.hidesEntities(doubleSlab));
    }
}
