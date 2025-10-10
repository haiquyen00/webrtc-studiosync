package com.example.webrtc.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessageRequest {
    private String sessionId;
    private Long userId;
    private String username;
    private String message;
    private String messageType; // CHAT, JOIN, LEAVE, SYSTEM
}
