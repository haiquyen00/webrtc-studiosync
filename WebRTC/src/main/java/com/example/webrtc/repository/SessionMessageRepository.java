package com.example.webrtc.repository;

import com.example.webrtc.entity.SessionMessage;
import com.example.webrtc.entity.LiveSession;
import com.example.webrtc.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SessionMessageRepository extends JpaRepository<SessionMessage, Long> {
    
    List<SessionMessage> findByLiveSession(LiveSession liveSession);
    
    List<SessionMessage> findBySender(User sender);
    
    List<SessionMessage> findByMessageType(SessionMessage.MessageType messageType);
    
    @Query("SELECT m FROM SessionMessage m WHERE m.liveSession.id = :sessionId ORDER BY m.createdAt ASC")
    List<SessionMessage> findBySessionIdOrderByCreatedAtAsc(@Param("sessionId") String sessionId);
    
    @Query("SELECT m FROM SessionMessage m WHERE m.liveSession = :session AND m.messageType = :type")
    List<SessionMessage> findBySessionAndMessageType(@Param("session") LiveSession session, @Param("type") SessionMessage.MessageType type);
    
    @Query("SELECT m FROM SessionMessage m WHERE m.replyToMessage.id = :messageId ORDER BY m.createdAt ASC")
    List<SessionMessage> findRepliesByMessage(@Param("messageId") Long messageId);
    
    @Query("SELECT m FROM SessionMessage m WHERE m.liveSession.id = :sessionId AND m.createdAt >= :since")
    List<SessionMessage> findRecentMessages(@Param("sessionId") String sessionId, @Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(m) FROM SessionMessage m WHERE m.liveSession = :session")
    Long countMessagesBySession(@Param("session") LiveSession session);
    
    @Query("SELECT m FROM SessionMessage m WHERE m.liveSession.id = :sessionId AND m.messageType = 'SYSTEM' ORDER BY m.createdAt DESC")
    List<SessionMessage> findSystemMessagesBySession(@Param("sessionId") String sessionId);
    
    @Query("SELECT m FROM SessionMessage m WHERE m.liveSession.id = :sessionId AND m.messageType = 'FILE_SHARE' ORDER BY m.createdAt DESC")
    List<SessionMessage> findFileShareMessagesBySession(@Param("sessionId") String sessionId);
}