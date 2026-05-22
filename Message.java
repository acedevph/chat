package chat;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Message {
    private String messageId;
    private String senderId;
    private String receiverId;
    private String content;
    private LocalDateTime timestamp;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Message(String messageId, String senderId, String receiverId, String content) {
        this.messageId = messageId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.timestamp = LocalDateTime.now();
    }

    // Constructor for loading from file
    public Message(String messageId, String senderId, String receiverId, String content, String timestamp) {
        this.messageId = messageId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.timestamp = LocalDateTime.parse(timestamp, FMT);
    }

    public String getMessageId() { return messageId; }
    public String getSenderId() { return senderId; }
    public String getReceiverId() { return receiverId; }
    public String getContent() { return content; }
    public LocalDateTime getTimestamp() { return timestamp; }

    public String toFileString() {
        return messageId + "|" + senderId + "|" + receiverId + "|" + content + "|" + timestamp.format(FMT);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s → %s: %s", timestamp.format(FMT), senderId, receiverId, content);
    }
}