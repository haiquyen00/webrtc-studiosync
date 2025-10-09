package com.example.webrtc.repository;

import com.example.webrtc.entity.SessionParticipant;
import com.example.webrtc.entity.LiveSession;
import com.example.webrtc.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SessionParticipantRepository extends JpaRepository<SessionParticipant, Long> {
    
    List<SessionParticipant> findByLiveSession(LiveSession liveSession);
    
    List<SessionParticipant> findByUser(User user);
    
    Optional<SessionParticipant> findByLiveSessionAndUser(LiveSession liveSession, User user);
    
    List<SessionParticipant> findByParticipantRole(SessionParticipant.ParticipantRole role);
    
    List<SessionParticipant> findByInvitationStatus(SessionParticipant.InvitationStatus status);
    
    @Query("SELECT p FROM SessionParticipant p WHERE p.liveSession.id = :sessionId")
    List<SessionParticipant> findBySessionId(@Param("sessionId") String sessionId);
    
    @Query("SELECT p FROM SessionParticipant p WHERE p.liveSession = :session AND p.invitationStatus = :status")
    List<SessionParticipant> findBySessionAndInvitationStatus(@Param("session") LiveSession session, @Param("status") SessionParticipant.InvitationStatus status);
    
    @Query("SELECT p FROM SessionParticipant p WHERE p.liveSession = :session AND p.isOnline = true")
    List<SessionParticipant> findOnlineParticipants(@Param("session") LiveSession session);
    
    @Query("SELECT p FROM SessionParticipant p WHERE p.user = :user AND p.invitationStatus = 'ACCEPTED'")
    List<SessionParticipant> findAcceptedSessionsByUser(@Param("user") User user);
    
    @Query("SELECT COUNT(p) FROM SessionParticipant p WHERE p.liveSession = :session AND p.invitationStatus = 'ACCEPTED'")
    Long countAcceptedParticipants(@Param("session") LiveSession session);
    
    @Query("SELECT COUNT(p) FROM SessionParticipant p WHERE p.liveSession = :session AND p.isOnline = true")
    Long countOnlineParticipants(@Param("session") LiveSession session);
    
    @Query("SELECT p FROM SessionParticipant p WHERE p.agoraUid = :uid")
    Optional<SessionParticipant> findByAgoraUid(@Param("uid") Integer uid);
    
    @Query("SELECT p FROM SessionParticipant p WHERE p.liveSession.id = :sessionId AND p.participantRole = :role")
    List<SessionParticipant> findBySessionIdAndRole(@Param("sessionId") String sessionId, @Param("role") SessionParticipant.ParticipantRole role);
}