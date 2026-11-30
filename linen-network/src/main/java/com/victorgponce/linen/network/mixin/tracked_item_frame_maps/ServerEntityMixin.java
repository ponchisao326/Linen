package com.victorgponce.linen.network.mixin.tracked_item_frame_maps;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.network.SeenByHolder;
import com.victorgponce.linen.network.TrackerAudience;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Set;

// Paper patch 0827 Only tick item frames if players can see it in ServerEntity
@Mixin(ServerEntity.class)
abstract class ServerEntityMixin implements SeenByHolder {

    @Unique
    private Set<ServerPlayerConnection> linen$seenBy;

    @Override
    public void linen$setSeenBy(Set<ServerPlayerConnection> seenBy) {
        this.linen$seenBy = seenBy;
    }

    @ModifyExpressionValue(method = "sendChanges", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/decoration/ItemFrame;getItem()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack linen$skipUntrackedFrames(ItemStack framed) {
        return TrackerAudience.nobodyTracks(this.linen$seenBy) ? ItemStack.EMPTY : framed;
    }

    @WrapOperation(method = "sendChanges", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;players()Ljava/util/List;"))
    private List<ServerPlayer> linen$onlyTrackingPlayers(ServerLevel level, Operation<List<ServerPlayer>> original) {
        Set<ServerPlayerConnection> seenBy = this.linen$seenBy;
        if (seenBy == null) {
            return original.call(level);
        }
        return TrackerAudience.players(seenBy, ServerPlayerConnection::getPlayer);
    }
}
