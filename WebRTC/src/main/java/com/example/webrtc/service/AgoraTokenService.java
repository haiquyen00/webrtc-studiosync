package com.example.webrtc.service;

import io.agora.media.RtcTokenBuilder;
import io.agora.media.RtcTokenBuilder.Role;
import org.springframework.stereotype.Service;
import com.example.webrtc.config.AgoraConfig;

@Service
public class AgoraTokenService {

    private final AgoraConfig agoraConfig;

    public AgoraTokenService(AgoraConfig agoraConfig) {
        this.agoraConfig = agoraConfig;
    }
    
    /**
     * Generate Agora RTC Token for demo (24h expiration, UID = 0)
     */
    public String generateToken(String channelName) {
        return generateRtcToken(channelName, 0, Role.Role_Publisher, 24 * 3600);
    }

    /**
     * Generate Agora RTC Token with custom parameters
     * @param channelName - Channel name
     * @param uid - User ID (0 for auto-assign)
     * @param role - Publisher or Subscriber
     * @param expirationTimeInSeconds - Token expiration time
     * @return Generated token
     */
    public String generateRtcToken(String channelName, int uid, Role role, int expirationTimeInSeconds) {
        try {
            String appId = agoraConfig.getAppId();
            String appCertificate = agoraConfig.getAppCertificate();
            
            if (appId == null || appId.isEmpty()) {
                throw new RuntimeException("Agora App ID is not configured");
            }
            
            if (appCertificate == null || appCertificate.isEmpty()) {
                throw new RuntimeException("Agora App Certificate is not configured");
            }
            
            int privilegeExpiredTs = (int)(System.currentTimeMillis() / 1000) + expirationTimeInSeconds;
            
            System.out.println("=== Generating Agora Token ===");
            System.out.println("AppId: " + appId);
            System.out.println("Channel: " + channelName);
            System.out.println("UID: " + uid);
            System.out.println("Role: " + role);
            System.out.println("Expiration: " + expirationTimeInSeconds + "s");
            
            // Use official Agora RtcTokenBuilder
            RtcTokenBuilder tokenBuilder = new RtcTokenBuilder();
            String token = tokenBuilder.buildTokenWithUid(
                appId,
                appCertificate,
                channelName,
                uid,
                role,
                privilegeExpiredTs
            );
            
            System.out.println("Generated token: " + token.substring(0, Math.min(50, token.length())) + "...");
            System.out.println("==============================");
            
            return token;
        } catch (Exception e) {
            System.err.println("Failed to generate Agora token: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to generate Agora token: " + e.getMessage(), e);
        }
    }
}