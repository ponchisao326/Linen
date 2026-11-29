package com.victorgponce.linen.memory.mixin.map_holder_cleanup;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;
import java.util.Map;

@Mixin(MapItemSavedData.class)
public interface MapItemSavedDataAccessor {

    @Accessor("carriedBy")
    List<MapItemSavedData.HoldingPlayer> linen$carriedBy();

    @Accessor("carriedByPlayers")
    Map<Player, MapItemSavedData.HoldingPlayer> linen$carriedByPlayers();

    @Invoker("removeDecoration")
    void linen$removeDecoration(String decorationId);
}
