package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.feature.Setting;

public final class ActivationRangeSettings {

    private static final int MAX_RANGE = 512;
    private static final int MAX_WAKE_UPS_PER_TICK = 1000;
    private static final int MAX_TICKS = 72000;

    public static final Setting<Integer> ANIMALS_RANGE = Setting.integer("animals-range", 32, 0, MAX_RANGE);
    public static final Setting<Integer> MONSTERS_RANGE = Setting.integer("monsters-range", 32, 0, MAX_RANGE);
    public static final Setting<Integer> RAIDERS_RANGE = Setting.integer("raiders-range", 64, 0, MAX_RANGE);
    public static final Setting<Integer> MISC_RANGE = Setting.integer("misc-range", 16, 0, MAX_RANGE);
    public static final Setting<Integer> WATER_RANGE = Setting.integer("water-range", 16, 0, MAX_RANGE);
    public static final Setting<Integer> VILLAGERS_RANGE = Setting.integer("villagers-range", 32, 0, MAX_RANGE);
    public static final Setting<Integer> FLYING_MONSTERS_RANGE = Setting.integer("flying-monsters-range", 32, 0, MAX_RANGE);
    public static final Setting<Integer> ANIMALS_WAKE_UP_MAX_PER_TICK = Setting.integer("wake-up-inactive-animals-max-per-tick", 4, 0, MAX_WAKE_UPS_PER_TICK);
    public static final Setting<Integer> ANIMALS_WAKE_UP_EVERY = Setting.integer("wake-up-inactive-animals-every", 1200, 0, MAX_TICKS);
    public static final Setting<Integer> ANIMALS_WAKE_UP_FOR = Setting.integer("wake-up-inactive-animals-for", 100, 0, MAX_TICKS);
    public static final Setting<Integer> MONSTERS_WAKE_UP_MAX_PER_TICK = Setting.integer("wake-up-inactive-monsters-max-per-tick", 8, 0, MAX_WAKE_UPS_PER_TICK);
    public static final Setting<Integer> MONSTERS_WAKE_UP_EVERY = Setting.integer("wake-up-inactive-monsters-every", 400, 0, MAX_TICKS);
    public static final Setting<Integer> MONSTERS_WAKE_UP_FOR = Setting.integer("wake-up-inactive-monsters-for", 100, 0, MAX_TICKS);
    public static final Setting<Integer> VILLAGERS_WAKE_UP_MAX_PER_TICK = Setting.integer("wake-up-inactive-villagers-max-per-tick", 4, 0, MAX_WAKE_UPS_PER_TICK);
    public static final Setting<Integer> VILLAGERS_WAKE_UP_EVERY = Setting.integer("wake-up-inactive-villagers-every", 600, 0, MAX_TICKS);
    public static final Setting<Integer> VILLAGERS_WAKE_UP_FOR = Setting.integer("wake-up-inactive-villagers-for", 100, 0, MAX_TICKS);
    public static final Setting<Integer> FLYING_MONSTERS_WAKE_UP_MAX_PER_TICK = Setting.integer("wake-up-inactive-flying-monsters-max-per-tick", 8, 0, MAX_WAKE_UPS_PER_TICK);
    public static final Setting<Integer> FLYING_MONSTERS_WAKE_UP_EVERY = Setting.integer("wake-up-inactive-flying-monsters-every", 200, 0, MAX_TICKS);
    public static final Setting<Integer> FLYING_MONSTERS_WAKE_UP_FOR = Setting.integer("wake-up-inactive-flying-monsters-for", 100, 0, MAX_TICKS);
    public static final Setting<Integer> VILLAGERS_WORK_IMMUNITY_AFTER = Setting.integer("villagers-work-immunity-after", 100, 0, MAX_TICKS);
    public static final Setting<Integer> VILLAGERS_WORK_IMMUNITY_FOR = Setting.integer("villagers-work-immunity-for", 20, 0, MAX_TICKS);
    public static final Setting<Boolean> VILLAGERS_ACTIVE_FOR_PANIC = Setting.flag("villagers-active-for-panic", true);
    public static final Setting<Boolean> TICK_INACTIVE_VILLAGERS = Setting.flag("tick-inactive-villagers", true);
    public static final Setting<Boolean> IGNORE_SPECTATORS = Setting.flag("ignore-spectators", false);
    public static final Setting<Boolean> EXEMPT_NON_VANILLA_ENTITIES = Setting.flag("exempt-non-vanilla-entities", true);

    private ActivationRangeSettings() {
    }

    public static Setting<?>[] all() {
        return new Setting<?>[] {ANIMALS_RANGE, MONSTERS_RANGE, RAIDERS_RANGE, MISC_RANGE, WATER_RANGE, VILLAGERS_RANGE, FLYING_MONSTERS_RANGE, ANIMALS_WAKE_UP_MAX_PER_TICK, ANIMALS_WAKE_UP_EVERY, ANIMALS_WAKE_UP_FOR, MONSTERS_WAKE_UP_MAX_PER_TICK, MONSTERS_WAKE_UP_EVERY, MONSTERS_WAKE_UP_FOR, VILLAGERS_WAKE_UP_MAX_PER_TICK, VILLAGERS_WAKE_UP_EVERY, VILLAGERS_WAKE_UP_FOR, FLYING_MONSTERS_WAKE_UP_MAX_PER_TICK, FLYING_MONSTERS_WAKE_UP_EVERY, FLYING_MONSTERS_WAKE_UP_FOR, VILLAGERS_WORK_IMMUNITY_AFTER, VILLAGERS_WORK_IMMUNITY_FOR, VILLAGERS_ACTIVE_FOR_PANIC, TICK_INACTIVE_VILLAGERS, IGNORE_SPECTATORS, EXEMPT_NON_VANILLA_ENTITIES};
    }

    public static ActivationSettings snapshot() {
        ActivationRanges ranges = new ActivationRanges(ANIMALS_RANGE.get(), MONSTERS_RANGE.get(), RAIDERS_RANGE.get(), MISC_RANGE.get(), WATER_RANGE.get(), VILLAGERS_RANGE.get(), FLYING_MONSTERS_RANGE.get());
        ActivationSettings.WakeUp animals = new ActivationSettings.WakeUp(ANIMALS_WAKE_UP_MAX_PER_TICK.get(), ANIMALS_WAKE_UP_EVERY.get(), ANIMALS_WAKE_UP_FOR.get());
        ActivationSettings.WakeUp monsters = new ActivationSettings.WakeUp(MONSTERS_WAKE_UP_MAX_PER_TICK.get(), MONSTERS_WAKE_UP_EVERY.get(), MONSTERS_WAKE_UP_FOR.get());
        ActivationSettings.WakeUp villagers = new ActivationSettings.WakeUp(VILLAGERS_WAKE_UP_MAX_PER_TICK.get(), VILLAGERS_WAKE_UP_EVERY.get(), VILLAGERS_WAKE_UP_FOR.get());
        ActivationSettings.WakeUp flyingMonsters = new ActivationSettings.WakeUp(FLYING_MONSTERS_WAKE_UP_MAX_PER_TICK.get(), FLYING_MONSTERS_WAKE_UP_EVERY.get(), FLYING_MONSTERS_WAKE_UP_FOR.get());
        return new ActivationSettings(ranges, animals, monsters, villagers, flyingMonsters, VILLAGERS_WORK_IMMUNITY_AFTER.get(), VILLAGERS_WORK_IMMUNITY_FOR.get(), VILLAGERS_ACTIVE_FOR_PANIC.get(), TICK_INACTIVE_VILLAGERS.get(), IGNORE_SPECTATORS.get(), EXEMPT_NON_VANILLA_ENTITIES.get());
    }
}
