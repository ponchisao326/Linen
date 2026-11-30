package com.victorgponce.linen.common.feature;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MixinTargetsTest {

    @Test
    void keepsEveryTargetTheLinenConfigsReportOnceAndSorted() {
        MixinTargets targets = new MixinTargets();

        targets.record(Set.of("net.minecraft.class_1352", "net.minecraft.class_1308"));
        targets.record(Set.of("net.minecraft.class_1308", "net.minecraft.class_18"));

        assertEquals(List.of("net.minecraft.class_1308", "net.minecraft.class_1352", "net.minecraft.class_18"), targets.sorted());
    }
}
