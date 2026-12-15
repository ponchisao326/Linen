package com.victorgponce.linen.ticks;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;
import com.victorgponce.linen.common.feature.Setting;

import java.util.List;

public final class TicksFeatures implements FeatureCatalog {

    public static final Feature PROFILE_LOOKUP_EXECUTOR = Feature.parity("ticks.profile-lookup-executor", "Paper patch 0135 Do not submit profile lookups to worldgen threads");
    public static final Feature BATCHED_BLOCK_ENTITY_REMOVAL = Feature.parity("ticks.batched-block-entity-removal", "Paper patch 0158 Fix MC-117075 Block entity unload lag spike");
    public static final Feature FARMLAND_WATER_LOOKUP = Feature.parity("ticks.farmland-water-lookup", "Paper patch 0608 Optimise BlockSoil nearby water lookup");
    public static final Feature REDSTONE_TORCH_RING_LIST = Feature.parity("ticks.redstone-torch-ring-list", "Paper patch 0099 Faster redstone torch rapid clock removal");
    public static final Feature HOPPER_TRANSFER_PREDICTION = Feature.parity("ticks.hopper-transfer-prediction", "Paper patch 0999 Optimize Hoppers", "lithium");

    public static final Setting<Integer> MAX_BLOCK_TICKS = Setting.integer("max-block-ticks", ScheduledTickBudgets.VANILLA_LIMIT, 1, Integer.MAX_VALUE);
    public static final Setting<Integer> MAX_FLUID_TICKS = Setting.integer("max-fluid-ticks", ScheduledTickBudgets.VANILLA_LIMIT, 1, Integer.MAX_VALUE);
    public static final Feature SCHEDULED_TICK_LIMITS = Feature.behavior("ticks.scheduled-tick-limits", "Paper patch 0938 Configurable max block and fluid ticks").withSettings(MAX_BLOCK_TICKS, MAX_FLUID_TICKS);

    public static final Setting<Integer> GRASS_SPREAD_RATE = Setting.integer("grass-spread", RandomTickRates.VANILLA_RATE, 0, Integer.MAX_VALUE);
    public static final Setting<Integer> WET_FARMLAND_RATE = Setting.integer("wet-farmland", RandomTickRates.VANILLA_RATE, 0, Integer.MAX_VALUE);
    public static final Setting<Integer> DRY_FARMLAND_RATE = Setting.integer("dry-farmland", RandomTickRates.VANILLA_RATE, 0, Integer.MAX_VALUE);
    public static final Feature RANDOM_TICK_RATES = Feature.behavior("ticks.random-tick-rates", "Paper patch 0084 Configurable random tick rates for blocks").withSettings(GRASS_SPREAD_RATE, WET_FARMLAND_RATE, DRY_FARMLAND_RATE);

    public static final Setting<Integer> MOB_SPAWNER_RATE = Setting.integer("rate", SpawnerTickRate.VANILLA_RATE, SpawnerTickRate.DISABLED_RATE, Integer.MAX_VALUE);
    public static final Feature MOB_SPAWNER_TICK_RATE = Feature.behavior("ticks.mob-spawner-tick-rate", "Paper patch 0047 Configurable mob spawner tick rate").withSettings(MOB_SPAWNER_RATE);

    public static final Setting<Integer> HOPPER_TICKS_PER_CHECK = Setting.integer("ticks-per-check", HopperTimings.VANILLA_CHECK_TICKS, 1, Integer.MAX_VALUE);
    public static final Setting<Integer> HOPPER_TICKS_PER_TRANSFER = Setting.integer("ticks-per-transfer", HopperTimings.VANILLA_TRANSFER_TICKS, 1, Integer.MAX_VALUE);
    public static final Feature HOPPER_CUSTOMISATIONS = Feature.behavior("ticks.hopper-customisations", "Spigot patch 0014 Hopper Customisations", "lithium").withSettings(HOPPER_TICKS_PER_CHECK, HOPPER_TICKS_PER_TRANSFER);
    public static final Feature HOPPER_COOLDOWN_WHEN_FULL = Feature.behavior("ticks.hopper-cooldown-when-full", "Paper patch 0999 Optimize Hoppers", "lithium");
    public static final Feature HOPPER_IGNORE_OCCLUDING_BLOCKS = Feature.behavior("ticks.hopper-ignore-occluding-blocks", "Paper patch 0999 Optimize Hoppers", "lithium");

    public static final Setting<Integer> HOPPER_ITEMS_PER_TRANSFER = Setting.integer("items-per-transfer", HopperAmounts.SINGLE_ITEM, 1, Integer.MAX_VALUE);
    public static final Feature HOPPER_AMOUNT = Feature.behavior("ticks.hopper-amount", "Spigot patch 0014 Hopper Customisations", "lithium").withSettings(HOPPER_ITEMS_PER_TRANSFER);

    public static final Feature HOPPER_SLEEP = Feature.behavior("ticks.hopper-sleep", "Linen sleeping hoppers", "lithium");

    @Override
    public List<Feature> features() {
        return List.of(PROFILE_LOOKUP_EXECUTOR, BATCHED_BLOCK_ENTITY_REMOVAL, FARMLAND_WATER_LOOKUP, REDSTONE_TORCH_RING_LIST, HOPPER_TRANSFER_PREDICTION, SCHEDULED_TICK_LIMITS, RANDOM_TICK_RATES, MOB_SPAWNER_TICK_RATE, HOPPER_CUSTOMISATIONS, HOPPER_COOLDOWN_WHEN_FULL, HOPPER_IGNORE_OCCLUDING_BLOCKS, HOPPER_AMOUNT, HOPPER_SLEEP);
    }
}
