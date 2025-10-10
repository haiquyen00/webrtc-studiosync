package com.example.webrtc.controller;

import com.example.webrtc.dto.request.ChatMessageRequest;
import com.example.webrtc.dto.response.ChatMessageDto;
import com.example.webrtc.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatMessageService chatMessageService;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * WebSocket endpoint: Send message to session
     * Client sends to: /app/chat.sendMessage
     * Broadcast to: /topic/session/{sessionId}
     */
    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload ChatMessageRequest request) {
        ChatMessageDto savedMessage = chatMessageService.saveMessage(request);
        messagingTemplate.convertAndSend(
            "/topic/session/" + request.getSessionId(), 
            savedMessage
        );
    }

    /**
     * WebSocket endpoint: User joins session
     * Client sends to: /app/chat.addUser
     * Broadcast to: /topic/session/{sessionId}
     */
    @MessageMapping("/chat.addUser")
    public void addUser(@Payload ChatMessageRequest request) {
        ChatMessageDto joinMessage = chatMessageService.createJoinMessage(request);
        messagingTemplate.convertAndSend(
            "/topic/session/" + request.getSessionId(), 
            joinMessage
        );
    }

    /**
     * WebSocket endpoint: User leaves session
     * Client sends to: /app/chat.removeUser
     * Broadcast to: /topic/session/{sessionId}
     */
    @MessageMapping("/chat.removeUser")
    public void removeUser(@Payload ChatMessageRequest request) {
        ChatMessageDto leaveMessage = chatMessageService.createLeaveMessage(request);
        messagingTemplate.convertAndSend(
            "/topic/session/" + request.getSessionId(), 
            leaveMessage
        );
    }

    /**
     * WebSocket endpoint: Typing indicator
     * Client sends to: /app/chat.typing
     * Broadcast to: /topic/session/{sessionId}/typing
     */
    @MessageMapping("/chat.typing")
    public void typing(@Payload ChatMessageRequest request) {
        messagingTemplate.convertAndSend(
            "/topic/session/" + request.getSessionId() + "/typing",
            request.getUsername() + " is typing..."
        );
    }

    /**
     * REST endpoint: Get chat history for a session
     */
    @GetMapping("/api/sessions/{sessionId}/messages")
    public ResponseEntity<List<ChatMessageDto>> getSessionMessages(@PathVariable String sessionId) {
        List<ChatMessageDto> messages = chatMessageService.getSessionMessages(sessionId);
        return ResponseEntity.ok(messages);
    }

    /**
     * REST endpoint: Delete all messages for a session (cleanup)
     */
    @DeleteMapping("/api/sessions/{sessionId}/messages")
    public ResponseEntity<Void> deleteSessionMessages(@PathVariable String sessionId) {
        chatMessageService.deleteSessionMessages(sessionId);
        return ResponseEntity.noContent().build();
    }
}
