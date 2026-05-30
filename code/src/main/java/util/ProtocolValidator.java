package util;

public class ProtocolValidator {
    public static boolean isValidQuery(String req) {
        return req != null && req.startsWith("QUERY ");
    }

    public static boolean isValidLogin(String req) {
        return req != null && req.startsWith("LOGIN ") && req.trim().split("\\s+").length == 3;
    }

    public static boolean isValidUpdate(String req) {
        return req != null && req.startsWith("UPDATE ") && req.trim().split("\\s+").length >= 3;
    }

    public static boolean isValidAdd(String req) {
        return req != null && req.startsWith("ADD ");
    }

    public static boolean isValidDelete(String req) {
        return req != null && req.startsWith("DELETE ");
    }
}
