package com.victorgponce.linen.network;

import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.message.LinenMessages;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.PacketListener;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.game.GamePacketTypes;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;

// Paper patch 0612 Add packet limiter config in Connection
public final class PacketLimiter {

    private static final String KICK_MESSAGE = "network.packet-limiter.kick";

    private PacketLimiter() {
    }

    public static boolean admit(PacketRateLimiter limiter, Connection connection, PacketListener listener, Packet<?> packet) {
        if (listener.protocol() != ConnectionProtocol.PLAY) {
            return true;
        }
        PacketType<?> type = packet.type();
        PacketRateLimiter.Verdict verdict = limiter.accept(allPackets(), type, limitFor(type), System.nanoTime());
        if (verdict == PacketRateLimiter.Verdict.KICK) {
            kick(connection, listener, type);
        }
        return verdict == PacketRateLimiter.Verdict.PASS;
    }

    private static PacketLimit allPackets() {
        return new PacketLimit(NetworkFeatures.PACKET_LIMIT_INTERVAL.get(), NetworkFeatures.PACKET_LIMIT_MAX_RATE.get(), true);
    }

    private static PacketLimit limitFor(PacketType<?> type) {
        if (!GamePacketTypes.SERVERBOUND_PLACE_RECIPE.equals(type)) {
            return null;
        }
        return new PacketLimit(NetworkFeatures.PLACE_RECIPE_LIMIT_INTERVAL.get(), NetworkFeatures.PLACE_RECIPE_LIMIT_MAX_RATE.get(), NetworkFeatures.PLACE_RECIPE_LIMIT_KICK.get());
    }

    private static void kick(Connection connection, PacketListener listener, PacketType<?> type) {
        Linen.LOGGER.warn("{} kicked for packet spamming {}", ownerName(connection, listener), type.id());
        Component reason = LinenMessages.get(KICK_MESSAGE);
        connection.send(new ClientboundDisconnectPacket(reason), PacketSendListener.thenRun(() -> connection.disconnect(reason)), true);
        connection.setReadOnly();
    }

    private static String ownerName(Connection connection, PacketListener listener) {
        if (listener instanceof ServerCommonPacketListenerImpl common) {
            return common.getOwner().getName();
        }
        return connection.getLoggableAddress(false);
    }
}
