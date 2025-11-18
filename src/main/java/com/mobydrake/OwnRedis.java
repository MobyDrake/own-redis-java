package com.mobydrake;

import com.mobydrake.command.CommandParser;
import com.mobydrake.resp.RespValue;

import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class OwnRedis {

    private static final RespValue.StringResp OK_RESP = new RespValue.StringResp("OK");

    private final Storage storage = new Storage();
    private final CommandParser commandParser = new CommandParser();

    public RespValue execute(String inputLine) {
        Command command = commandParser.parseCommand(inputLine);
        RespValue response = executeCommand(command);
        return response;
    }

    private void sendError(DataOutputStream output) {
        try {
            output.write("Incorrect command".getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String getCommand(final RespValue resp) {
        return switch (resp) {
            case RespValue.StringResp str -> str.value().replace("\uFEFF", "").toUpperCase();
            case RespValue.BulkStringResp bulkString -> {
                String value = Objects.toString(bulkString.value(), "");
                String[] split = value.split(" ");
                yield split.length == 0 ? "" : split[0].replace("\uFEFF", "").toUpperCase();
            }
            case RespValue.ArrayResp(var values) -> !values.isEmpty() ? getCommand(values.getFirst()) : "";
            case null, default -> "";
        };
    }

    private RespValue executeCommand(Command command) {
        RespValue response;
        switch (command) {
            case Command.ERR(String message) -> {
                response = new RespValue.ErrResp(message);
            }
            case Command.PING _ -> {
                response = new RespValue.StringResp("PONG");
            }
            case Command.ECHO(String value) -> {
                response = new RespValue.BulkStringResp(value);
            }
            case Command.SET(String key, String value, Command.SET.Argument argument) -> {
                if (argument != null) {
                    storage.set(key, value, argument.expiry().getTimeUnit(), argument.value());
                } else {
                    storage.set(key, value);
                }
                response = new RespValue.StringResp("OK");
            }
            case Command.GET(String key) -> {
                String value = storage.get(key);
                response = new RespValue.BulkStringResp(value);
            }
            case Command.RPUSH(String listName, List<String> elements) -> {
                int listSize = storage.putList(listName, elements);
                response = new RespValue.IntResp(listSize);
            }
            case Command.LRANGE(String listName, int startIndex, int stopIndex) -> {
                List<RespValue> list = storage.getList(listName, startIndex, stopIndex)
                        .stream()
                        .map(RespValue.BulkStringResp::new)
                        .collect(Collectors.toList());
                response = new RespValue.ArrayResp(list);
            }
            case Command.LPUSH(String listName, List<String> inputElements) -> {
                int listSize = storage.pushList(listName, inputElements);
                response = new RespValue.IntResp(listSize);
            }
            case Command.LLEN(String listName) -> {
                int listSize = storage.getList(listName).size();
                response = new RespValue.IntResp(listSize);
            }
            case Command.LPOP(String listName, int number) -> {
                if (number > 1) {
                    List<RespValue> list = IntStream.rangeClosed(1, number)
                            .mapToObj(_ -> storage.pop(listName))
                            .map(RespValue.BulkStringResp::new)
                            .collect(Collectors.toList());
                    response = new RespValue.ArrayResp(list);
                } else {
                    String value = storage.pop(listName);
                    response = new RespValue.BulkStringResp(value);
                }
            }
        }
        return response;
    }
}
