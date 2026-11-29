package com.victorgponce.linen.worldgen.mixin.border_structure_search;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.datafixers.util.Pair;
import com.victorgponce.linen.worldgen.BorderSearch;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Set;

// Paper patch 0871 Optimize nearest structure border iteration in ChunkGenerator
@Mixin(ChunkGenerator.class)
abstract class ChunkGeneratorMixin {

    @Shadow
    private static Pair<BlockPos, Holder<Structure>> getStructureGeneratingAt(Set<Holder<Structure>> structures, LevelReader level, StructureManager structureManager, boolean skipKnownStructures, StructurePlacement placement, ChunkPos chunkPos) {
        throw new AssertionError();
    }

    @WrapMethod(method = "getNearestGeneratedStructure(Ljava/util/Set;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/world/level/StructureManager;IIIZJLnet/minecraft/world/level/levelgen/structure/placement/RandomSpreadStructurePlacement;)Lcom/mojang/datafixers/util/Pair;")
    private static Pair<BlockPos, Holder<Structure>> linen$searchBorderOnly(Set<Holder<Structure>> structures, LevelReader level, StructureManager structureManager, int centerX, int centerZ, int radius, boolean skipKnownStructures, long seed, RandomSpreadStructurePlacement placement, Operation<Pair<BlockPos, Holder<Structure>>> original) {
        int spacing = placement.spacing();
        return BorderSearch.firstOnBorder(radius, (offsetX, offsetZ) -> getStructureGeneratingAt(structures, level, structureManager, skipKnownStructures, placement, placement.getPotentialStructureChunk(seed, centerX + spacing * offsetX, centerZ + spacing * offsetZ)));
    }
}
