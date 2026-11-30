package com.victorgponce.linen.memory.mixin.advancement_listener_storage;

import com.victorgponce.linen.memory.CriterionListenerHolder;
import com.victorgponce.linen.memory.CriterionListenerStore;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.PlayerAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

// Paper patch 0388 Fix AdvancementDataPlayer leak due from quitting early in PlayerAdvancements
@Mixin(PlayerAdvancements.class)
abstract class PlayerAdvancementsMixin implements CriterionListenerHolder {

    @Unique
    private final CriterionListenerStore<SimpleCriterionTrigger<?>, CriterionTrigger.Listener<?>> linen$criterionListeners = new CriterionListenerStore<>();

    @Override
    public CriterionListenerStore<SimpleCriterionTrigger<?>, CriterionTrigger.Listener<?>> linen$criterionListeners() {
        return this.linen$criterionListeners;
    }
}
