package com.mobydrake.parser;

import com.mobydrake.resp.RespValue;
import com.mobydrake.resp.RespValue.ArrayResp;
import com.mobydrake.resp.RespValue.BulkStringResp;
import com.mobydrake.resp.RespValue.IntResp;
import com.mobydrake.resp.RespValue.StringResp;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class RespProtocolParser {

    public static final byte INT_CHAR = ':';
    public static final byte STRING_CHAR = '+';
    public static final byte BULK_CHAR = '$';
    public static final byte ARRAY_CHAR = '*';

    private static final byte[] CRLF = "\r\n".getBytes(StandardCharsets.UTF_8);

    public static RespValue parse(ByteBuffer byteBuffer) {
        if (byteBuffer.remaining() <= 0) {
            return null;
        }
        byte nextChar = byteBuffer.get();
        return switch (nextChar) {
            case INT_CHAR -> readIntResp(byteBuffer);
            case STRING_CHAR -> readSimpleStringResp(byteBuffer);
            case BULK_CHAR -> readBulkString(byteBuffer);
            case ARRAY_CHAR -> readArray(byteBuffer);
            default -> throw new RuntimeException("Unknown resp protocol: " + (char) nextChar);
        };
    }

    private static long readLong(ByteBuffer byteBuffer) {
        int availableBytes = byteBuffer.remaining();
        long value = 0;
        if (availableBytes > 0) {
            for (int i = 0; i < availableBytes; i++) {
                int b = byteBuffer.get();
                if (b == CRLF[0]) {
                    if (byteBuffer.get() != CRLF[1]) {
                        throw new RuntimeException("Unexpected next char");
                    }
                    break;
                } else {
                    //todo: how?
                    value = value * 10 + b - '0';
                }
            }
        }
        return value;
    }

    private static String readString(ByteBuffer byteBuffer) {
        int availableBytes = byteBuffer.remaining();
        String result = null;
        if (availableBytes > 0) {
            int idx = 0;
            byte[] value = new byte[availableBytes];
            for (int i = 0; i < availableBytes; i++) {
                byte b = byteBuffer.get();
                if (b == CRLF[0]) {
                    if (byteBuffer.get() != CRLF[1]) {
                        throw new RuntimeException("Unexpected next char");
                    }
                    break;
                } else {
                    value[idx++] = b;
                }
            }
            result = new String(value, 0, idx, StandardCharsets.UTF_8);
        }
        System.out.println("Parser read string: " + result);
        return result;
    }

    //:[<+|->]<value>\r\n
    private static IntResp readIntResp(ByteBuffer byteBuffer) {
        return new IntResp(readLong(byteBuffer));
    }

    //+<value>\r\n
    private static StringResp readSimpleStringResp(ByteBuffer byteBuffer) {
        return new StringResp(readString(byteBuffer));
    }

    //$<length>\r\n<data>\r\n
    private static BulkStringResp readBulkString(ByteBuffer byteBuffer) {
        int availableBytes = byteBuffer.remaining();
        String result = null;
        if (availableBytes > 0) {
            int length = (int) readLong(byteBuffer);
            byte[] value = new byte[length];
            byteBuffer.get(value, 0, length);
            int readable = byteBuffer.position() + 2;
            byteBuffer.position(readable);
            result = new String(value, 0, length, StandardCharsets.UTF_8);
        }
        return new BulkStringResp(result);
    }

    //*<number-of-elements>\r\n<element-1>...<element-n>
    private static ArrayResp readArray(ByteBuffer byteBuffer) {
        int availableBytes = byteBuffer.remaining();
        List<RespValue> respValues = new ArrayList<>();
        if (availableBytes > 0) {
            int countElement = (int) readLong(byteBuffer);
            for (int i = 0; i < countElement; i++) {
                RespValue respElem = parse(byteBuffer);
                respValues.add(respElem);
            }
        }
        return new ArrayResp(respValues);
    }

}
