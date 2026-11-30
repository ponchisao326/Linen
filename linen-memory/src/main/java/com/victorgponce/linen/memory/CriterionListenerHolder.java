package com.victorgponce.linen.memory;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.PlayerAdvancements;

public interface CriterionListenerHolder {

    CriterionListenerStore<SimpleCriterionTrigger<?>, CriterionTrigger.Listener<?>> linen$criterionListeners();

    static CriterionListenerStore<SimpleCriterionTrigger<?>, CriterionTrigger.Listener<?>> of(PlayerAdvancements advancements) {
        return ((CriterionListenerHolder) advancements).linen$criterionListeners();
    }
}
