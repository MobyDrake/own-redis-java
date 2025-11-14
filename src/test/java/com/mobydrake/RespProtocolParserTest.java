package com.mobydrake;

import com.mobydrake.resp.RespProtocolParser;
import com.mobydrake.resp.RespValue;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class RespProtocolParserTest {

    @Test
    void parseInt() {
        RespValue.IntResp expectedValue = new RespValue.IntResp(35);
        ByteBuffer byteBuffer = ByteBuffer.wrap(expectedValue.convertToRespString().getBytes(StandardCharsets.UTF_8));
        RespValue resp = RespProtocolParser.parse(byteBuffer);
        assertThat(resp).isInstanceOf(RespValue.IntResp.class);
        if (resp instanceof RespValue.IntResp(var value)) {
            AssertionsForClassTypes.assertThat(value).isEqualTo(expectedValue.value());
        }
    }

    @Test
    void parseSimpleString() {
        RespValue.StringResp expectedValue = new RespValue.StringResp("PING");
        ByteBuffer byteBuffer = ByteBuffer.wrap(expectedValue.convertToRespString().getBytes(StandardCharsets.UTF_8));
        RespValue resp = RespProtocolParser.parse(byteBuffer);
        assertThat(resp).isInstanceOf(RespValue.StringResp.class);
        if (resp instanceof RespValue.StringResp(var value)) {
            assertThat(value).isEqualTo(expectedValue.value());
        }
    }

    @Test
    void parseRespBulkString() {
        RespValue.BulkStringResp expected = new RespValue.BulkStringResp("blueberry and orange");
        ByteBuffer byteBuffer = ByteBuffer.wrap(expected.convertToRespString().getBytes(StandardCharsets.UTF_8));
        RespValue resp = RespProtocolParser.parse(byteBuffer);
        assertThat(resp).isInstanceOf(RespValue.BulkStringResp.class);
        if (resp instanceof RespValue.BulkStringResp(var value)) {
            assertThat(value).isEqualTo(expected.value());
        }
    }

    @Test
    void decodeRespArray() {
        RespValue.ArrayResp expectedResp = new RespValue.ArrayResp(List.of(
                new RespValue.BulkStringResp("hello"),
                new RespValue.BulkStringResp("world"),
                new RespValue.BulkStringResp("mangos"),
                new RespValue.BulkStringResp("apples")
        ));
        ByteBuffer byteBuffer = ByteBuffer.wrap(expectedResp.convertToRespString().getBytes(StandardCharsets.UTF_8));
        RespValue actualResp = RespProtocolParser.parse(byteBuffer);
        assertThat(actualResp).isInstanceOf(RespValue.ArrayResp.class);
        assertThat(actualResp).isEqualTo(expectedResp);
    }

    @Test
    void decode() {
//        String expectedValue = "*2\r\n$4\r\nECHO\r\n$3\r\nhey\r\n";
//        byte[] input = new byte[]{-17, -69, -65, 42, 50, 92, 114, 92, 110, 36, 52, 92, 114, 92, 110, 69, 67, 72, 79, 92, 114, 92, 110, 36, 51, 92, 114, 92, 110, 104, 101, 121, 92, 114, 92, 110, 13, 10 };
//        byte[] input2 = expectedValue.getBytes();
//        ByteBuffer byteBuffer = ByteBuffer.wrap(input);
//        String string = new String(input, 3, input.length - 3, StandardCharsets.UTF_8);
//        byte[] input3 = string.getBytes(StandardCharsets.UTF_8);
//
//        Resp resp = RespParser.decode(byteBuffer);
//        assertThat(resp).isInstanceOf(ArrayResp.class);
//        assertThat(resp.getValue()).isInstanceOf(String.class)
//                                   .isEqualTo(expectedValue);
    }

    private String getChar(final byte b) {
        char ch = (char) b;
        return String.valueOf(ch);
    }
}