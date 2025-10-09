package com.example.webrtc.dto.response;

import com.example.webrtc.entity.ProjectMember;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO cho Project Member
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectMemberDto {
    
    private Long id;
    
    private Long userId;
    
    private String username;
    
    private String fullName;
    
    private String avatarUrl;
    
    private ProjectMember.ProjectRole role;
    
    private Boolean canHostSessions;
    
    private Boolean canUploadFiles;
    
    private LocalDateTime joinedAt;
}
