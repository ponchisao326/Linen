package com.victorgponce.linen.limits.mixin.armor_stand_no_tick;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 0217 Allow disabling armor stand ticking in ArmorStand
@Mixin(ArmorStand.class)
abstract class ArmorStandMixin {

    @Unique
    private boolean linen$equipmentDirty;

    @Inject(method = "setItemSlot", at = @At("TAIL"))
    private void linen$markEquipmentDirty(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
        this.linen$equipmentDirty = true;
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void linen$skipTick(CallbackInfo ci) {
        if (this.linen$equipmentDirty) {
            this.linen$equipmentDirty = false;
            ((LivingEntityAccessor) this).linen$detectEquipmentUpdates();
        }
        ci.cancel();
    }
}
