package com.victorgponce.linen.ticks.mixin.hopper_sleep;

import com.victorgponce.linen.ticks.HopperSleepIndex;
import com.victorgponce.linen.ticks.SleepingHopperLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ServerLevel.class)
abstract class ServerLevelMixin implements SleepingHopperLevel {

    @Unique
    private final HopperSleepIndex<HopperBlockEntity> linen$sleepingHoppers = new HopperSleepIndex<>();

    @Override
    public HopperSleepIndex<HopperBlockEntity> linen$sleepingHoppers() {
        return this.linen$sleepingHoppers;
    }
}
