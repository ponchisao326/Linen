package com.victorgponce.linen.io.mixin.incremental_player_autosave;

import com.victorgponce.linen.io.SaveTracked;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

// Paper patch 1030 Incremental chunk and player saving in ServerPlayer
@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin implements SaveTracked {

    @Unique
    private long linen$lastSaveTick = -1;

    @Override
    public long linen$lastSaveTick() {
        return this.linen$lastSaveTick;
    }

    @Override
    public void linen$markSaved(long tick) {
        this.linen$lastSaveTick = tick;
    }
}
