package com.example.webrtc.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "file_comments")
public class FileComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id", nullable = false)
    private ProjectFile file;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "comment_text", nullable = false, columnDefinition = "TEXT")
    private String commentText;

    @Column(name = "timestamp_seconds", precision = 8, scale = 2)
    private BigDecimal timestampSeconds; // Timeline position in audio

    // Thread support (PWB feature)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private FileComment parentComment;

    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<FileComment> replies = new ArrayList<>();

    // Live session context
    @Column(name = "session_id", length = 100)
    private String sessionId; // Link to live session if created during session

    @Enumerated(EnumType.STRING)
    @Column(name = "comment_type")
    @Builder.Default
    private CommentType commentType = CommentType.FEEDBACK;

    // Resolution tracking
    @Column(name = "is_resolved")
    @Builder.Default
    private Boolean isResolved = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by")
    private User resolvedBy;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Enums
    public enum CommentType {
        FEEDBACK, SUGGESTION, APPROVAL, ISSUE, QUESTION, NOTE
    }

    // Helper methods
    public boolean isTimelineComment() {
        return this.timestampSeconds != null;
    }

    public boolean isGeneralComment() {
        return this.timestampSeconds == null;
    }

    public boolean hasReplies() {
        return replies != null && !replies.isEmpty();
    }

    public boolean isReply() {
        return this.parentComment != null;
    }

    public boolean isTopLevel() {
        return this.parentComment == null;
    }

    public boolean isResolved() {
        return Boolean.TRUE.equals(this.isResolved);
    }

    public boolean isFromLiveSession() {
        return this.sessionId != null;
    }

    // Business logic
    public void resolve(User resolver) {
        this.isResolved = true;
        this.resolvedBy = resolver;
        this.resolvedAt = LocalDateTime.now();
    }

    public void unresolve() {
        this.isResolved = false;
        this.resolvedBy = null;
        this.resolvedAt = null;
    }

    // Add reply to this comment
    public FileComment addReply(User replier, String replyText) {
        FileComment reply = FileComment.builder()
            .file(this.file)
            .user(replier)
            .commentText(replyText)
            .parentComment(this)
            .commentType(CommentType.FEEDBACK)
            .sessionId(this.sessionId)
            .build();
        
        this.replies.add(reply);
        return reply;
    }

    // Get formatted timestamp for display
    public String getFormattedTimestamp() {
        if (timestampSeconds == null) {
            return null;
        }
        
        int totalSeconds = timestampSeconds.intValue();
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        
        return String.format("%d:%02d", minutes, seconds);
    }

    // Check if user can resolve this comment
    public boolean canBeResolvedBy(User user) {
        // Comment author, file uploader, or project owner can resolve
        return user.equals(this.user) || 
               user.equals(this.file.getUploadedBy()) ||
               user.equals(this.file.getProject().getCreator());
    }
}