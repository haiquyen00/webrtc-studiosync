package com.example.webrtc.dto.response;

import com.example.webrtc.entity.SessionParticipant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO cho Session Participant
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParticipantDto {
    
    private Long id;
    
    private Long userId;
    
    private String username;
    
    private String fullName;
    
    private String avatarUrl;
    
    private SessionParticipant.ParticipantRole role;
    
    private SessionParticipant.InvitationStatus status;
    
    private Integer agoraUid;
    
    private Boolean audioEnabled;
    
    private Boolean videoEnabled;
    
    private Boolean screenSharing;
    
    private LocalDateTime joinedAt;
    
    private LocalDateTime leftAt;
}
