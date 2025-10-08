package com.example.webrtc.controller;

import com.example.webrtc.dto.ParticipantDto;
import com.example.webrtc.entity.Participant;
import com.example.webrtc.entity.Session;
import com.example.webrtc.service.AgoraTokenService;
import com.example.webrtc.service.SessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/sessions")
@CrossOrigin(origins = "*")
public class SessionController {

    private final SessionService sessionService;
    private final AgoraTokenService agoraTokenService;

    public SessionController(SessionService sessionService, AgoraTokenService agoraTokenService) {
        this.sessionService = sessionService;
        this.agoraTokenService = agoraTokenService;
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createSession(@RequestBody Map<String, String> request) {
        String creatorName = request.get("creatorName");
        String creatorRole = request.get("creatorRole");

        Map<String, Object> sessionData = sessionService.createSessionWithCreator(creatorName, creatorRole);
        Session session = (Session) sessionData.get("session");
        Participant creator = (Participant) sessionData.get("creator");

        // Temporarily use null token (requires App Certificate to be disabled in Agora Console)
        String token = null; // agoraTokenService.generateRtcToken(session.getChannelName(), creator.getUid(), 3600);

        Map<String, Object> response = new HashMap<>();
        response.put("sessionId", session.getId());
        response.put("channelName", session.getChannelName());
        response.put("participantId", creator.getId());
        response.put("uid", creator.getUid());
        response.put("token", token);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<Map<String, Object>> getSession(@PathVariable Long sessionId) {
        Session session = sessionService.getSession(sessionId);

        Map<String, Object> response = new HashMap<>();
        response.put("id", session.getId());
        response.put("channelName", session.getChannelName());
        response.put("createdBy", session.getCreatedBy());
        response.put("startTime", session.getStartTime());
        response.put("status", session.getStatus());

        if (session.getEndTime() != null) {
            response.put("endTime", session.getEndTime());
            response.put("durationSeconds", session.getDurationSeconds());
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{sessionId}/participants")
    public ResponseEntity<List<ParticipantDto>> getParticipants(@PathVariable Long sessionId) {
        List<ParticipantDto> participants = sessionService.getParticipants(sessionId);
        return ResponseEntity.ok(participants);
    }

    @PostMapping("/{sessionId}/join")
    public ResponseEntity<Map<String, Object>> joinSession(
            @PathVariable Long sessionId,
            @RequestBody Map<String, String> request) {

        String username = request.get("username");
        String role = request.get("role");
        int uid = new Random().nextInt(100000);

        Session session = sessionService.getSession(sessionId);
        Participant participant = sessionService.addParticipant(sessionId, username, role, uid);

        // Temporarily use null token (requires App Certificate to be disabled in Agora Console)
        String token = null; // agoraTokenService.generateRtcToken(session.getChannelName(), uid, 3600);

        Map<String, Object> response = new HashMap<>();
        response.put("sessionId", sessionId);
        response.put("channelName", session.getChannelName());
        response.put("participantId", participant.getId());
        response.put("uid", participant.getUid());
        response.put("token", token);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/participants/{participantId}/toggle-audio")
    public ResponseEntity<Void> toggleAudio(@PathVariable Long participantId) {
        sessionService.toggleAudio(participantId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/participants/{participantId}/toggle-video")
    public ResponseEntity<Void> toggleVideo(@PathVariable Long participantId) {
        sessionService.toggleVideo(participantId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{sessionId}/end")
    public ResponseEntity<Void> endSession(@PathVariable Long sessionId) {
        sessionService.endSession(sessionId);
        return ResponseEntity.ok().build();
    }
}
