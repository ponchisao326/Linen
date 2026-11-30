package com.victorgponce.linen.spawning.mixin.per_player_mob_caps;

import net.minecraft.world.level.LocalMobCapCalculator;
import net.minecraft.world.level.NaturalSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(NaturalSpawner.SpawnState.class)
public interface SpawnStateAccessor {

    @Accessor("localMobCapCalculator")
    LocalMobCapCalculator linen$localMobCapCalculator();
}
