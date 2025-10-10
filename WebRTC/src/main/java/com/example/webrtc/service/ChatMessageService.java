package com.example.webrtc.service;

import com.example.webrtc.dto.request.ChatMessageRequest;
import com.example.webrtc.dto.response.ChatMessageDto;
import com.example.webrtc.entity.ChatMessage;
import com.example.webrtc.mapper.EntityMapper;
import com.example.webrtc.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;

    @Transactional
    public ChatMessageDto saveMessage(ChatMessageRequest request) {
        ChatMessage message = ChatMessage.builder()
            .sessionId(request.getSessionId())
            .userId(request.getUserId())
            .username(request.getUsername())
            .messageText(request.getMessage())
            .messageType(ChatMessage.MessageType.CHAT)
            .build();

        ChatMessage saved = chatMessageRepository.save(message);
        return EntityMapper.toChatMessageDto(saved);
    }

    @Transactional
    public ChatMessageDto createJoinMessage(ChatMessageRequest request) {
        ChatMessage message = ChatMessage.builder()
            .sessionId(request.getSessionId())
            .userId(request.getUserId())
            .username(request.getUsername())
            .messageText(request.getUsername() + " joined the session")
            .messageType(ChatMessage.MessageType.JOIN)
            .build();

        ChatMessage saved = chatMessageRepository.save(message);
        return EntityMapper.toChatMessageDto(saved);
    }

    @Transactional
    public ChatMessageDto createLeaveMessage(ChatMessageRequest request) {
        ChatMessage message = ChatMessage.builder()
            .sessionId(request.getSessionId())
            .userId(request.getUserId())
            .username(request.getUsername())
            .messageText(request.getUsername() + " left the session")
            .messageType(ChatMessage.MessageType.LEAVE)
            .build();
        ChatMessage saved = chatMessageRepository.save(message);
        return EntityMapper.toChatMessageDto(saved);
    }

    @Transactional(readOnly = true)
    public List<ChatMessageDto> getSessionMessages(String sessionId) {
        List<ChatMessage> messages = chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
        return messages.stream()
            .map(EntityMapper::toChatMessageDto)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ChatMessageDto> getRecentMessages(String sessionId, int limit) {
        List<ChatMessage> messages = chatMessageRepository.findTop50BySessionIdOrderByCreatedAtDesc(sessionId);
        return messages.stream()
            .map(EntityMapper::toChatMessageDto)
            .collect(Collectors.toList());
    }

    @Transactional
    public void deleteSessionMessages(String sessionId) {
        chatMessageRepository.deleteBySessionId(sessionId);
    }
}
