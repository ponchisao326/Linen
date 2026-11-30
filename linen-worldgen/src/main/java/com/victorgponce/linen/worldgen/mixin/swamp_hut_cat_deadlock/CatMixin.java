package com.victorgponce.linen.worldgen.mixin.swamp_hut_cat_deadlock;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.worldgen.CatStructureLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0675 Fix swamp hut cat generation deadlock in Cat
@Mixin(Cat.class)
abstract class CatMixin {

    @WrapOperation(method = "finalizeSpawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/StructureManager;getStructureWithPieceAt(Lnet/minecraft/core/BlockPos;Lnet/minecraft/tags/TagKey;)Lnet/minecraft/world/level/levelgen/structure/StructureStart;"))
    private StructureStart linen$findInRegion(StructureManager structures, BlockPos pos, TagKey<Structure> tag, Operation<StructureStart> original, @Local(argsOnly = true) ServerLevelAccessor level) {
        return CatStructureLookup.find(level, structures, () -> original.call(structures, pos, tag));
    }
}
