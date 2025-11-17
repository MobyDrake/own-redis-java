package com.mobydrake.command;

import com.mobydrake.Command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class CommandParser {

    public Command parseCommand(final String line) {
        List<String> lineArgs = parseLine(line);
        if (lineArgs.isEmpty()) {
            return new Command.ERR("Syntax error");
        }
        String commandName = lineArgs.getFirst().toUpperCase();
        List<String> args = lineArgs.subList(1, lineArgs.size());
        return CommandType.getByName(commandName)
                          .map(commandType -> getCommand(commandType, args))
                          .orElseGet(() -> new Command.ERR("Unsupported command"));
    }

    private Command getCommand(CommandType type, List<String> args) {
        Command command;
        switch (type) {
            case PING -> command = new Command.PING();
            case ECHO -> {
                command = args.size() != 1
                        ? new Command.ERR("Syntax error: incorrect args count")
                        : new Command.ECHO(args.getFirst());
            }
            case SET -> {
                command = getSetCommand(args);
            }
            case GET -> {
                command = args.size() != 1
                        ? new Command.ERR("Syntax error: incorrect args count")
                        : new Command.GET(args.getFirst());
            }
            case RPUSH -> {
                command = getRpushCommand(args);
            }
            case LRANGE -> {
                command = getLrangeCommand(args);
            }
            case LPUSH -> {
                command = getLpushCommand(args);
            }
            default -> command = new Command.ERR("Unsupported command");
        }
        return command;
    }

    private Command getLpushCommand(List<String> args) {
        if (args.size() < 2) {
            return new Command.ERR("Syntax error: incorrect args count");
        }
        String key = args.getFirst();
        List<String> elements = args.stream().skip(1).toList();
        return new Command.LPUSH(key, elements);
    }

    private Command getSetCommand(List<String> args) {
        if (args.size() != 2 && args.size() != 4) {
            return new Command.ERR("Syntax error: incorrect args count");
        }
        String key = args.getFirst();
        String value = args.get(1);
        //todo: remove null ? use collection : Command.Argument.EMPTY
        Command.SET.Argument commandArg = null;
        if (args.size() == 4) {
            Command.SET.Expiry expiry = Command.SET.Expiry.valueOf(args.get(2).toUpperCase());
            Integer argValue = Integer.valueOf(args.get(3));
            commandArg = new Command.SET.Argument(expiry, argValue);
        }
        return new Command.SET(key, value, commandArg);
    }

    private Command getRpushCommand(List<String> args) {
        if (args.size() < 2) {
            return new Command.ERR("Syntax error: incorrect args count");
        }
        String key = args.getFirst();
        List<String> elements = args.stream().skip(1).toList();
        return new Command.RPUSH(key, elements);
    }

    private Command getLrangeCommand(List<String> args) {
        if (args.size() != 3) {
            return new Command.ERR("Syntax error: incorrect args count");
        }
        try {
            String listName = args.getFirst();
            int startIndex = Integer.parseInt(args.get(1));
            int stopIndex = Integer.parseInt(args.get(2));
            return new Command.LRANGE(listName, startIndex, stopIndex);
        } catch (NumberFormatException e) {
            return new Command.ERR("Syntax error: start and end must be number");
        }
    }

    private List<String> parseLine(final String line) {
        String[] args = line.split(" ");
        List<String> result = new ArrayList<>();
        boolean findEndQuote = false;
        StringBuilder quotedWordBuilder = new StringBuilder();
        for (String arg : args) {
            if (findEndQuote) {
                if (arg.endsWith("\"")) {
                    quotedWordBuilder.append(arg, 0, arg.length() - 1);
                    result.add(quotedWordBuilder.toString());
                    quotedWordBuilder.setLength(0);
                    findEndQuote = false;
                } else {
                    quotedWordBuilder.append(arg);
                }
            } else {
                if (arg.startsWith("\"")) {
                    if (arg.endsWith("\"")) {
                        result.add(arg.substring(1, arg.length() - 1));
                    } else {
                        findEndQuote = true;
                        quotedWordBuilder.append(arg, 1, arg.length()).append(" ");
                    }
                } else {
                    result.add(arg);
                }
            }
        }
        if (findEndQuote) {
            throw new RuntimeException("Syntax error");
        }
        return result;
    }

    enum CommandType {
        PING,
        ECHO,
        SET,
        GET,
        RPUSH,
        LRANGE,
        LPUSH;

        static Optional<CommandType> getByName(String name) {
            String str = name.toUpperCase();
            return Arrays.stream(CommandType.values())
                    .filter(type -> type.name().equals(str))
                    .findFirst();
        }
    }
}
