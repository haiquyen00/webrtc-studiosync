package com.example.webrtc.dto.response;

import com.example.webrtc.entity.Project;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO cho Project Summary - dùng cho danh sách projects
 * Không bao gồm: files, sessions, members (lazy-loaded relationships)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectSummaryDto {
    
    private Long id;
    
    private String title;
    
    private String description;
    
    private String genre;
    
    private Integer bpm;
    
    private Project.ProjectStatus status;
    
    // Creator info (simple fields only)
    private Long creatorId;
    private String creatorUsername;
    private String creatorFullName;
    
    // Client info (simple fields only)
    private Long clientId;
    private String clientUsername;
    private String clientFullName;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // Counts only - không load full data
    private Integer fileCount;
    
    private Integer sessionCount;
    
    private Integer memberCount;
}
