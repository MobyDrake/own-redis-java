package com.mobydrake;

import com.mobydrake.resp.RespValue;
import com.mobydrake.resp.RespValue.BulkStringResp;

import java.util.concurrent.TimeUnit;

public sealed interface Command {

    record PING(RespValue value) implements Command {

        private static final RespValue.StringResp VALUE = new RespValue.StringResp("PONG");

        public PING() {
            this(VALUE);
        }
    }

    record ECHO(BulkStringResp value) implements Command {
    }

    record SET(BulkStringResp key,
               BulkStringResp value,
               Argument argument) implements Command {

        enum Args {
            EX(TimeUnit.SECONDS),
            PX(TimeUnit.MILLISECONDS);

            private final TimeUnit timeUnit;

            Args(TimeUnit timeUnit) {
                this.timeUnit = timeUnit;
            }

            public TimeUnit getTimeUnit() {
                return timeUnit;
            }
        }
    }

    record GET(BulkStringResp key) implements Command {
    }

    record Argument(String name, Integer value) {

    }
}