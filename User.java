package chat;

import java.time.LocalDateTime;

public class User {
    private String userId;
    private String username;
    private String displayName;
    private LocalDateTime joinedAt;
    private boolean online;

    public User(String userId, String username, String displayName) {
        this.userId = userId;
        this.username = username;
        this.displayName = displayName;
        this.joinedAt = LocalDateTime.now();
        this.online = true;
    }

    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getDisplayName() { return displayName; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }

    @Override
    public String toString() {
        return String.format("[%s] @%-15s (%s) %s", userId, username, displayName, online ? "🟢 Online" : "⚫ Offline");
    }
}