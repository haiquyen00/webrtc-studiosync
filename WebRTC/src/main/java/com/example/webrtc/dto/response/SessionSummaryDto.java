package com.example.webrtc.dto.response;

import com.example.webrtc.entity.LiveSession;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO cho Session Summary - dùng cho danh sách sessions
 * Không bao gồm: full participants, messages
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionSummaryDto {
    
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
    
    // Project info
    private Long projectId;
    private String projectTitle;
    
    // Host info
    private Long hostId;
    private String hostUsername;
    
    private LocalDateTime createdAt;
    
    // Counts only
    private Integer participantCount;
    
    private Integer messageCount;
}
