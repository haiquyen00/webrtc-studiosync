package com.example.webrtc.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "live_sessions")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "participants", "messages"})
public class LiveSession {
    
    @Id
    private String id; // UUID cho demo compatibility
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "host_id", nullable = false)
    private User host;
    
    @Column(name = "agora_channel_name", unique = true, nullable = false)
    private String agoraChannelName;
    
    @Column(name = "agora_token")
    private String agoraToken;
    
    @Column(name = "agora_app_id", nullable = false)
    private String agoraAppId = "demo_agora_app_id";
    
    @Column(name = "agora_token_expires_at")
    private LocalDateTime agoraTokenExpiresAt;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.SCHEDULED;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "session_type", nullable = false)
    private SessionType sessionType;
    
    @Column(name = "scheduled_start")
    private LocalDateTime scheduledStart;
    
    @Column(name = "actual_start")
    private LocalDateTime actualStart;
    
    @Column(name = "actual_end")
    private LocalDateTime actualEnd;
    
    @Column(name = "max_participants")
    private Integer maxParticipants = 8;
    
    @Column(name = "current_participants")
    private Integer currentParticipants = 0;
    
    @Column(name = "recording_enabled")
    private Boolean recordingEnabled = false;
    
    @Column(name = "recording_url")
    private String recordingUrl;
    
    @Column(name = "demo_scenario")
    private String demoScenario; // For demo purposes
    
    @Column(name = "pre_loaded_files", columnDefinition = "JSON")
    private String preLoadedFiles;
    
    @OneToMany(mappedBy = "liveSession", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SessionParticipant> participants = new ArrayList<>();
    
    @OneToMany(mappedBy = "liveSession", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SessionMessage> messages = new ArrayList<>();
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // Enums
    public enum SessionStatus {
        SCHEDULED, ACTIVE, ENDED, CANCELLED
    }
    
    public enum SessionType {
        PROJECT_KICKOFF, MILESTONE_REVIEW, FEEDBACK_SESSION, REVISION_PLANNING, FINAL_APPROVAL
    }
    
    // Constructors
    public LiveSession() {}
    
    public LiveSession(String id, String title, Project project, User host, String agoraChannelName, SessionType sessionType) {
        this.id = id;
        this.title = title;
        this.project = project;
        this.host = host;
        this.agoraChannelName = agoraChannelName;
        this.sessionType = sessionType;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Project getProject() {
        return project;
    }
    
    public void setProject(Project project) {
        this.project = project;
    }
    
    public User getHost() {
        return host;
    }
    
    public void setHost(User host) {
        this.host = host;
    }
    
    public String getAgoraChannelName() {
        return agoraChannelName;
    }
    
    public void setAgoraChannelName(String agoraChannelName) {
        this.agoraChannelName = agoraChannelName;
    }
    
    public String getAgoraToken() {
        return agoraToken;
    }
    
    public void setAgoraToken(String agoraToken) {
        this.agoraToken = agoraToken;
    }
    
    public SessionStatus getStatus() {
        return status;
    }
    
    public void setStatus(SessionStatus status) {
        this.status = status;
    }
    
    public SessionType getSessionType() {
        return sessionType;
    }
    
    public void setSessionType(SessionType sessionType) {
        this.sessionType = sessionType;
    }
    
    public LocalDateTime getScheduledStart() {
        return scheduledStart;
    }
    
    public void setScheduledStart(LocalDateTime scheduledStart) {
        this.scheduledStart = scheduledStart;
    }
    
    public LocalDateTime getActualStart() {
        return actualStart;
    }
    
    public void setActualStart(LocalDateTime actualStart) {
        this.actualStart = actualStart;
    }
    
    public LocalDateTime getActualEnd() {
        return actualEnd;
    }
    
    public void setActualEnd(LocalDateTime actualEnd) {
        this.actualEnd = actualEnd;
    }
    
    public Integer getMaxParticipants() {
        return maxParticipants;
    }
    
    public void setMaxParticipants(Integer maxParticipants) {
        this.maxParticipants = maxParticipants;
    }
    
    public Boolean getRecordingEnabled() {
        return recordingEnabled;
    }
    
    public void setRecordingEnabled(Boolean recordingEnabled) {
        this.recordingEnabled = recordingEnabled;
    }
    
    public String getDemoScenario() {
        return demoScenario;
    }
    
    public void setDemoScenario(String demoScenario) {
        this.demoScenario = demoScenario;
    }
    
    public List<SessionParticipant> getParticipants() {
        return participants;
    }
    
    public void setParticipants(List<SessionParticipant> participants) {
        this.participants = participants;
    }
    
    public List<SessionMessage> getMessages() {
        return messages;
    }
    
    public void setMessages(List<SessionMessage> messages) {
        this.messages = messages;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // Business Logic Methods
    public void addParticipant(SessionParticipant participant) {
        participants.add(participant);
        participant.setLiveSession(this);
    }
    
    public void removeParticipant(SessionParticipant participant) {
        participants.remove(participant);
        participant.setLiveSession(null);
    }
    
    public void addMessage(SessionMessage message) {
        messages.add(message);
        message.setLiveSession(this);
    }
    
    public boolean isActive() {
        return status == SessionStatus.ACTIVE;
    }
    
    public boolean canJoin() {
        return status == SessionStatus.SCHEDULED || status == SessionStatus.ACTIVE;
    }
    
    public int getCurrentParticipantCount() {
        return currentParticipants != null ? currentParticipants : 0;
    }
    
    public boolean isFull() {
        return getCurrentParticipantCount() >= maxParticipants;
    }
    
    // Getters and setters for new fields
    public String getAgoraAppId() {
        return agoraAppId;
    }
    
    public void setAgoraAppId(String agoraAppId) {
        this.agoraAppId = agoraAppId;
    }
    
    public LocalDateTime getAgoraTokenExpiresAt() {
        return agoraTokenExpiresAt;
    }
    
    public void setAgoraTokenExpiresAt(LocalDateTime agoraTokenExpiresAt) {
        this.agoraTokenExpiresAt = agoraTokenExpiresAt;
    }
    
    public Integer getCurrentParticipants() {
        return currentParticipants;
    }
    
    public void setCurrentParticipants(Integer currentParticipants) {
        this.currentParticipants = currentParticipants;
    }
    
    public String getRecordingUrl() {
        return recordingUrl;
    }
    
    public void setRecordingUrl(String recordingUrl) {
        this.recordingUrl = recordingUrl;
    }
    
    public String getPreLoadedFiles() {
        return preLoadedFiles;
    }
    
    public void setPreLoadedFiles(String preLoadedFiles) {
        this.preLoadedFiles = preLoadedFiles;
    }
}