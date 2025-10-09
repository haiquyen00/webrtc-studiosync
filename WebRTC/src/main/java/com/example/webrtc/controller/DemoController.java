package com.example.webrtc.controller;

import com.example.webrtc.dto.response.UserResponseDto;
import com.example.webrtc.entity.User;
import com.example.webrtc.mapper.EntityMapper;
import com.example.webrtc.service.DemoAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*") // For demo purposes
public class DemoController {

    private final DemoAuthService demoAuthService;

    /**
     * Quick login by role with JSON body - Main demo login endpoint
     * POST /api/demo/login
     * Body: {"role": "PRODUCER"}
     */
    @PostMapping("/login")
    public ResponseEntity<?> quickLogin(@RequestBody Map<String, String> request) {
        try {
            String role = request.get("role");
            if (role == null || role.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Role is required"
                ));
            }
            
            User user = demoAuthService.quickLogin(role);
            UserResponseDto userDto = EntityMapper.toUserResponse(user);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "user", userDto,
                "token", "demo_token_" + user.getId(),
                "message", "Demo login successful for role: " + role
            ));
        } catch (Exception e) {
            log.error("Demo login error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    /**
     * Quick login by role path parameter - Alternative endpoint
     * POST /api/demo/login/PRODUCER
     * POST /api/demo/login/CUSTOMER  
     * POST /api/demo/login/ADMIN
     */
    @PostMapping("/login/{role}")
    public ResponseEntity<?> quickLoginByPath(@PathVariable String role) {
        try {
            User user = demoAuthService.quickLogin(role);
            DemoAuthService.DemoUserContext context = demoAuthService.createDemoContext(user);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Demo login successful",
                "user", context
            ));
        } catch (Exception e) {
            log.error("Demo login failed for role {}: {}", role, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Login by demo token
     * POST /api/demo/login/token
     * Body: {"token": "PRODUCER_DEMO_001"}
     */
    @PostMapping("/login/token")
    public ResponseEntity<?> loginByToken(@RequestBody Map<String, String> request) {
        try {
            String token = request.get("token");
            if (token == null || token.trim().isEmpty()) {
                throw new IllegalArgumentException("Token is required");
            }

            User user = demoAuthService.loginByToken(token);
            DemoAuthService.DemoUserContext context = demoAuthService.createDemoContext(user);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Demo token login successful",
                "user", context
            ));
        } catch (Exception e) {
            log.error("Demo token login failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Login by username
     * POST /api/demo/login/username
     * Body: {"username": "alex_producer"}
     */
    @PostMapping("/login/username")
    public ResponseEntity<?> loginByUsername(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            if (username == null || username.trim().isEmpty()) {
                throw new IllegalArgumentException("Username is required");
            }

            User user = demoAuthService.loginByUsername(username);
            DemoAuthService.DemoUserContext context = demoAuthService.createDemoContext(user);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Demo username login successful",
                "user", context
            ));
        } catch (Exception e) {
            log.error("Demo username login failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Get all demo users
     * GET /api/demo/users
     */
    @GetMapping("/users")
    public ResponseEntity<?> getAllDemoUsers() {
        try {
            List<User> users = demoAuthService.getAllDemoUsers();
            List<UserResponseDto> userDtos = users.stream()
                .map(EntityMapper::toUserResponse)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "users", userDtos,
                "total", userDtos.size()
            ));
        } catch (Exception e) {
            log.error("Failed to get demo users: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Get demo users by role
     * GET /api/demo/users/PRODUCER
     * GET /api/demo/users/CUSTOMER
     * GET /api/demo/users/ADMIN
     */
    @GetMapping("/users/{role}")
    public ResponseEntity<?> getDemoUsersByRole(@PathVariable String role) {
        try {
            List<User> users = demoAuthService.getDemoUsersByRole(role);
            List<UserResponseDto> userDtos = users.stream()
                .map(EntityMapper::toUserResponse)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "role", role,
                "users", userDtos,
                "total", userDtos.size()
            ));
        } catch (Exception e) {
            log.error("Failed to get demo users for role {}: {}", role, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Validate demo user access
     * GET /api/demo/validate/{userId}
     */
    @GetMapping("/validate/{userId}")
    public ResponseEntity<?> validateDemoAccess(@PathVariable Long userId) {
        try {
            // Simple validation - in real app này sẽ check JWT token
            User user = demoAuthService.getAllDemoUsers().stream()
                .filter(u -> u.getId().equals(userId))
                .findFirst()
                .orElse(null);

            if (user == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Demo user not found"
                ));
            }

            boolean canAccess = demoAuthService.canAccessDemo(user);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "canAccess", canAccess,
                "user", demoAuthService.createDemoContext(user)
            ));
        } catch (Exception e) {
            log.error("Demo access validation failed for user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Demo info endpoint
     * GET /api/demo/info
     */
    @GetMapping("/info")
    public ResponseEntity<?> getDemoInfo() {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "WebRTC StudioSync Demo API",
            "version", "1.0.0-demo",
            "availableRoles", List.of("PRODUCER", "CUSTOMER", "ADMIN"),
            "endpoints", Map.of(
                "quickLogin", "POST /api/demo/login/{role}",
                "tokenLogin", "POST /api/demo/login/token",
                "usernameLogin", "POST /api/demo/login/username",
                "getAllUsers", "GET /api/demo/users",
                "getUsersByRole", "GET /api/demo/users/{role}",
                "validateAccess", "GET /api/demo/validate/{userId}"
            )
        ));
    }
}