package com.example.webrtc.dto.response;

import com.example.webrtc.entity.Project;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO cho Project Detail - dùng cho chi tiết 1 project
 * Bao gồm: files summary, recent sessions, không include full nested data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectDetailDto {
    
    private Long id;
    
    private String title;
    
    private String description;
    
    private String genre;
    
    private Integer bpm;
    
    private Project.ProjectStatus status;
    
    // Creator info
    private UserResponseDto creator;
    
    // Client info
    private UserResponseDto client;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // Files summary - lightweight
    private List<ProjectFileSummaryDto> files;
    
    // Recent sessions only
    private List<SessionSummaryDto> recentSessions;
    
    // Project members
    private List<ProjectMemberDto> members;
}
