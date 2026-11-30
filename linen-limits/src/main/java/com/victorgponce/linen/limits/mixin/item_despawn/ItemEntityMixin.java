package com.victorgponce.linen.limits.mixin.item_despawn;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.victorgponce.linen.common.entity.ItemDespawnAge;
import com.victorgponce.linen.common.feature.Setting;
import com.victorgponce.linen.limits.ItemDespawn;
import com.victorgponce.linen.limits.ItemDespawnRates;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Spigot patch 0010 Item Despawn Rate and Paper patch 0308 Alternative item despawn rate in ItemEntity
@Mixin(ItemEntity.class)
abstract class ItemEntityMixin implements ItemDespawnAge {

    @Unique
    private Setting<Integer> linen$itemRate;

    @Override
    public int linen$despawnAge() {
        return ItemDespawn.rate(this.linen$itemRate);
    }

    @Inject(method = "setItem", at = @At("TAIL"))
    private void linen$resolveItemRate(ItemStack stack, CallbackInfo ci) {
        this.linen$itemRate = ItemDespawn.settingFor(stack.getItem());
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "CONSTANT", args = "intValue=6000"))
    private int linen$despawnAge(int vanilla) {
        return ItemDespawn.rate(this.linen$itemRate);
    }

    @ModifyExpressionValue(method = "isMergable", at = @At(value = "CONSTANT", args = "intValue=6000"))
    private int linen$mergeableAge(int vanilla) {
        return ItemDespawn.rate(this.linen$itemRate);
    }

    @ModifyExpressionValue(method = "makeFakeItem", at = @At(value = "CONSTANT", args = "intValue=5999"))
    private int linen$fakeItemAge(int vanilla) {
        return ItemDespawnRates.fakeItemAge(ItemDespawn.rate(this.linen$itemRate));
    }
}
