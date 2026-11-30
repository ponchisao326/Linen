package com.victorgponce.linen.common;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LinenMixinAuditTest {

    @Test
    void auditsOnlyTheTargetsOfLinensOwnMixinConfigsOnceEach() {
        Map<String, Set<String>> configs = Map.of(
                "linen-entities.mixins.json", Set.of("net.minecraft.class_1308", "net.minecraft.class_1352"),
                "linen-io.mixins.json", Set.of("net.minecraft.class_1308", "net.minecraft.class_18"),
                "gymbattlehandler.mixins.json", Set.of("com.cobblemon.mod.common.api.battles.model.PokemonBattle"),
                "mixins.cobblemon-common.json", Set.of("net.minecraft.class_4224"));

        assertEquals(List.of("net.minecraft.class_1308", "net.minecraft.class_1352", "net.minecraft.class_18"), LinenMixinAudit.linenTargets(configs));
    }
}
