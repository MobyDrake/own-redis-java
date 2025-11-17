package com.mobydrake.resp;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public sealed interface RespValue {

    String convertToRespString();

    default byte[] covertToRespBytes() {
        return convertToRespString().getBytes(StandardCharsets.UTF_8);
    }

    record IntResp(long value) implements RespValue {

        @Override
        public String convertToRespString() {
            return ":" + value + "\r\n";
        }
    }

    record StringResp(String value) implements RespValue {

        @Override
        public String convertToRespString() {
            return "+" + value;
        }
    }

    record BulkStringResp(String value) implements RespValue {

        @Override
        public String convertToRespString() {
            return value != null
                    ? "$%d\r\n%s\r\n".formatted(value.length(), value)
                    : "$-1\r\n";
        }
    }

    record ArrayResp(List<RespValue> value) implements RespValue {

        public ArrayResp(String... elements) {
            List<RespValue> list = Arrays.stream(elements).map(el -> (RespValue) new BulkStringResp(el)).toList();
            this(list);
        }

        @Override
        public String convertToRespString() {
            return "*%d\r\n%s".formatted(value.size(), value.stream().map(RespValue::convertToRespString).collect(Collectors.joining()));
        }
    }

    record NullResp() implements RespValue {

        @Override
        public String convertToRespString() {
            return "_\r\n";
        }
    }

    record ErrResp(String message) implements RespValue {

        public ErrResp(String message) {
            this.message = "ERR " + message;
        }

        @Override
        public String convertToRespString() {
            return "-" + message + "\r\n";
        }
    }
}
