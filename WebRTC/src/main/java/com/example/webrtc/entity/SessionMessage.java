package com.example.webrtc.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "session_messages")
public class SessionMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private LiveSession liveSession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    // Message content
    @Column(name = "message_text", nullable = false, columnDefinition = "TEXT")
    private String messageText;

    @Enumerated(EnumType.STRING)
    @Column(name = "message_type")
    @Builder.Default
    private MessageType messageType = MessageType.TEXT;

    // Rich content (PWB style)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "json")
    private Map<String, Object> metadata; // Store file info, timestamp links, etc.

    // Threading (like PWB conversations)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reply_to_message_id")
    private SessionMessage replyToMessage;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Enums
    public enum MessageType {
        TEXT, SYSTEM, FILE_SHARE, TIMESTAMP_LINK, ACTION_NOTIFICATION
    }

    // Helper methods
    public boolean isReply() {
        return this.replyToMessage != null;
    }

    public boolean isSystemMessage() {
        return MessageType.SYSTEM.equals(this.messageType);
    }

    public boolean isFileShare() {
        return MessageType.FILE_SHARE.equals(this.messageType);
    }

    public boolean isTimestampLink() {
        return MessageType.TIMESTAMP_LINK.equals(this.messageType);
    }

    // Factory methods for different message types
    public static SessionMessage createTextMessage(LiveSession session, User sender, String text) {
        return SessionMessage.builder()
            .liveSession(session)
            .sender(sender)
            .messageText(text)
            .messageType(MessageType.TEXT)
            .build();
    }

    public static SessionMessage createSystemMessage(LiveSession session, String text) {
        return SessionMessage.builder()
            .liveSession(session)
            .messageText(text)
            .messageType(MessageType.SYSTEM)
            .build();
    }

    public static SessionMessage createFileShareMessage(LiveSession session, User sender, String filename, Long fileId) {
        Map<String, Object> metadata = Map.of(
            "fileId", fileId,
            "filename", filename
        );
        
        return SessionMessage.builder()
            .liveSession(session)
            .sender(sender)
            .messageText("Shared file: " + filename)
            .messageType(MessageType.FILE_SHARE)
            .metadata(metadata)
            .build();
    }

    public static SessionMessage createTimestampLinkMessage(LiveSession session, User sender, String text, 
                                                          Long fileId, Double timestamp) {
        Map<String, Object> metadata = Map.of(
            "fileId", fileId,
            "timestamp", timestamp,
            "formattedTime", formatTimestamp(timestamp)
        );
        
        return SessionMessage.builder()
            .liveSession(session)
            .sender(sender)
            .messageText(text)
            .messageType(MessageType.TIMESTAMP_LINK)
            .metadata(metadata)
            .build();
    }

    private static String formatTimestamp(Double timestamp) {
        if (timestamp == null) return "0:00";
        
        int totalSeconds = timestamp.intValue();
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        
        return String.format("%d:%02d", minutes, seconds);
    }
}