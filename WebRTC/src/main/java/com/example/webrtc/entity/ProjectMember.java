package com.example.webrtc.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "project_members")
public class ProjectMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "project_role", nullable = false)
    private ProjectRole projectRole;

    @Column(name = "revenue_share_percentage", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal revenueSharePercentage = BigDecimal.ZERO;

    // Live session permissions
    @Column(name = "can_host_sessions")
    @Builder.Default
    private Boolean canHostSessions = false;

    @Column(name = "can_upload_files")
    @Builder.Default
    private Boolean canUploadFiles = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Enums
    public enum ProjectRole {
        OWNER, CLIENT, COLLABORATOR
    }

    // Helper methods
    public boolean isOwner() {
        return ProjectRole.OWNER.equals(this.projectRole);
    }

    public boolean isClient() {
        return ProjectRole.CLIENT.equals(this.projectRole);
    }

    public boolean isCollaborator() {
        return ProjectRole.COLLABORATOR.equals(this.projectRole);
    }

    public boolean canHostLiveSessions() {
        return Boolean.TRUE.equals(this.canHostSessions) || isOwner();
    }

    public boolean canUploadProjectFiles() {
        return Boolean.TRUE.equals(this.canUploadFiles);
    }
}