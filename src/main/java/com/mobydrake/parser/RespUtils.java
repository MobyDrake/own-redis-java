package com.mobydrake.parser;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Deque;

public class RespUtils {

    public static final byte[] CRLF = "\r\n".getBytes(StandardCharsets.UTF_8);

    public static ByteBuffer buffer(Deque<ByteBuffer> out, int size) {
        if (!out.isEmpty()) {
            ByteBuffer last = out.peekLast();
            if (last.remaining() >= size) {
                return last;
            }
        }
        ByteBuffer newBuffer = ByteBuffer.allocate(Math.max(1460, size));
        out.add(newBuffer);
        return newBuffer;
    }

    public static byte[] longToByteArray(long value) {
        return Long.toString(value).getBytes(StandardCharsets.UTF_8);
    }

    public static ByteBuffer collect(Deque<ByteBuffer> buffers, int size) {
        if (!buffers.isEmpty()) {
            ByteBuffer last = buffers.peekLast();
            if (last.remaining() >= size) {
                return last;
            }
        }
        ByteBuffer newBuffer = ByteBuffer.allocate(Math.max(1460, size));
        buffers.add(newBuffer);
        return newBuffer;
    }
}
