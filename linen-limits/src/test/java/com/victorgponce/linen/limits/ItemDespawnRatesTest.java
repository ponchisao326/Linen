package com.victorgponce.linen.limits;

import com.victorgponce.linen.common.feature.Setting;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemDespawnRatesTest {

    @Test
    void perItemRatesApplyOnlyWhenEnabledAndSet() {
        assertEquals(6000, ItemDespawnRates.effective(6000, false, 300));
        assertEquals(300, ItemDespawnRates.effective(6000, true, 300));
        assertEquals(6000, ItemDespawnRates.effective(6000, true, ItemDespawnRates.UNSET));
        assertEquals(1200, ItemDespawnRates.effective(1200, true, ItemDespawnRates.UNSET));
        assertEquals(0, ItemDespawnRates.effective(6000, true, 0));
    }

    @Test
    void fakeItemsDespawnOnTheirNextTick() {
        assertEquals(5999, ItemDespawnRates.fakeItemAge(6000));
        assertEquals(299, ItemDespawnRates.fakeItemAge(ItemDespawnRates.effective(6000, true, 300)));
    }

    @Test
    void defaultsFollowSpigotAndPaper() {
        assertEquals(6000, LimitsSettings.ITEM_DESPAWN_RATE.defaultValue());
        assertEquals(false, LimitsSettings.PER_ITEM_DESPAWN_RATES.defaultValue());
        assertEquals(300, ItemDespawnRates.defaultItemRates().get("cobblestone"));
        ItemDespawnRates.defaultItemRates().forEach((item, rate) -> assertTrue(item.equals("cobblestone") || rate == ItemDespawnRates.UNSET, item));
        Setting<Integer> deepslate = LimitsSettings.ITEM_DESPAWN_RATES.get("cobbled_deepslate");
        assertEquals("cobbled-deepslate", deepslate.key());
        assertEquals(ItemDespawnRates.UNSET, deepslate.defaultValue());
    }

    @Test
    void ratesStayInsideTheShortAgeSavedToDisk() {
        assertEquals(Short.MAX_VALUE, ItemDespawnRates.MAX_RATE);
        assertTrue(LimitsSettings.ITEM_DESPAWN_RATE.assignmentFor("32767").isPresent());
        assertTrue(LimitsSettings.ITEM_DESPAWN_RATE.assignmentFor("32768").isEmpty());
        assertTrue(LimitsSettings.ITEM_DESPAWN_RATES.get("cobblestone").assignmentFor("40000").isEmpty());
    }
}
