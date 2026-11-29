package com.victorgponce.linen.moonrise;

import net.fabricmc.fabric.impl.attachment.AttachmentTargetImpl;
import net.fabricmc.fabric.impl.attachment.sync.AttachmentChange;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.List;

public final class AttachmentInitialSync {

    private AttachmentInitialSync() {
    }

    public static void send(ServerPlayer player, LevelChunk chunk) {
        List<AttachmentChange> changes = new ArrayList<>();
        ((AttachmentTargetImpl) chunk).fabric_computeInitialSyncChanges(player, changes::add);
        if (!changes.isEmpty()) {
            AttachmentChange.partitionAndSendPackets(changes, player);
        }
    }
}
