package com.example.webrtc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for ProjectFile entity - lightweight response for frontend
 * Only includes essential fields, avoids circular references
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectFileDTO {
    
    private Long id;
    private Long projectId;
    private String projectTitle;
    
    // File information
    private String originalFilename;
    private String storedFilename;
    private String filePath;
    private Long fileSize;
    private String mimeType;
    
    // Audio metadata
    private BigDecimal durationSeconds;
    private Integer sampleRate;
    private Integer bitRate;
    
    // Versioning
    private Integer version;
    private Boolean isLatestVersion;
    
    // Approval
    private String approvalStatus; // PENDING, APPROVED, REJECTED, REVISION_NEEDED
    private String fileCategory; // INSTRUMENTAL, VOCAL, MIX, REFERENCE, DEMO
    
    // User info (simplified)
    private Long uploadedById;
    private String uploadedByUsername;
    
    private LocalDateTime createdAt;
    
    // File availability flag
    private Boolean fileExists;
    
    // Download URL for frontend
    private String downloadUrl;
}
