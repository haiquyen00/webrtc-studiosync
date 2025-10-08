package com.example.webrtc.repository;

import com.example.webrtc.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
    List<Session> findByStatus(String status);
    List<Session> findByCreatedBy(String createdBy);
    Optional<Session> findByChannelName(String channelName);
}
