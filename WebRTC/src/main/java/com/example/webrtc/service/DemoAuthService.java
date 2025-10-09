package com.example.webrtc.service;

import com.example.webrtc.entity.User;
import com.example.webrtc.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DemoAuthService {

    private final UserRepository userRepository;

    /**
     * Quick login cho demo - chỉ cần role, không cần password
     */
    public User quickLogin(String role) {
        log.info("Demo quick login attempt for role: {}", role);
        
        User.UserRole userRole;
        try {
            userRole = User.UserRole.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: " + role + ". Valid roles: PRODUCER, CUSTOMER, ADMIN");
        }

        // Tìm demo user đầu tiên với role này
        List<User> demoUsers = userRepository.findDemoUsersByRole(userRole);
        if (demoUsers.isEmpty()) {
            throw new RuntimeException("No demo user found for role: " + role);
        }

        User demoUser = demoUsers.get(0); // Lấy user đầu tiên
        log.info("Demo login successful for user: {} ({})", demoUser.getUsername(), demoUser.getRole());
        
        return demoUser;
    }

    /**
     * Login bằng demo token
     */
    public User loginByToken(String demoToken) {
        log.info("Demo login by token: {}", demoToken);
        
        Optional<User> userOpt = userRepository.findByDemoLoginToken(demoToken);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("Invalid demo token: " + demoToken);
        }

        User user = userOpt.get();
        if (!user.isDemoUser()) {
            throw new RuntimeException("Not a demo user");
        }

        log.info("Demo token login successful for user: {} ({})", user.getUsername(), user.getRole());
        return user;
    }

    /**
     * Login bằng username (cho demo)
     */
    public User loginByUsername(String username) {
        log.info("Demo login by username: {}", username);
        
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found: " + username);
        }

        User user = userOpt.get();
        if (!user.isDemoUser()) {
            throw new RuntimeException("Not a demo user");
        }

        log.info("Demo username login successful for user: {} ({})", user.getUsername(), user.getRole());
        return user;
    }

    /**
     * Lấy tất cả demo users
     */
    public List<User> getAllDemoUsers() {
        return userRepository.findByIsDemoAccount(true);
    }

    /**
     * Lấy demo users theo role
     */
    public List<User> getDemoUsersByRole(String role) {
        User.UserRole userRole = User.UserRole.valueOf(role.toUpperCase());
        return userRepository.findDemoUsersByRole(userRole);
    }

    /**
     * Validate user có quyền access demo features không
     */
    public boolean canAccessDemo(User user) {
        return user != null && user.isDemoUser() && User.UserStatus.ACTIVE.equals(user.getStatus());
    }

    /**
     * Get user context for demo session
     */
    public DemoUserContext createDemoContext(User user) {
        if (!canAccessDemo(user)) {
            throw new RuntimeException("User cannot access demo features");
        }

        return DemoUserContext.builder()
            .userId(user.getId())
            .username(user.getUsername())
            .fullName(user.getFullName())
            .role(user.getRole())
            .email(user.getEmail())
            .avatarUrl(user.getAvatarUrl())
            .demoToken(user.getDemoLoginToken())
            .build();
    }

    // DTO class cho demo user context
    @lombok.Data
    @lombok.Builder
    public static class DemoUserContext {
        private Long userId;
        private String username;
        private String fullName;
        private User.UserRole role;
        private String email;
        private String avatarUrl;
        private String demoToken;

        public boolean isProducer() {
            return User.UserRole.PRODUCER.equals(this.role);
        }

        public boolean isCustomer() {
            return User.UserRole.CUSTOMER.equals(this.role);
        }

        public boolean isAdmin() {
            return User.UserRole.ADMIN.equals(this.role);
        }
    }
}