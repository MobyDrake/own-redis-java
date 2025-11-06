package com.mobydrake.resp;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public sealed interface RespValue {

    String valueToString();

    String convertToRespString();

    default byte[] covertToRespBytes() {
        return convertToRespString().getBytes(StandardCharsets.UTF_8);
    }

    record IntResp(long value) implements RespValue {
        @Override
        public String valueToString() {
            return String.valueOf(value);
        }

        @Override
        public String convertToRespString() {
            return ":" + value;
        }
    }

    record StringResp(String value) implements RespValue {
        @Override
        public String valueToString() {
            return value;
        }

        @Override
        public String convertToRespString() {
            return "+" + value;
        }
    }

    record BulkStringResp(String value) implements RespValue {
        @Override
        public String valueToString() {
            return value;
        }

        @Override
        public String convertToRespString() {
            return "$%d\r\n%s\r\n".formatted(value.length(), value);
        }
    }

    record ArrayResp(List<RespValue> value) implements RespValue {

        public String valueToString() {
            return value.stream().map(RespValue::valueToString).collect(Collectors.joining("\r\n"));
        }

        @Override
        public String convertToRespString() {
            return "*%d\r\n%s".formatted(value.size(), value.stream().map(RespValue::convertToRespString).collect(Collectors.joining()));
        }
    }

    record NullResp() implements RespValue {

        private static final String VALUE = "_";

        @Override
        public String valueToString() {
            return VALUE;
        }

        @Override
        public String convertToRespString() {
            return "_\r\n";
        }
    }
}
