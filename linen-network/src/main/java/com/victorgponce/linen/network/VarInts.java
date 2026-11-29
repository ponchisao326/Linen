package com.victorgponce.linen.network;

import io.netty.buffer.ByteBuf;

// Paper patch 0896 Optimize VarInts in VarInt
public final class VarInts {

    private static final int[] EXACT_BYTE_LENGTHS = exactByteLengths();
    private static final int ONE_BYTE_MASK = 0xFFFFFFFF << 7;
    private static final int TWO_BYTE_MASK = 0xFFFFFFFF << 14;
    private static final int DATA_BITS = 0x7F;
    private static final int CONTINUATION_BIT = 0x80;

    private VarInts() {
    }

    public static int byteSize(int value) {
        return EXACT_BYTE_LENGTHS[Integer.numberOfLeadingZeros(value)];
    }

    public static ByteBuf write(ByteBuf buffer, int value) {
        if ((value & ONE_BYTE_MASK) == 0) {
            buffer.writeByte(value);
        } else if ((value & TWO_BYTE_MASK) == 0) {
            buffer.writeShort((value & DATA_BITS | CONTINUATION_BIT) << 8 | (value >>> 7));
        } else {
            writeLoop(buffer, value);
        }
        return buffer;
    }

    private static void writeLoop(ByteBuf buffer, int value) {
        int remaining = value;
        while ((remaining & -CONTINUATION_BIT) != 0) {
            buffer.writeByte(remaining & DATA_BITS | CONTINUATION_BIT);
            remaining >>>= 7;
        }
        buffer.writeByte(remaining);
    }

    private static int[] exactByteLengths() {
        int[] lengths = new int[33];
        for (int leadingZeros = 0; leadingZeros <= 32; leadingZeros++) {
            lengths[leadingZeros] = (int) Math.ceil((31d - (leadingZeros - 1)) / 7d);
        }
        lengths[32] = 1;
        return lengths;
    }
}
