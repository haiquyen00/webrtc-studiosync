package com.example.webrtc.repository;

import com.example.webrtc.entity.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, Long> {
    List<Participant> findBySessionId(Long sessionId);
    Optional<Participant> findByUid(Integer uid);
    boolean existsByUid(Integer uid);
}
