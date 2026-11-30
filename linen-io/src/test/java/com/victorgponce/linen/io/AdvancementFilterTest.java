package com.victorgponce.linen.io;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdvancementFilterTest {

    @Test
    void nothingIsDisabledByDefault() {
        assertFalse(AdvancementFilter.disabled("minecraft", "recipes/misc/stick", false, false, false));
        assertFalse(AdvancementFilter.disabled("minecraft", "story/root", false, false, false));
        assertFalse(AdvancementFilter.disabled("examplemod", "quests/first", false, false, false));
    }

    @Test
    void recipesOnlyDisablesTheVanillaRecipeFolder() {
        assertTrue(AdvancementFilter.disabled("minecraft", "recipes/root", true, false, false));
        assertTrue(AdvancementFilter.disabled("minecraft", "recipes/building_blocks/stone", true, false, false));
        assertFalse(AdvancementFilter.disabled("minecraft", "story/mine_stone", true, false, false));
        assertFalse(AdvancementFilter.disabled("minecraft", "recipesbook", true, false, false));
        assertFalse(AdvancementFilter.disabled("examplemod", "recipes/gear", true, false, false));
    }

    @Test
    void vanillaDisablesTheWholeMinecraftNamespace() {
        assertTrue(AdvancementFilter.disabled("minecraft", "story/root", false, true, false));
        assertTrue(AdvancementFilter.disabled("minecraft", "recipes/root", false, true, false));
        assertFalse(AdvancementFilter.disabled("examplemod", "story/root", false, true, false));
    }

    @Test
    void allDisablesEveryNamespace() {
        assertTrue(AdvancementFilter.disabled("examplemod", "quests/first", false, false, true));
        assertTrue(AdvancementFilter.disabled("minecraft", "story/root", false, false, true));
    }
}
