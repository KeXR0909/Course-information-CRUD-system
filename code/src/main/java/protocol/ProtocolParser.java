package protocol;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProtocolParser {
    private static final Pattern TOKEN_PATTERN = Pattern.compile("\\\"([^\\\"]*)\\\"|'([^']*)'|\\S+");
    private static final Pattern FIELD_PATTERN = Pattern.compile("([A-Za-z][A-Za-z0-9_]*)=(.*)");

    public Command parse(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            return Command.invalid(rawInput, "ERROR: Empty command");
        }

        List<String> tokens = tokenize(rawInput.trim());
        if (tokens.isEmpty()) {
            return Command.invalid(rawInput, "ERROR: Empty command");
        }

        CommandType type = toType(tokens.get(0));
        if (type == CommandType.INVALID) {
            return Command.invalid(rawInput, "ERROR: Unknown command. Type HELP for supported commands");
        }

        List<String> args = new ArrayList<>(tokens.subList(1, tokens.size()));
        Map<String, String> fields = parseFields(args);
        String validationError = validate(type, args, fields);
        if (validationError != null) {
            return Command.invalid(rawInput, validationError);
        }

        return Command.valid(type, rawInput, args, fields);
    }

    private List<String> tokenize(String input) {
        List<String> tokens = new ArrayList<>();
        Matcher matcher = TOKEN_PATTERN.matcher(input);
        while (matcher.find()) {
            if (matcher.group(1) != null) {
                tokens.add(matcher.group(1));
            } else if (matcher.group(2) != null) {
                tokens.add(matcher.group(2));
            } else {
                tokens.add(matcher.group());
            }
        }
        return tokens;
    }

    private Map<String, String> parseFields(List<String> args) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (String arg : args) {
            Matcher matcher = FIELD_PATTERN.matcher(arg);
            if (matcher.matches()) {
                fields.put(matcher.group(1).toLowerCase(Locale.ROOT), matcher.group(2));
            }
        }
        return fields;
    }

    private CommandType toType(String token) {
        try {
            return CommandType.valueOf(token.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return CommandType.INVALID;
        }
    }

    private String validate(CommandType type, List<String> args, Map<String, String> fields) {
        switch (type) {
            case LOGIN:
                return args.size() == 2 ? null : "ERROR: LOGIN format is LOGIN <username> <password>";
            case QUERY:
                return args.size() >= 2 ? null : "ERROR: QUERY format is QUERY <CODE|INSTRUCTOR|SEMESTER|CLASSROOM|TIME> <value>";
            case UPDATE:
                return args.size() >= 3 ? null : "ERROR: UPDATE format is UPDATE <courseCode> <field> <value> or UPDATE <courseCode> field=value";
            case ADD:
                return fields.containsKey("code") ? null : "ERROR: ADD requires at least code=<courseCode>";
            case DELETE:
                return args.size() == 1 ? null : "ERROR: DELETE format is DELETE <courseCode>";
            case LOGOUT:
            case HELP:
            case PING:
                return args.isEmpty() ? null : "ERROR: " + type + " does not accept arguments";
            default:
                return "ERROR: Invalid command";
        }
    }
}
