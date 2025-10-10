package com.example.webrtc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for audio synchronization commands sent via WebSocket.
 * Used to coordinate playback state (play/pause/seek) across multiple users.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AudioSyncCommand {
    
    /**
     * Command type: "play", "pause", "seek", "loaded"
     */
    private String command;
    
    /**
     * Current playback position in seconds
     */
    private Double currentTime;
    
    /**
     * User ID who initiated the command
     */
    private Long userId;
    
    /**
     * Username for display purposes
     */
    private String username;
    
    /**
     * File ID being played (for multi-track support)
     */
    private Long fileId;
    
    /**
     * Timestamp when command was sent (for latency compensation)
     */
    private Long timestamp;
}
