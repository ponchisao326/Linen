package com.victorgponce.linen.limits.mixin.tnt_tick_limit;

import com.victorgponce.linen.limits.LimitsSettings;
import com.victorgponce.linen.limits.TntBudgetHolder;
import net.minecraft.world.entity.item.PrimedTnt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Spigot patch 0063 Limit TNT Detonations per tick in PrimedTnt
@Mixin(PrimedTnt.class)
abstract class PrimedTntMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void linen$limitTntPerTick(CallbackInfo ci) {
        if (((PrimedTnt) (Object) this).level() instanceof TntBudgetHolder holder && !holder.linen$tntBudget().tryTick(LimitsSettings.MAX_TNT_PER_TICK.get())) {
            ci.cancel();
        }
    }
}
