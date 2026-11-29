package com.victorgponce.linen.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.VarInt;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class VarIntsTest {

    @Test
    void matchesVanillaSizesAndBytes() {
        Random random = new Random(42L);
        IntStream values = IntStream.concat(IntStream.of(0, 1, 127, 128, 16383, 16384, 2097151, 2097152, Integer.MAX_VALUE, -1, Integer.MIN_VALUE), random.ints(20000));
        values.forEach(value -> {
            assertEquals(VarInt.getByteSize(value), VarInts.byteSize(value), "size of " + value);
            assertArrayEquals(bytes(VarInt.write(Unpooled.buffer(), value)), bytes(VarInts.write(Unpooled.buffer(), value)), "bytes of " + value);
        });
    }

    private static byte[] bytes(ByteBuf buffer) {
        byte[] content = new byte[buffer.readableBytes()];
        buffer.readBytes(content);
        return content;
    }
}
