package com.mobydrake;

import com.mobydrake.resp.RespValue;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

public class OwnRedis {

    private static final RespValue.StringResp OK_RESP = new RespValue.StringResp("OK");

    private final Storage storage = new Storage();

    public void handledClient(Socket clientSocket) {
        try (clientSocket;
             BufferedReader input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             DataOutputStream output = new DataOutputStream(clientSocket.getOutputStream())) {

            System.out.println("start read command");
            final String inputLine = input.readLine();
            Command command = parseCommand(inputLine);
            switch (command) {
                case Command.ECHO(RespValue value) -> {
                    output.write(value.covertToRespBytes());
                }
                case Command.GET(RespValue key) -> {
                    String string = storage.get(key.valueToString());
                    RespValue value = string != null ? new RespValue.BulkStringResp(string) : new RespValue.NullResp();
                    output.write(value.covertToRespBytes());
                }
                case Command.PING(RespValue value) -> {
                    output.write(value.covertToRespBytes());
                }
                case Command.SET(RespValue key,
                                 RespValue value,
                                 Command.Argument argument) -> {
                    if (argument == null) {
                        storage.set(key.valueToString(), value.valueToString());
                    } else {
                        Command.SET.Args arg = Command.SET.Args.valueOf(argument.name());
                        Integer argValue = argument.value();
                        storage.set(key.valueToString(), value.valueToString(), argValue, arg.getTimeUnit());
                    }
                    output.write(OK_RESP.covertToRespBytes());
                }
            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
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

    private Command parseCommand(final String line) {
        String[] lineArg = line.split(" ");
        if (lineArg.length == 0) {
            throw new RuntimeException();
        }
        String command = lineArg[0].toUpperCase();
        return switch (command) {
            case "PING" -> new Command.PING();
            case "ECHO" -> {
                String value = Arrays.stream(lineArg, 1, lineArg.length).collect(Collectors.joining());
                yield new Command.ECHO(new RespValue.BulkStringResp(value));
            }
            case "SET" -> {
                RespValue.BulkStringResp key = new RespValue.BulkStringResp(lineArg[1]);
                RespValue.BulkStringResp value = new RespValue.BulkStringResp(lineArg[2]);
                Command.Argument commandArg = null;
                if (lineArg.length == 5) {
                    String nameArgument = lineArg[3].toUpperCase();
                    Integer argValue = Integer.valueOf(lineArg[4]);
                    commandArg = new Command.Argument(nameArgument, argValue);
                }
                yield new Command.SET(key, value, commandArg);
            }
            case "GET" -> {
                RespValue.BulkStringResp key = new RespValue.BulkStringResp(lineArg[1]);
                yield new Command.GET(key);
            }
            case null, default -> throw new RuntimeException();
        };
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

}
