package com.example.webrtc.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "projects")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "members", "files", "liveSessions"})
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator; // Producer

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private User client; // Customer

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProjectStatus status = ProjectStatus.PENDING;

    // Music metadata for demo showcase
    @Column(length = 50)
    private String genre;

    private Integer bpm;

    @Column(name = "key_signature", length = 10)
    private String keySignature;

    @Column(name = "estimated_duration_days")
    @Builder.Default
    private Integer estimatedDurationDays = 30;

    // Demo specific fields
    @Column(name = "is_demo_project")
    @Builder.Default
    private Boolean isDemoProject = false;

    @Column(name = "demo_scenario", length = 100)
    private String demoScenario; // 'POP_COLLABORATION', 'LOFI_REVIEW', etc.

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ProjectMember> members = new ArrayList<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ProjectFile> files = new ArrayList<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<LiveSession> liveSessions = new ArrayList<>();

    // Enums
    public enum ProjectStatus {
        PENDING, IN_PROGRESS, REVISION, COMPLETED, CANCELLED
    }

    // Helper methods
    public boolean isActive() {
        return ProjectStatus.IN_PROGRESS.equals(this.status) || 
               ProjectStatus.REVISION.equals(this.status);
    }

    public boolean isCompleted() {
        return ProjectStatus.COMPLETED.equals(this.status);
    }

    public boolean isDemoProject() {
        return Boolean.TRUE.equals(this.isDemoProject);
    }

    public boolean canCreateLiveSession() {
        return isActive() && this.creator != null;
    }

    // Business logic helpers
    public void addMember(User user, ProjectMember.ProjectRole role) {
        ProjectMember member = ProjectMember.builder()
            .project(this)
            .user(user)
            .projectRole(role)
            .build();
        this.members.add(member);
    }

    public void addFile(ProjectFile file) {
        file.setProject(this);
        this.files.add(file);
    }

    public List<ProjectFile> getLatestFiles() {
        return files.stream()
            .filter(ProjectFile::isLatestVersion)
            .toList();
    }
}