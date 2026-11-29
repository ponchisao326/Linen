package com.victorgponce.linen.ticks.mixin.batched_block_entity_removal;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.ticks.BlockEntityRemovals;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;
import java.util.List;

// Paper patch 0158 Fix MC-117075 Block entity unload lag spike in Level
@Mixin(Level.class)
abstract class LevelMixin {

    @Shadow
    @Final
    protected List<TickingBlockEntity> blockEntityTickers;

    @Unique
    private final BlockEntityRemovals linen$removals = new BlockEntityRemovals();

    @WrapOperation(method = "tickBlockEntities", at = @At(value = "INVOKE", target = "Ljava/util/Iterator;remove()V"))
    private void linen$deferRemoval(Iterator<?> iterator, Operation<Void> original, @Local TickingBlockEntity ticker) {
        this.linen$removals.defer(ticker);
    }

    @Inject(method = "tickBlockEntities", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/Level;tickingBlockEntities:Z", opcode = Opcodes.PUTFIELD, ordinal = 1))
    private void linen$applyRemovals(CallbackInfo callback) {
        this.linen$removals.applyTo(this.blockEntityTickers);
    }
}
