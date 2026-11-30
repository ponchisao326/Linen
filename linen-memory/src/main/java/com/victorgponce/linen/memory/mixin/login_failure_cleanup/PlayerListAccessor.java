package com.victorgponce.linen.memory.mixin.login_failure_cleanup;

import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.players.PlayerList;
import net.minecraft.stats.ServerStatsCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import java.util.UUID;

@Mixin(PlayerList.class)
public interface PlayerListAccessor {

    @Accessor("advancements")
    Map<UUID, PlayerAdvancements> linen$advancements();

    @Accessor("stats")
    Map<UUID, ServerStatsCounter> linen$stats();
}
