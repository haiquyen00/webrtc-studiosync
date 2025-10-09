package com.example.webrtc.dto.response;

import com.example.webrtc.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO cho User - chỉ expose data cần thiết cho frontend
 * Không bao gồm: passwordHash, lazy-loaded relationships
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDto {
    
    private Long id;
    
    private String email;
    
    private String username;
    
    private String fullName;
    
    private User.UserRole role;
    
    private User.UserStatus status;
    
    private BigDecimal balance;
    
    private String avatarUrl;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
