package com.example.webrtc.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
@Data
@Configuration
@ConfigurationProperties(prefix = "agora")
public class AgoraConfig {
    private String appId;
    private String appCertificate;
}