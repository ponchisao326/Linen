package com.victorgponce.linen.entities.mixin.poi_search;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.victorgponce.linen.entities.PoiQueries;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.portal.PortalForcer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;

// Paper patch 1011 Optimise general POI access in PortalForcer
@Mixin(PortalForcer.class)
abstract class PortalForcerMixin {

    @Shadow
    @Final
    private static int NETHER_PORTAL_RADIUS;

    @Shadow
    @Final
    private static int OVERWORLD_PORTAL_RADIUS;

    @Shadow
    @Final
    private ServerLevel level;

    @WrapMethod(method = "findClosestPortalPosition")
    private Optional<BlockPos> linen$searchPortalsOutwards(BlockPos origin, boolean toNether, WorldBorder border, Operation<Optional<BlockPos>> original) {
        PoiManager manager = this.level.getPoiManager();
        int radius = toNether ? NETHER_PORTAL_RADIUS : OVERWORLD_PORTAL_RADIUS;
        manager.ensureLoadedAndValid(this.level, origin, radius);
        return PoiQueries.closestPortal(manager, this.level, origin, radius, border);
    }
}
