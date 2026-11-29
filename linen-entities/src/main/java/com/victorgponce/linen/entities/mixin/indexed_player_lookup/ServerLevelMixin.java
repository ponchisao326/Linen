package com.victorgponce.linen.entities.mixin.indexed_player_lookup;

import com.victorgponce.linen.entities.IndexedPlayers;
import com.victorgponce.linen.entities.PlayerIndex;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EntityGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.UUID;

// Paper patch 0304 Optimise EntityGetter getPlayerByUUID in ServerLevel
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin implements EntityGetter, IndexedPlayers {

    @Unique
    private final PlayerIndex<ServerPlayer> linen$playerIndex = new PlayerIndex<>(ServerPlayer::getUUID);

    @Override
    public PlayerIndex<ServerPlayer> linen$playerIndex() {
        return this.linen$playerIndex;
    }

    @Override
    public Player getPlayerByUUID(UUID uuid) {
        return this.linen$playerIndex.find(uuid);
    }
}
