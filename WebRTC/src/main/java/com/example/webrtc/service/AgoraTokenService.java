package com.example.webrtc.service;

import org.springframework.stereotype.Service;
import com.example.webrtc.config.AgoraConfig;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

@Service
public class AgoraTokenService {

    private final AgoraConfig agoraConfig;

    public AgoraTokenService(AgoraConfig agoraConfig) {
        this.agoraConfig = agoraConfig;
    }

    public String generateRtcToken(String channelName, int uid, int expirationTimeInSeconds) {
        try {
            int privilegeExpiredTs = (int)(System.currentTimeMillis() / 1000) + expirationTimeInSeconds;
            
            System.out.println("Attempting to generate token with:");
            System.out.println("AppId: " + agoraConfig.getAppId());
            System.out.println("AppCertificate: " + agoraConfig.getAppCertificate());
            System.out.println("Channel: " + channelName);
            System.out.println("UID: " + uid);
            
            // Simple Agora RTC Token generation
            String version = "007";
            String appId = agoraConfig.getAppId();
            String appCertificate = agoraConfig.getAppCertificate();
            
            // Build the token content
            String content = version + appId + String.valueOf(uid) + channelName + String.valueOf(privilegeExpiredTs);
            
            // Create signature using HMAC-SHA256
            String signature = hmacSha256(content, appCertificate);
            
            // Build final token
            String token = version + appId + signature + content;
            String result = Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
            
            System.out.println("Generated token for channel: " + channelName + ", uid: " + uid);
            System.out.println("Token: " + result);
            return result;
        } catch (Exception e) {
            System.err.println("Failed to generate Agora token: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to generate Agora token", e);
        }
    }
    
    private String hmacSha256(String message, String secret) {
        try {
            Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
            SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256_HMAC.init(secret_key);
            byte[] hash = sha256_HMAC.doFinal(message.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate HMAC-SHA256", e);
        }
    }
    
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}