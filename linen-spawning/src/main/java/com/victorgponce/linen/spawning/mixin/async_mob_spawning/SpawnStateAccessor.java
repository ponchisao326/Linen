package com.victorgponce.linen.spawning.mixin.async_mob_spawning;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.LocalMobCapCalculator;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.PotentialCalculator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(NaturalSpawner.SpawnState.class)
public interface SpawnStateAccessor {

    @Invoker("<init>")
    static NaturalSpawner.SpawnState linen$newSpawnState(int spawnableChunkCount, Object2IntOpenHashMap<MobCategory> mobCategoryCounts, PotentialCalculator spawnPotential, LocalMobCapCalculator localMobCapCalculator) {
        throw new AssertionError();
    }

    @Accessor("mobCategoryCounts")
    Object2IntOpenHashMap<MobCategory> linen$snapshotMobCategoryCounts();

    @Accessor("spawnPotential")
    PotentialCalculator linen$snapshotSpawnPotential();

    @Accessor("localMobCapCalculator")
    LocalMobCapCalculator linen$snapshotMobCapCalculator();
}
