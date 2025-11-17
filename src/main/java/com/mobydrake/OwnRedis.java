package com.mobydrake;

import com.mobydrake.command.CommandParser;
import com.mobydrake.resp.RespValue;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class OwnRedis {

    private static final RespValue.StringResp OK_RESP = new RespValue.StringResp("OK");

    private final Storage storage = new Storage();
    private final CommandParser commandParser = new CommandParser();

    public void handledClient(Socket clientSocket) {
        try (clientSocket;
             BufferedReader input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             DataOutputStream output = new DataOutputStream(clientSocket.getOutputStream())) {

            System.out.println("start read command");
            final String inputLine = input.readLine();
            Command command = commandParser.parseCommand(inputLine);
            RespValue response = executeCommand(command);
            output.write(response.covertToRespBytes());
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            throw e;
        } finally {
            System.out.println("Client disconnected");
        }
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
                Deque<String> elements = inputElements.stream()
                        .collect(Collector.of(
                                ArrayDeque::new,
                                ArrayDeque::addFirst,
                                (accumulator, result) -> {
                                    result.addAll(accumulator);
                                    return result;
                                }
                        ));
                int listSize = storage.putList(listName, elements.stream().toList());
                response = new RespValue.IntResp(listSize);
            }
        }
        return response;
    }

}
