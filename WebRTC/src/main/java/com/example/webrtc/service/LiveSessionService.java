package com.example.webrtc.service;

import com.example.webrtc.entity.LiveSession;
import com.example.webrtc.entity.Project;
import com.example.webrtc.entity.User;
import com.example.webrtc.repository.LiveSessionRepository;
import com.example.webrtc.repository.ProjectRepository;
import com.example.webrtc.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class LiveSessionService {

    @Autowired
    private LiveSessionRepository liveSessionRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Transactional
    public LiveSession createDemoSession(String title, Long projectId, Long hostId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
                
        User host = userRepository.findById(hostId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LiveSession session = new LiveSession();
        session.setId(UUID.randomUUID().toString());
        session.setTitle(title);
        session.setDescription("Demo session created via API");
        session.setProject(project);
        session.setHost(host);
        session.setAgoraChannelName("demo-" + UUID.randomUUID().toString().substring(0, 8));
        session.setAgoraAppId("demo_agora_app_id");
        session.setSessionType(LiveSession.SessionType.FEEDBACK_SESSION);
        session.setStatus(LiveSession.SessionStatus.SCHEDULED);
        session.setScheduledStart(LocalDateTime.now());
        session.setMaxParticipants(6);
        session.setCurrentParticipants(0);
        session.setRecordingEnabled(false);
        session.setDemoScenario("Basic demo session for testing");

        return liveSessionRepository.save(session);
    }

    public List<LiveSession> getDemoSessions() {
        return liveSessionRepository.findDemoSessions();
    }

    public LiveSession findById(String id) {
        return liveSessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session not found"));
    }

    public LiveSession findByChannelName(String channelName) {
        return liveSessionRepository.findByAgoraChannelName(channelName)
                .orElseThrow(() -> new RuntimeException("Session not found"));
    }

    @Transactional
    public void startSession(String sessionId) {
        LiveSession session = findById(sessionId);
        session.setStatus(LiveSession.SessionStatus.ACTIVE);
        session.setActualStart(LocalDateTime.now());
        liveSessionRepository.save(session);
    }

    @Transactional
    public void endSession(String sessionId) {
        LiveSession session = findById(sessionId);
        session.setStatus(LiveSession.SessionStatus.ENDED);
        session.setActualEnd(LocalDateTime.now());
        liveSessionRepository.save(session);
    }
}