package com.example.webrtc.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "session_participants")
public class SessionParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private LiveSession liveSession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Role mapping to PWB structure
    @Enumerated(EnumType.STRING)
    @Column(name = "participant_role", nullable = false)
    private ParticipantRole participantRole;

    // Permissions (based on PWB project roles)
    @Column(name = "can_share_audio")
    @Builder.Default
    private Boolean canShareAudio = true;

    @Column(name = "can_share_video")
    @Builder.Default
    private Boolean canShareVideo = true;

    @Column(name = "can_share_screen")
    @Builder.Default
    private Boolean canShareScreen = false;

    @Column(name = "can_upload_files")
    @Builder.Default
    private Boolean canUploadFiles = false;

    @Column(name = "can_control_playback")
    @Builder.Default
    private Boolean canControlPlayback = false; // Usually only HOST

    @Column(name = "can_approve_files")
    @Builder.Default
    private Boolean canApproveFiles = false; // Usually only CLIENT

    // Session tracking
    @Enumerated(EnumType.STRING)
    @Column(name = "invitation_status")
    @Builder.Default
    private InvitationStatus invitationStatus = InvitationStatus.INVITED;

    @Column(name = "joined_at")
    private LocalDateTime joinedAt;

    @Column(name = "left_at")
    private LocalDateTime leftAt;

    @Column(name = "total_session_time")
    @Builder.Default
    private Long totalSessionTime = 0L; // Seconds

    // Agora specific
    @Column(name = "agora_uid")
    private Integer agoraUid;

    @Column(name = "agora_token", length = 500)
    private String agoraToken;

    @Column(name = "agora_token_expires_at")
    private LocalDateTime agoraTokenExpiresAt;

    // Real-time status
    @Column(name = "is_online")
    @Builder.Default
    private Boolean isOnline = false;

    @Column(name = "audio_enabled")
    @Builder.Default
    private Boolean audioEnabled = true;

    @Column(name = "video_enabled")
    @Builder.Default
    private Boolean videoEnabled = true;

    @Column(name = "screen_sharing")
    @Builder.Default
    private Boolean screenSharing = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Enums
    public enum ParticipantRole {
        HOST, CLIENT, COLLABORATOR, OBSERVER
    }

    public enum InvitationStatus {
        INVITED, ACCEPTED, DECLINED, REMOVED
    }

    // Helper methods
    public boolean isHost() {
        return ParticipantRole.HOST.equals(this.participantRole);
    }

    public boolean isClient() {
        return ParticipantRole.CLIENT.equals(this.participantRole);
    }

    public boolean isCollaborator() {
        return ParticipantRole.COLLABORATOR.equals(this.participantRole);
    }

    public boolean isObserver() {
        return ParticipantRole.OBSERVER.equals(this.participantRole);
    }

    public boolean hasAccepted() {
        return InvitationStatus.ACCEPTED.equals(this.invitationStatus);
    }

    public boolean isCurrentlyJoined() {
        return Boolean.TRUE.equals(this.isOnline) && 
               joinedAt != null && leftAt == null;
    }

    public boolean canShareAudio() {
        return Boolean.TRUE.equals(this.canShareAudio);
    }

    public boolean canShareVideo() {
        return Boolean.TRUE.equals(this.canShareVideo);
    }

    public boolean canShareScreen() {
        return Boolean.TRUE.equals(this.canShareScreen);
    }

    public boolean canUploadFiles() {
        return Boolean.TRUE.equals(this.canUploadFiles);
    }

    public boolean canControlPlayback() {
        return Boolean.TRUE.equals(this.canControlPlayback);
    }

    public boolean canApproveFiles() {
        return Boolean.TRUE.equals(this.canApproveFiles);
    }

    // Business logic
    public void join() {
        this.invitationStatus = InvitationStatus.ACCEPTED;
        this.joinedAt = LocalDateTime.now();
        this.isOnline = true;
        this.leftAt = null;
    }

    public void leave() {
        this.leftAt = LocalDateTime.now();
        this.isOnline = false;
        
        // Calculate session time
        if (joinedAt != null) {
            long sessionSeconds = java.time.Duration.between(joinedAt, leftAt).getSeconds();
            this.totalSessionTime += sessionSeconds;
        }
    }

    public void toggleAudio() {
        this.audioEnabled = !this.audioEnabled;
    }

    public void toggleVideo() {
        this.videoEnabled = !this.videoEnabled;
    }

    public void startScreenShare() {
        if (canShareScreen()) {
            this.screenSharing = true;
        }
    }

    public void stopScreenShare() {
        this.screenSharing = false;
    }

    // Set permissions based on role
    public void setPermissionsBasedOnRole() {
        switch (this.participantRole) {
            case HOST:
                this.canShareAudio = true;
                this.canShareVideo = true;
                this.canShareScreen = true;
                this.canUploadFiles = true;
                this.canControlPlayback = true;
                this.canApproveFiles = false; // Host doesn't approve own files
                break;
                
            case CLIENT:
                this.canShareAudio = true;
                this.canShareVideo = true;
                this.canShareScreen = false;
                this.canUploadFiles = true;
                this.canControlPlayback = false;
                this.canApproveFiles = true; // Client approves producer's work
                break;
                
            case COLLABORATOR:
                this.canShareAudio = true;
                this.canShareVideo = true;
                this.canShareScreen = true;
                this.canUploadFiles = true;
                this.canControlPlayback = false;
                this.canApproveFiles = false;
                break;
                
            case OBSERVER:
                this.canShareAudio = false;
                this.canShareVideo = false;
                this.canShareScreen = false;
                this.canUploadFiles = false;
                this.canControlPlayback = false;
                this.canApproveFiles = false;
                break;
        }
    }

    // Calculate current session time (if still joined)
    public long getCurrentSessionTimeSeconds() {
        if (joinedAt != null && isCurrentlyJoined()) {
            return java.time.Duration.between(joinedAt, LocalDateTime.now()).getSeconds();
        }
        return 0L;
    }

    // Get total time including current session
    public long getTotalTimeIncludingCurrent() {
        return totalSessionTime + getCurrentSessionTimeSeconds();
    }
    
    // Explicit setter for LiveSession (to ensure compatibility)
    public void setLiveSession(LiveSession liveSession) {
        this.liveSession = liveSession;
    }
    
    public LiveSession getLiveSession() {
        return liveSession;
    }
}