package protocol;
import common.ConsoleLogger;
import common.ILogger;
import dao.IDataAccess;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import util.PasswordEncryptor;

public class CommandDispatcher {
    private final IDataAccess dataAccess;
    private final ILogger logger;

    public CommandDispatcher(IDataAccess dataAccess, ILogger logger) {
        if (dataAccess == null) {
            throw new IllegalArgumentException("dataAccess cannot be null");
        }
        this.dataAccess = dataAccess;
        this.logger = logger == null ? new ConsoleLogger() : logger;
    }

    public Response execute(Command cmd, Session session) {
        if (cmd == null) {
            return Response.error("ERROR: Missing command");
        }
        if (session == null) {
            return Response.error("ERROR: Missing session");
        }
        if (cmd.getType() == CommandType.INVALID) {
            logger.warn(session.getClientIP(), cmd.getErrorMessage());
            return Response.error(cmd.getErrorMessage());
        }

        switch (cmd.getType()) {
            case LOGIN:
                return login(cmd, session);
            case LOGOUT:
                session.logout();
                logger.info(session.getClientIP(), "Logged out");
                return Response.ok("SUCCESS: Logged out");
            case QUERY:
                return query(cmd, session);
            case ADD:
                return add(cmd, session);
            case UPDATE:
                return update(cmd, session);
            case DELETE:
                return delete(cmd, session);
            case HELP:
                return Response.ok(helpText());
            case PING:
                return Response.ok("PONG");
            default:
                return Response.error("ERROR: Unsupported command");
        }
    }

    private Response login(Command cmd, Session session) {
        String username = cmd.arg(0);
        String encryptedPassword = cmd.arg(1);
        String password = decodePassword(encryptedPassword);
        if ("admin".equals(username) && "admin123".equals(password)) {
            session.loginAsAdmin(username);
            logger.info(session.getClientIP(), "Admin login success");
            return Response.ok("SUCCESS");
        }
        if (!username.trim().isEmpty() && !password.trim().isEmpty()) {
            session.loginAsUser(username);
            logger.info(session.getClientIP(), "User login success: " + username);
            return Response.ok("SUCCESS: User logged in");
        }
        logger.warn(session.getClientIP(), "Login failed");
        return Response.error("ERROR: Invalid username or password");
    }


    private String decodePassword(String rawPassword) {
        if (rawPassword != null && rawPassword.matches("[0-9a-fA-F]+") && rawPassword.length() % 2 == 0) {
            return PasswordEncryptor.decrypt(rawPassword);
        }
        return rawPassword;
    }

    private Response query(Command cmd, Session session) {
        String field = cmd.arg(0).toUpperCase(Locale.ROOT);
        String identifier;
        if (field.equals("ALL")) {
            identifier = "ALL";
        } else {
            identifier = field + " " + joinArgs(cmd, 1);
        }
        String result = dataAccess.query(identifier);
        logger.info(session.getClientIP(), "Query: " + identifier);
        if (result == null || result.trim().isEmpty()) {
            return Response.error("ERROR: No matching course found");
        }
        return Response.ok(result);
    }

    private Response add(Command cmd, Session session) {
        if (!session.isAdmin()) {
            logger.warn(session.getClientIP(), "Rejected ADD because user is not admin");
            return Response.error("ERROR: Permission denied. Please LOGIN admin admin123 first");
        }
        Map<String, String> updates = new LinkedHashMap<>(cmd.getFields());
        String code = updates.get("code");
        boolean ok = dataAccess.update(code, updates);
        logger.info(session.getClientIP(), "ADD " + code + " result=" + ok);
        return ok ? Response.ok("SUCCESS: Course added or replaced") : Response.error("ERROR: Add failed");
    }

    private Response update(Command cmd, Session session) {
        if (!session.isAdmin()) {
            logger.warn(session.getClientIP(), "Rejected UPDATE because user is not admin");
            return Response.error("ERROR: Permission denied. Please LOGIN admin admin123 first");
        }

        String code = cmd.arg(0);
        Map<String, String> updates = new LinkedHashMap<>(cmd.getFields());
        if (updates.isEmpty()) {
            String field = cmd.arg(1).toLowerCase(Locale.ROOT);
            String value = joinArgs(cmd, 2);
            if (value.trim().isEmpty()) {
                return Response.error("ERROR: UPDATE value cannot be empty");
            }
            updates.put(field, value);
        }

        boolean ok = dataAccess.update(code, updates);
        logger.info(session.getClientIP(), "UPDATE " + code + " result=" + ok);
        return ok ? Response.ok("SUCCESS: Course updated") : Response.error("ERROR: Update failed or course not found");
    }

    private Response delete(Command cmd, Session session) {
        if (!session.isAdmin()) {
            logger.warn(session.getClientIP(), "Rejected DELETE because user is not admin");
            return Response.error("ERROR: Permission denied. Please LOGIN admin admin123 first");
        }
        Map<String, String> updates = new LinkedHashMap<>();
        updates.put("deleted", "true");
        boolean ok = dataAccess.update(cmd.arg(0), updates);
        logger.info(session.getClientIP(), "DELETE " + cmd.arg(0) + " result=" + ok);
        return ok ? Response.ok("SUCCESS: Course deleted") : Response.error("ERROR: Delete failed or course not found");
    }

    private String joinArgs(Command cmd, int startIndex) {
        StringBuilder builder = new StringBuilder();
        for (int i = startIndex; i < cmd.getArguments().size(); i++) {
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(cmd.arg(i));
        }
        return builder.toString();
    }

    private String helpText() {
        return "HELP: LOGIN <user> <pass>; QUERY CODE <code>; QUERY INSTRUCTOR <name>; QUERY SEMESTER <semester>; QUERY CLASSROOM <room>; QUERY TIME <time>; UPDATE <code> <field> <value>; ADD code=<code> title=<title>; DELETE <code>; LOGOUT; PING";
    }
}
