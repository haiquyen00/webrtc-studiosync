package com.example.webrtc.controller;

import com.example.webrtc.dto.AudioSyncCommand;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

/**
 * WebSocket Controller for synchronized audio playback across multiple users in a live session.
 * Handles play, pause, seek commands and broadcasts them to all participants.
 */
@Controller
public class AudioSyncController {

    /**
     * Handle play command - broadcasts to all participants in the session
     */
    @MessageMapping("/session/{sessionId}/audio.play")
    @SendTo("/topic/session/{sessionId}/audio")
    public AudioSyncCommand handlePlay(
            @DestinationVariable String sessionId,
            AudioSyncCommand command
    ) {
        command.setCommand("play");
        return command;
    }

    /**
     * Handle pause command - broadcasts to all participants in the session
     */
    @MessageMapping("/session/{sessionId}/audio.pause")
    @SendTo("/topic/session/{sessionId}/audio")
    public AudioSyncCommand handlePause(
            @DestinationVariable String sessionId,
            AudioSyncCommand command
    ) {
        command.setCommand("pause");
        return command;
    }

    /**
     * Handle seek command - broadcasts to all participants in the session
     */
    @MessageMapping("/session/{sessionId}/audio.seek")
    @SendTo("/topic/session/{sessionId}/audio")
    public AudioSyncCommand handleSeek(
            @DestinationVariable String sessionId,
            AudioSyncCommand command
    ) {
        command.setCommand("seek");
        return command;
    }

    /**
     * Handle audio loaded event - notifies all participants that a user has loaded audio
     */
    @MessageMapping("/session/{sessionId}/audio.loaded")
    @SendTo("/topic/session/{sessionId}/audio")
    public AudioSyncCommand handleAudioLoaded(
            @DestinationVariable String sessionId,
            AudioSyncCommand command
    ) {
        command.setCommand("loaded");
        return command;
    }
}
