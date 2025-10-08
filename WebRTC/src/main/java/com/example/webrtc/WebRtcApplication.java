package com.example.webrtc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class WebRtcApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebRtcApplication.class, args);
    }

}
