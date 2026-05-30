package protocol;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Command {
    private final CommandType type;
    private final String rawInput;
    private final List<String> arguments;
    private final Map<String, String> fields;
    private final String errorMessage;

    private Command(CommandType type, String rawInput, List<String> arguments, Map<String, String> fields, String errorMessage) {
        this.type = type;
        this.rawInput = rawInput == null ? "" : rawInput;
        this.arguments = arguments == null ? Collections.emptyList() : Collections.unmodifiableList(arguments);
        this.fields = fields == null ? Collections.emptyMap() : Collections.unmodifiableMap(new LinkedHashMap<>(fields));
        this.errorMessage = errorMessage;
    }

    public static Command valid(CommandType type, String rawInput, List<String> arguments, Map<String, String> fields) {
        return new Command(type, rawInput, arguments, fields, null);
    }

    public static Command invalid(String rawInput, String errorMessage) {
        return new Command(CommandType.INVALID, rawInput, Collections.emptyList(), Collections.emptyMap(), errorMessage);
    }

    public CommandType getType() { return type; }
    public String getRawInput() { return rawInput; }
    public List<String> getArguments() { return arguments; }
    public Map<String, String> getFields() { return fields; }
    public String getErrorMessage() { return errorMessage; }

    public String arg(int index) {
        return index >= 0 && index < arguments.size() ? arguments.get(index) : "";
    }
}
