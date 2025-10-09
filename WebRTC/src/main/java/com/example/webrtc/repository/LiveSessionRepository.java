package com.example.webrtc.repository;

import com.example.webrtc.entity.LiveSession;
import com.example.webrtc.entity.Project;
import com.example.webrtc.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LiveSessionRepository extends JpaRepository<LiveSession, String> {
    
    Optional<LiveSession> findByAgoraChannelName(String agoraChannelName);
    
    List<LiveSession> findByProject(Project project);
    
    List<LiveSession> findByHost(User host);
    
    List<LiveSession> findByStatus(LiveSession.SessionStatus status);
    
    List<LiveSession> findBySessionType(LiveSession.SessionType sessionType);
    
    Optional<LiveSession> findByDemoScenario(String demoScenario);
    
    @Query("SELECT s FROM LiveSession s WHERE s.project.id = :projectId ORDER BY s.createdAt DESC")
    List<LiveSession> findByProjectIdOrderByCreatedAtDesc(@Param("projectId") Long projectId);
    
    @Query("SELECT s FROM LiveSession s WHERE s.host = :host AND s.status = :status")
    List<LiveSession> findByHostAndStatus(@Param("host") User host, @Param("status") LiveSession.SessionStatus status);
    
    @Query("SELECT s FROM LiveSession s WHERE s.status = 'ACTIVE' OR s.status = 'SCHEDULED'")
    List<LiveSession> findActiveSessions();
    
    @Query("SELECT s FROM LiveSession s WHERE s.scheduledStart BETWEEN :start AND :end")
    List<LiveSession> findByScheduledStartBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT DISTINCT s FROM LiveSession s " +
           "JOIN s.participants p " +
           "WHERE p.user = :user AND p.invitationStatus = 'ACCEPTED'")
    List<LiveSession> findByParticipantUser(@Param("user") User user);
    
    @Query("SELECT s FROM LiveSession s WHERE s.project.creator = :creator OR s.project.client = :creator")
    List<LiveSession> findByProjectCreatorOrClient(@Param("creator") User creator);
    
    @Query("SELECT COUNT(s) FROM LiveSession s WHERE s.host = :host AND s.status = :status")
    Long countByHostAndStatus(@Param("host") User host, @Param("status") LiveSession.SessionStatus status);
    
    @Query("SELECT s FROM LiveSession s WHERE s.demoScenario IS NOT NULL ORDER BY s.createdAt DESC")
    List<LiveSession> findDemoSessions();
}