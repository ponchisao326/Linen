package com.victorgponce.linen.worldgen.mixin.treasure_map_seed_biomes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.worldgen.SeedBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0363 Use seed based lookup for Treasure Maps in MapItem
@Mixin(MapItem.class)
abstract class MapItemMixin {

    @WrapOperation(method = "renderBiomePreviewMap", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getBiome(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;"))
    private static Holder<Biome> linen$biomeFromSeed(ServerLevel level, BlockPos pos, Operation<Holder<Biome>> original) {
        return SeedBiomes.at(level, pos);
    }
}
