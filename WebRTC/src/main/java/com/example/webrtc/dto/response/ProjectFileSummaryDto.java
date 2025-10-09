package com.example.webrtc.dto.response;

import com.example.webrtc.entity.ProjectFile;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO cho Project File Summary - lightweight version
 * Không bao gồm: comments, full project data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectFileSummaryDto {
    
    private Long id;
    
    private String fileName;
    
    private String fileType;
    
    private Long fileSize;
    
    private String filePath;
    
    private Integer version;
    
    private ProjectFile.ApprovalStatus status;
    
    private Integer durationSeconds;
    
    private Integer sampleRate;
    
    private Integer bitRate;
    
    // Uploader info
    private Long uploaderId;
    private String uploaderUsername;
    
    private LocalDateTime uploadedAt;
    
    // Comment count only
    private Integer commentCount;
}
