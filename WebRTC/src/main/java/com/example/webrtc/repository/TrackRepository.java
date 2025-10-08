package com.example.webrtc.repository;

import com.example.webrtc.entity.Track;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrackRepository extends JpaRepository<Track, Long> {
    List<Track> findBySessionId(Long sessionId);
    List<Track> findBySessionIdOrderByUploadedAtDesc(Long sessionId);
}
