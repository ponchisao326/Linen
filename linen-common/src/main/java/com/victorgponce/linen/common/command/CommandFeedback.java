package com.victorgponce.linen.common.command;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class CommandFeedback {

    private CommandFeedback() {
    }

    public static void send(CommandSourceStack source, Component message) {
        if (source.getEntity() instanceof ServerPlayer player) {
            player.sendSystemMessage(message);
            return;
        }
        source.sendSuccess(() -> message, false);
    }
}
