package com.example.webrtc.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessageDto {
    private Long id;
    private String sessionId;
    private Long userId;
    private String username;
    private String messageText;
    private String messageType;
    private LocalDateTime createdAt;
}
