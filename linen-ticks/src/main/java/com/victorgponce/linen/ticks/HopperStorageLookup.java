package com.victorgponce.linen.ticks;

import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

final class HopperStorageLookup {

    private static final boolean TRANSFER_API = FabricLoader.getInstance().isModLoaded("fabric-transfer-api-v1");

    private HopperStorageLookup() {
    }

    static boolean exposesItems(Level level, BlockPos pos) {
        return TRANSFER_API && SidedLookup.found(level, pos);
    }

    private static final class SidedLookup {

        private SidedLookup() {
        }

        static boolean found(Level level, BlockPos pos) {
            return ItemStorage.SIDED.find(level, pos, Direction.DOWN) != null;
        }
    }
}
