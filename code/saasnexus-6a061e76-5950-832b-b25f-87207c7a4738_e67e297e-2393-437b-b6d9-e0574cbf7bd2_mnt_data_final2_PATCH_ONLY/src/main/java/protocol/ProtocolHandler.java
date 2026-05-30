package protocol;

import dao.IDataAccess;
import common.ILogger;
import util.ProtocolValidator;
import util.PasswordEncryptor;
import java.util.Map;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProtocolHandler {
    private final IDataAccess dataAccess;
    private final ILogger logger;
    private final Map<String, String> sessions = new HashMap<>();

    public ProtocolHandler(IDataAccess dataAccess, ILogger logger) {
        this.dataAccess = dataAccess;
        this.logger = logger;
    }

    public String handleInput(String request, String clientIP) {
        if (request == null || request.trim().isEmpty()) {
            return "ERROR: Empty request";
        }

        String trimmedRequest = request.trim();

        if (ProtocolValidator.isValidLogin(trimmedRequest)) {
            return handleLogin(trimmedRequest, clientIP);
        } else if (ProtocolValidator.isValidQuery(trimmedRequest)) {
            return handleQuery(trimmedRequest, clientIP);
        } else if (ProtocolValidator.isValidUpdate(trimmedRequest)) {
            return handleUpdate(trimmedRequest, clientIP);
        } else if (ProtocolValidator.isValidAdd(trimmedRequest)) {
            return handleAdd(trimmedRequest, clientIP);
        } else if (ProtocolValidator.isValidDelete(trimmedRequest)) {
            return handleDelete(trimmedRequest, clientIP);
        }

        logger.warn(clientIP, "Invalid request format: " + trimmedRequest);
        return "ERROR: Invalid request format";
    }

    private String handleLogin(String request, String clientIP) {
        String[] parts = request.split("\\s+");
        String username = parts[1];
        String encryptedPassword = parts[2];
        String password = decodePassword(encryptedPassword);

        if ("admin".equals(username) && "admin123".equals(password)) {
            sessions.put(clientIP, username);
            logger.info(clientIP, "Login successful for user: " + username);
            return "SUCCESS";
        }

        return "ERROR: Invalid username or password";
    }


    private String decodePassword(String rawPassword) {
        if (rawPassword != null && rawPassword.matches("[0-9a-fA-F]+") && rawPassword.length() % 2 == 0) {
            return PasswordEncryptor.decrypt(rawPassword);
        }
        return rawPassword;
    }

    private String handleQuery(String request, String clientIP) {
        String identifier = request.substring(6).trim();
        String result = dataAccess.query(identifier);
        logger.info(clientIP, "Query executed: " + identifier);
        return result;
    }

    private String handleUpdate(String request, String clientIP) {
        String[] parts = request.substring(7).trim().split("\\s+", 2);

        if (parts.length != 2) {
            return "ERROR: Invalid update format";
        }

        String code = parts[0];
        Map<String, String> updates = parseUpdates(parts[1]);

        if (updates.isEmpty()) {
            return "ERROR: No valid updates provided";
        }

        boolean success = dataAccess.update(code, updates);
        return success ? "SUCCESS" : "FAILURE";
    }

    private String handleAdd(String request, String clientIP) {
        Map<String, String> updates = parseUpdates(request.substring(4).trim());
        String code = updates.getOrDefault("code", "");

        if (code.isEmpty()) {
            return "ERROR: Missing course code";
        }

        boolean success = dataAccess.update(code, updates);
        return success ? "SUCCESS" : "FAILURE";
    }

    private String handleDelete(String request, String clientIP) {
        String code = request.substring(7).trim();
        Map<String, String> updates = new HashMap<>();
        updates.put("deleted", "true");
        boolean success = dataAccess.update(code, updates);
        return success ? "SUCCESS" : "FAILURE";
    }

    private Map<String, String> parseUpdates(String text) {
        Map<String, String> updates = new HashMap<>();

        if (!text.contains("=")) {
            String[] parts = text.split("\\s+", 2);
            if (parts.length == 2) {
                updates.put(parts[0].toLowerCase(), parts[1].replace("\"", ""));
            }
            return updates;
        }

        Pattern pattern = Pattern.compile("(\\w+)=([^=]+?)(?=\\s+\\w+=|$)");
        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            updates.put(
                    matcher.group(1).toLowerCase(),
                    matcher.group(2).trim().replace("\"", "")
            );
        }

        return updates;
    }
}
