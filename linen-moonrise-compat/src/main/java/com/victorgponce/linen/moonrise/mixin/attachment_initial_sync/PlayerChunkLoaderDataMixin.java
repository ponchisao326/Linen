package com.victorgponce.linen.moonrise.mixin.attachment_initial_sync;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.moonrise.AttachmentInitialSync;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader$PlayerChunkLoaderData")
abstract class PlayerChunkLoaderDataMixin {

    @WrapOperation(method = "sendChunk", remap = false, at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/server/network/PlayerChunkSender;sendChunk(Lnet/minecraft/server/network/ServerGamePacketListenerImpl;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/LevelChunk;)V"))
    private void linen$syncInitialAttachments(ServerGamePacketListenerImpl connection, ServerLevel level, LevelChunk chunk, Operation<Void> original) {
        original.call(connection, level, chunk);
        AttachmentInitialSync.send(connection.player, chunk);
    }
}
