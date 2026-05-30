package protocol;
public class Response {
    private final boolean success;
    private final String message;

    private Response(boolean success, String message) {
        this.success = success;
        this.message = sanitize(message);
    }

    public static Response ok(String message) {
        return new Response(true, message);
    }

    public static Response error(String message) {
        return new Response(false, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return message;
    }

    private static String sanitize(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "ERROR: Empty response";
        }
        return text.replace('\n', ' ').replace('\r', ' ').trim();
    }
}
