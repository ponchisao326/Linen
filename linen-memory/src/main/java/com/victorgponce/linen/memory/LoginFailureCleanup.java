package com.victorgponce.linen.memory;

import com.victorgponce.linen.memory.mixin.login_failure_cleanup.PlayerListAccessor;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Function;

public final class LoginFailureCleanup {

    private LoginFailureCleanup() {
    }

    public static void release(PlayerList playerList, ServerPlayer player) {
        UUID id = player.getUUID();
        releaseUnlessShared(player, id, playerList.getPlayers(), ServerPlayer::getUUID, () -> {
            PlayerAdvancements advancements = player.getAdvancements();
            advancements.stopListening();
            PlayerListAccessor accessor = (PlayerListAccessor) playerList;
            accessor.linen$advancements().remove(id, advancements);
            accessor.linen$stats().remove(id, player.getStats());
        });
    }

    public static <P> boolean releaseUnlessShared(P failed, UUID id, Collection<? extends P> online, Function<? super P, UUID> idOf, Runnable release) {
        for (P player : online) {
            if (player != failed && id.equals(idOf.apply(player))) {
                return false;
            }
        }
        release.run();
        return true;
    }
}
