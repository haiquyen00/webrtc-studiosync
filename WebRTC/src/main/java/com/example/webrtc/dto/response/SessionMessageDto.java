package com.example.webrtc.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO cho Session Message
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionMessageDto {
    
    private Long id;
    
    private String content;
    
    // Sender info
    private Long senderId;
    private String senderUsername;
    private String senderFullName;
    private String senderAvatarUrl;
    
    private LocalDateTime sentAt;
    
    private Boolean isSystemMessage;
}
