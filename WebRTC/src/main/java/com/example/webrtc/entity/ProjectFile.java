package com.example.webrtc.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "project_files")
public class ProjectFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "milestone_id")
    private Long milestoneId; // Null for demo (PWB compatibility)

    // File information
    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "stored_filename", nullable = false, length = 255)
    private String storedFilename; // UUID filename for storage

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath; // Local path for demo

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "mime_type", length = 100)
    private String mimeType;

    // Audio metadata
    @Column(name = "duration_seconds", precision = 8, scale = 2)
    private BigDecimal durationSeconds;

    @Column(name = "sample_rate")
    private Integer sampleRate;

    @Column(name = "bit_rate")
    private Integer bitRate;

    // Versioning (PWB feature)
    @Column(nullable = false)
    @Builder.Default
    private Integer version = 1;

    @Column(name = "is_latest_version")
    @Builder.Default
    private Boolean isLatestVersion = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_file_id")
    private ProjectFile parentFile; // Link to previous version

    // Approval workflow (simplified for demo)
    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status")
    @Builder.Default
    private ApprovalStatus approvalStatus = ApprovalStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    // Demo categorization
    @Enumerated(EnumType.STRING)
    @Column(name = "file_category", nullable = false)
    private FileCategory fileCategory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Relationships
    @OneToMany(mappedBy = "file", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<FileComment> comments = new ArrayList<>();

    // Enums
    public enum ApprovalStatus {
        PENDING, APPROVED, REJECTED, REVISION_NEEDED
    }

    public enum FileCategory {
        INSTRUMENTAL, VOCAL, MIX, REFERENCE, DEMO
    }

    // Helper methods
    public boolean isApproved() {
        return ApprovalStatus.APPROVED.equals(this.approvalStatus);
    }

    public boolean isPending() {
        return ApprovalStatus.PENDING.equals(this.approvalStatus);
    }

    public boolean needsRevision() {
        return ApprovalStatus.REVISION_NEEDED.equals(this.approvalStatus);
    }

    public boolean isLatestVersion() {
        return Boolean.TRUE.equals(this.isLatestVersion);
    }

    public boolean isAudioFile() {
        return this.mimeType != null && this.mimeType.startsWith("audio/");
    }

    public String getFileUrl() {
        // For demo purposes, serve files via controller
        return "/api/files/demo/" + this.storedFilename;
    }

    public void approve(User approver) {
        this.approvalStatus = ApprovalStatus.APPROVED;
        this.approvedBy = approver;
        this.approvedAt = LocalDateTime.now();
    }

    public void reject() {
        this.approvalStatus = ApprovalStatus.REJECTED;
        this.approvedAt = LocalDateTime.now();
    }

    public void requestRevision() {
        this.approvalStatus = ApprovalStatus.REVISION_NEEDED;
        this.approvedAt = LocalDateTime.now();
    }

    // Create new version from this file
    public ProjectFile createNewVersion(String newFilename, String newPath, User uploader) {
        // Mark current as not latest
        this.isLatestVersion = false;
        
        return ProjectFile.builder()
            .project(this.project)
            .originalFilename(newFilename)
            .storedFilename(newFilename)
            .filePath(newPath)
            .fileCategory(this.fileCategory)
            .version(this.version + 1)
            .isLatestVersion(true)
            .parentFile(this)
            .uploadedBy(uploader)
            .approvalStatus(ApprovalStatus.PENDING)
            .build();
    }
}