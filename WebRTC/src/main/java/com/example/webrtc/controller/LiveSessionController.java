package com.example.webrtc.controller;

import com.example.webrtc.dto.response.SessionDetailDto;
import com.example.webrtc.dto.response.SessionSummaryDto;
import com.example.webrtc.entity.LiveSession;
import com.example.webrtc.mapper.EntityMapper;
import com.example.webrtc.service.AgoraTokenService;
import com.example.webrtc.service.LiveSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sessions")
@CrossOrigin(origins = "*")
public class LiveSessionController {

    @Autowired
    private LiveSessionService liveSessionService;
    
    @Autowired
    private AgoraTokenService agoraTokenService;

    @PostMapping("/demo/create")
    public ResponseEntity<SessionDetailDto> createDemoSession(
            @RequestParam String title,
            @RequestParam Long projectId,
            @RequestParam Long hostId) {
        try {
            LiveSession session = liveSessionService.createDemoSession(title, projectId, hostId);
            SessionDetailDto sessionDto = EntityMapper.toSessionDetail(session);
            return ResponseEntity.ok(sessionDto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/demo")
    public ResponseEntity<List<SessionSummaryDto>> getDemoSessions() {
        List<LiveSession> sessions = liveSessionService.getDemoSessions();
        List<SessionSummaryDto> sessionDtos = sessions.stream()
                .map(EntityMapper::toSessionSummary)
                .collect(Collectors.toList());
        return ResponseEntity.ok(sessionDtos);
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<SessionDetailDto> getSession(@PathVariable String sessionId) {
        try {
            LiveSession session = liveSessionService.findById(sessionId);
            SessionDetailDto sessionDto = EntityMapper.toSessionDetail(session);
            return ResponseEntity.ok(sessionDto);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{sessionId}/start")
    public ResponseEntity<Map<String, Object>> startSession(@PathVariable String sessionId) {
        try {
            liveSessionService.startSession(sessionId);
            LiveSession session = liveSessionService.findById(sessionId);
            
            // Generate Agora token
            String token = agoraTokenService.generateToken(session.getAgoraChannelName());
            
            SessionDetailDto sessionDto = EntityMapper.toSessionDetail(session);
            
            Map<String, Object> response = new HashMap<>();
            response.put("session", sessionDto);
            response.put("agoraToken", token);
            response.put("channelName", session.getAgoraChannelName());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/{sessionId}/end")
    public ResponseEntity<SessionDetailDto> endSession(@PathVariable String sessionId) {
        try {
            liveSessionService.endSession(sessionId);
            LiveSession session = liveSessionService.findById(sessionId);
            SessionDetailDto sessionDto = EntityMapper.toSessionDetail(session);
            return ResponseEntity.ok(sessionDto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/{sessionId}/token")
    public ResponseEntity<Map<String, String>> getAgoraToken(@PathVariable String sessionId) {
        try {
            LiveSession session = liveSessionService.findById(sessionId);
            String token = agoraTokenService.generateToken(session.getAgoraChannelName());
            
            Map<String, String> response = new HashMap<>();
            response.put("token", token);
            response.put("channelName", session.getAgoraChannelName());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}