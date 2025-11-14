package com.mobydrake;

import java.util.List;
import java.util.concurrent.TimeUnit;

public sealed interface Command {

    record ERR(String message) implements Command {}

    record PING(String value) implements Command {

        private static final String VALUE = "PONG";

        public PING() {
            this(VALUE);
        }
    }

    record ECHO(String value) implements Command {
    }

    record SET(String key,
               String value,
               Argument argument) implements Command {

        public record Argument(SET.Expiry expiry, Integer value) {}

        public enum Expiry {
            EX(TimeUnit.SECONDS),
            PX(TimeUnit.MILLISECONDS);

            private final TimeUnit timeUnit;

            Expiry(TimeUnit timeUnit) {
                this.timeUnit = timeUnit;
            }

            public TimeUnit getTimeUnit() {
                return timeUnit;
            }
        }
    }

    record GET(String key) implements Command {
    }

    record RPUSH(String key, List<String> elements) implements Command {}

    record LRANGE(String listName,
                  int startIndex,
                  int stopIndex) implements Command {}

}