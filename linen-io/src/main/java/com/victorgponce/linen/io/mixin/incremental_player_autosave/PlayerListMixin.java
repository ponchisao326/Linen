package com.victorgponce.linen.io.mixin.incremental_player_autosave;

import com.victorgponce.linen.io.PlayerSaver;
import com.victorgponce.linen.io.SaveTracked;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 1030 Incremental chunk and player saving in PlayerList
@Mixin(PlayerList.class)
abstract class PlayerListMixin implements PlayerSaver {

    @Shadow
    @Final
    private MinecraftServer server;

    @Shadow
    protected abstract void save(ServerPlayer player);

    @Override
    public void linen$save(ServerPlayer player) {
        this.save(player);
    }

    @Inject(method = "save", at = @At("HEAD"))
    private void linen$rememberSaveTick(ServerPlayer player, CallbackInfo ci) {
        ((SaveTracked) player).linen$markSaved(this.server.getTickCount());
    }
}
