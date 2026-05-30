package protocol;
import java.time.Instant;

public class Session {
    private final String clientIP;
    private SessionState state;
    private String username;
    private final Instant createdAt;
    private Instant lastActiveAt;

    public Session(String clientIP) {
        this.clientIP = clientIP == null ? "unknown" : clientIP;
        this.state = SessionState.GUEST;
        this.username = "guest";
        this.createdAt = Instant.now();
        this.lastActiveAt = this.createdAt;
    }

    public String getClientIP() { return clientIP; }
    public SessionState getState() { return state; }
    public String getUsername() { return username; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getLastActiveAt() { return lastActiveAt; }

    public void touch() { lastActiveAt = Instant.now(); }

    public void loginAsUser(String username) {
        this.username = username;
        this.state = SessionState.USER;
        touch();
    }

    public void loginAsAdmin(String username) {
        this.username = username;
        this.state = SessionState.ADMIN;
        touch();
    }

    public void logout() {
        this.username = "guest";
        this.state = SessionState.GUEST;
        touch();
    }

    public boolean isAdmin() { return state == SessionState.ADMIN; }
    public boolean isLoggedIn() { return state == SessionState.USER || state == SessionState.ADMIN; }
}
