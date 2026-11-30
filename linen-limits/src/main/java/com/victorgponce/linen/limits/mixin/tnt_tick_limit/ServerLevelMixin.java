package com.victorgponce.linen.limits.mixin.tnt_tick_limit;

import com.victorgponce.linen.limits.TntBudget;
import com.victorgponce.linen.limits.TntBudgetHolder;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

// Spigot patch 0063 Limit TNT Detonations per tick in ServerLevel
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin implements TntBudgetHolder {

    @Unique
    private final TntBudget linen$tntBudget = new TntBudget();

    @Override
    public TntBudget linen$tntBudget() {
        return this.linen$tntBudget;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void linen$resetTntBudget(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        this.linen$tntBudget.reset();
    }
}
