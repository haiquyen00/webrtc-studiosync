package com.example.webrtc.service;

import com.example.webrtc.entity.Participant;
import com.example.webrtc.entity.Session;
import com.example.webrtc.dto.ParticipantDto;
import com.example.webrtc.repository.ParticipantRepository;
import com.example.webrtc.repository.SessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final ParticipantRepository participantRepository;

    public SessionService(SessionRepository sessionRepository, ParticipantRepository participantRepository) {
        this.sessionRepository = sessionRepository;
        this.participantRepository = participantRepository;
    }

    @Transactional
    public Session createSession(String creatorName, String creatorRole) {
        Session session = new Session();
        session.setChannelName("channel-" + UUID.randomUUID().toString());
        session.setCreatedBy(creatorName);
        session.setStartTime(LocalDateTime.now());
        session.setStatus("ACTIVE");

        Session savedSession = sessionRepository.save(session);

        // Add creator as first participant
        Participant creator = new Participant();
        creator.setUsername(creatorName);
        creator.setRole(creatorRole);
        creator.setUid(generateUid());
        creator.setSession(savedSession);
        creator.setAudioEnabled(true);
        creator.setVideoEnabled(true);

        participantRepository.save(creator);

        return savedSession;
    }
    
    // New method to create session and return creator info
    @Transactional
    public Map<String, Object> createSessionWithCreator(String creatorName, String creatorRole) {
        Session session = new Session();
        session.setChannelName("channel-" + UUID.randomUUID().toString());
        session.setCreatedBy(creatorName);
        session.setStartTime(LocalDateTime.now());
        session.setStatus("ACTIVE");

        Session savedSession = sessionRepository.save(session);

        // Add creator as first participant
        Participant creator = new Participant();
        creator.setUsername(creatorName);
        creator.setRole(creatorRole);
        creator.setUid(generateUid());
        creator.setSession(savedSession);
        creator.setAudioEnabled(true);
        creator.setVideoEnabled(true);

        Participant savedCreator = participantRepository.save(creator);
        
        Map<String, Object> result = new HashMap<>();
        result.put("session", savedSession);
        result.put("creator", savedCreator);
        
        return result;
    }

    public Session getSession(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
    }

    @Transactional
    public Participant addParticipant(Long sessionId, String username, String role, int uid) {
        Session session = getSession(sessionId);

        Participant participant = new Participant();
        participant.setUsername(username);
        participant.setRole(role);
        participant.setUid(uid);
        participant.setSession(session);
        participant.setAudioEnabled(true);
        participant.setVideoEnabled(true);

        return participantRepository.save(participant);
    }

    public List<ParticipantDto> getParticipants(Long sessionId) {
        Session session = getSession(sessionId);

        return session.getParticipants().stream()
                .map(p -> new ParticipantDto(
                        p.getId(),
                        p.getUsername(),
                        p.getRole(),
                        p.getAudioEnabled(),
                        p.getVideoEnabled(),
                        p.getUid()
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public void toggleAudio(Long participantId) {
        Participant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));
        participant.setAudioEnabled(!participant.getAudioEnabled());
        participantRepository.save(participant);
    }

    @Transactional
    public void toggleVideo(Long participantId) {
        Participant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));
        participant.setVideoEnabled(!participant.getVideoEnabled());
        participantRepository.save(participant);
    }

    @Transactional
    public void endSession(Long sessionId) {
        Session session = getSession(sessionId);
        session.setStatus("ENDED");
        session.setEndTime(LocalDateTime.now());

        // Calculate duration in seconds
        long duration = java.time.Duration.between(
                session.getStartTime(),
                session.getEndTime()
        ).getSeconds();
        session.setDurationSeconds((int) duration);

        sessionRepository.save(session);
    }

    private int generateUid() {
        return (int) (Math.random() * 100000);
    }
}