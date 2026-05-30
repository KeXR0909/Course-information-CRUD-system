package protocol;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    private static final long DEFAULT_TIMEOUT_MINUTES = 30;
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final Duration timeout;

    public SessionManager() {
        this(Duration.ofMinutes(DEFAULT_TIMEOUT_MINUTES));
    }

    public SessionManager(Duration timeout) {
        this.timeout = timeout;
    }

    public Session getOrCreate(String clientIP) {
        String key = normalize(clientIP);
        cleanupExpiredSessions();
        Session session = sessions.computeIfAbsent(key, Session::new);
        session.touch();
        return session;
    }

    public void remove(String clientIP) {
        sessions.remove(normalize(clientIP));
    }

    public int activeSessionCount() {
        cleanupExpiredSessions();
        return sessions.size();
    }

    private void cleanupExpiredSessions() {
        Instant now = Instant.now();
        Iterator<Map.Entry<String, Session>> iterator = sessions.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Session> entry = iterator.next();
            if (Duration.between(entry.getValue().getLastActiveAt(), now).compareTo(timeout) > 0) {
                iterator.remove();
            }
        }
    }

    private String normalize(String clientIP) {
        if (clientIP == null || clientIP.trim().isEmpty()) {
            return "unknown";
        }
        return clientIP.trim();
    }
}
