package com.victorgponce.linen.ticks.mixin.hopper_sleep;

import com.victorgponce.linen.ticks.HopperSleep;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RandomizableContainerBlockEntity.class)
abstract class RandomizableContainerBlockEntityMixin {

    @Inject(method = "setLootTable", at = @At("TAIL"))
    private void linen$wakeHoppersOnLootTable(CallbackInfo ci) {
        BlockEntity self = (BlockEntity) (Object) this;
        HopperSleep.wakeAt(self.getLevel(), self.getBlockPos());
    }
}
