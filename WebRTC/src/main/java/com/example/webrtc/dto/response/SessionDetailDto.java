package com.example.webrtc.dto.response;

import com.example.webrtc.entity.LiveSession;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO cho Session Detail - dùng cho chi tiết 1 session
 * Bao gồm: participants, recent messages (limited)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionDetailDto {
    
    private String id;
    
    private String title;
    
    private String description;
    
    private LiveSession.SessionType type;
    
    private LiveSession.SessionStatus status;
    
    private String channelName;
    
    private LocalDateTime scheduledStartTime;
    
    private LocalDateTime actualStartTime;
    
    private LocalDateTime endTime;
    
    private Integer maxParticipants;
    
    private Integer currentParticipants;
    
    private Boolean recordingEnabled;
    
    private String recordingUrl;
    
    // Project info
    private Long projectId;
    private String projectTitle;
    
    // Host info
    private UserResponseDto host;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // Participants list
    private List<ParticipantDto> participants;
    
    // Recent messages only (last 50)
    private List<SessionMessageDto> recentMessages;
}
