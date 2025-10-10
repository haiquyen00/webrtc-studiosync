package com.example.webrtc.mapper;

import com.example.webrtc.dto.response.*;
import com.example.webrtc.entity.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper utility để convert Entity sang Response DTOs
 * Sử dụng manual mapping để tránh thêm dependency và có control tốt hơn
 */
public class EntityMapper {

    // ==================== USER MAPPING ====================
    
    public static UserResponseDto toUserResponse(User user) {
        if (user == null) return null;
        
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());
        dto.setBalance(user.getBalance());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }

    // ==================== PROJECT MAPPING ====================
    
    public static ProjectSummaryDto toProjectSummary(Project project) {
        if (project == null) return null;
        
        return ProjectSummaryDto.builder()
                .id(project.getId())
                .title(project.getTitle())
                .description(project.getDescription())
                .genre(project.getGenre())
                .bpm(project.getBpm())
                .status(project.getStatus())
                .creatorId(project.getCreator() != null ? project.getCreator().getId() : null)
                .creatorUsername(project.getCreator() != null ? project.getCreator().getUsername() : null)
                .creatorFullName(project.getCreator() != null ? project.getCreator().getFullName() : null)
                .clientId(project.getClient() != null ? project.getClient().getId() : null)
                .clientUsername(project.getClient() != null ? project.getClient().getUsername() : null)
                .clientFullName(project.getClient() != null ? project.getClient().getFullName() : null)
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .fileCount(project.getFiles() != null ? project.getFiles().size() : 0)
                .sessionCount(project.getLiveSessions() != null ? project.getLiveSessions().size() : 0)
                .memberCount(project.getMembers() != null ? project.getMembers().size() : 0)
                .build();
    }
    
    public static ProjectDetailDto toProjectDetail(Project project) {
        if (project == null) return null;
        
        return ProjectDetailDto.builder()
                .id(project.getId())
                .title(project.getTitle())
                .description(project.getDescription())
                .genre(project.getGenre())
                .bpm(project.getBpm())
                .status(project.getStatus())
                .creator(toUserResponse(project.getCreator()))
                .client(toUserResponse(project.getClient()))
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .files(project.getFiles() != null 
                        ? project.getFiles().stream().map(EntityMapper::toProjectFileSummary).collect(Collectors.toList())
                        : List.of())
                .recentSessions(project.getLiveSessions() != null
                        ? project.getLiveSessions().stream()
                            .sorted((s1, s2) -> s2.getCreatedAt().compareTo(s1.getCreatedAt()))
                            .limit(5)
                            .map(EntityMapper::toSessionSummary)
                            .collect(Collectors.toList())
                        : List.of())
                .members(project.getMembers() != null
                        ? project.getMembers().stream().map(EntityMapper::toProjectMember).collect(Collectors.toList())
                        : List.of())
                .build();
    }

    // ==================== PROJECT FILE MAPPING ====================
    
    public static ProjectFileSummaryDto toProjectFileSummary(ProjectFile file) {
        if (file == null) return null;
        
        return ProjectFileSummaryDto.builder()
                .id(file.getId())
                .fileName(file.getOriginalFilename())
                .fileType(file.getMimeType())
                .fileSize(file.getFileSize())
                .filePath(file.getFilePath())
                .version(file.getVersion())
                .status(file.getApprovalStatus())
                .durationSeconds(file.getDurationSeconds() != null ? file.getDurationSeconds().intValue() : null)
                .sampleRate(file.getSampleRate())
                .bitRate(file.getBitRate())
                .uploaderId(file.getUploadedBy() != null ? file.getUploadedBy().getId() : null)
                .uploaderUsername(file.getUploadedBy() != null ? file.getUploadedBy().getUsername() : null)
                .uploadedAt(file.getCreatedAt())
                .commentCount(file.getComments() != null ? file.getComments().size() : 0)
                .build();
    }

    // ==================== SESSION MAPPING ====================
    
    public static SessionSummaryDto toSessionSummary(LiveSession session) {
        if (session == null) return null;
        
        return SessionSummaryDto.builder()
                .id(session.getId())
                .title(session.getTitle())
                .description(session.getDescription())
                .type(session.getSessionType())
                .status(session.getStatus())
                .channelName(session.getAgoraChannelName())
                .scheduledStartTime(session.getScheduledStart())
                .actualStartTime(session.getActualStart())
                .endTime(session.getActualEnd())
                .maxParticipants(session.getMaxParticipants())
                .currentParticipants(session.getCurrentParticipants())
                .projectId(session.getProject() != null ? session.getProject().getId() : null)
                .projectTitle(session.getProject() != null ? session.getProject().getTitle() : null)
                .hostId(session.getHost() != null ? session.getHost().getId() : null)
                .hostUsername(session.getHost() != null ? session.getHost().getUsername() : null)
                .createdAt(session.getCreatedAt())
                .participantCount(session.getParticipants() != null ? session.getParticipants().size() : 0)
                .messageCount(session.getMessages() != null ? session.getMessages().size() : 0)
                .build();
    }
    
    public static SessionDetailDto toSessionDetail(LiveSession session) {
        if (session == null) return null;
        
        return SessionDetailDto.builder()
                .id(session.getId())
                .title(session.getTitle())
                .description(session.getDescription())
                .type(session.getSessionType())
                .status(session.getStatus())
                .channelName(session.getAgoraChannelName())
                .scheduledStartTime(session.getScheduledStart())
                .actualStartTime(session.getActualStart())
                .endTime(session.getActualEnd())
                .maxParticipants(session.getMaxParticipants())
                .currentParticipants(session.getCurrentParticipants())
                .recordingEnabled(session.getRecordingEnabled())
                .recordingUrl(session.getRecordingUrl())
                .projectId(session.getProject() != null ? session.getProject().getId() : null)
                .projectTitle(session.getProject() != null ? session.getProject().getTitle() : null)
                .host(toUserResponse(session.getHost()))
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .participants(session.getParticipants() != null
                        ? session.getParticipants().stream().map(EntityMapper::toParticipant).collect(Collectors.toList())
                        : List.of())
                .recentMessages(session.getMessages() != null
                        ? session.getMessages().stream()
                            .sorted((m1, m2) -> m2.getCreatedAt().compareTo(m1.getCreatedAt()))
                            .limit(50)
                            .map(EntityMapper::toSessionMessage)
                            .collect(Collectors.toList())
                        : List.of())
                .build();
    }

    // ==================== PARTICIPANT MAPPING ====================
    
    public static ParticipantDto toParticipant(SessionParticipant participant) {
        if (participant == null) return null;
        
        User user = participant.getUser();
        
        return ParticipantDto.builder()
                .id(participant.getId())
                .userId(user != null ? user.getId() : null)
                .username(user != null ? user.getUsername() : null)
                .fullName(user != null ? user.getFullName() : null)
                .avatarUrl(user != null ? user.getAvatarUrl() : null)
                .role(participant.getParticipantRole())
                .status(participant.getInvitationStatus())
                .agoraUid(participant.getAgoraUid())
                .audioEnabled(participant.getAudioEnabled())
                .videoEnabled(participant.getVideoEnabled())
                .screenSharing(participant.getScreenSharing())
                .joinedAt(participant.getJoinedAt())
                .leftAt(participant.getLeftAt())
                .build();
    }

    // ==================== MESSAGE MAPPING ====================
    
    public static SessionMessageDto toSessionMessage(SessionMessage message) {
        if (message == null) return null;
        
        User sender = message.getSender();
        
        return SessionMessageDto.builder()
                .id(message.getId())
                .content(message.getMessageText())
                .senderId(sender != null ? sender.getId() : null)
                .senderUsername(sender != null ? sender.getUsername() : null)
                .senderFullName(sender != null ? sender.getFullName() : null)
                .senderAvatarUrl(sender != null ? sender.getAvatarUrl() : null)
                .sentAt(message.getCreatedAt())
                .isSystemMessage(message.isSystemMessage())
                .build();
    }

    // ==================== PROJECT MEMBER MAPPING ====================
    
    public static ProjectMemberDto toProjectMember(ProjectMember member) {
        if (member == null) return null;
        
        User user = member.getUser();
        
        return ProjectMemberDto.builder()
                .id(member.getId())
                .userId(user != null ? user.getId() : null)
                .username(user != null ? user.getUsername() : null)
                .fullName(user != null ? user.getFullName() : null)
                .avatarUrl(user != null ? user.getAvatarUrl() : null)
                .role(member.getProjectRole())
                .canHostSessions(member.getCanHostSessions())
                .canUploadFiles(member.getCanUploadFiles())
                .joinedAt(member.getCreatedAt())
                .build();
    }

    // ==================== CHAT MESSAGE MAPPING ====================
    
    public static ChatMessageDto toChatMessageDto(ChatMessage message) {
        if (message == null) return null;
        
        return ChatMessageDto.builder()
                .id(message.getId())
                .sessionId(message.getSessionId().toString())
                .userId(message.getUserId())
                .username(message.getUsername())
                .messageText(message.getMessageText())
                .messageType(message.getMessageType().name())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
