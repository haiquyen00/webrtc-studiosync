package com.example.webrtc.service;

import com.example.webrtc.dto.TrackDto;
import com.example.webrtc.entity.Session;
import com.example.webrtc.entity.Track;
import com.example.webrtc.repository.SessionRepository;
import com.example.webrtc.repository.TrackRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TrackService {

    private final TrackRepository trackRepository;
    private final SessionRepository sessionRepository;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${application.base-url:http://localhost:8080}")
    private String baseUrl;

    public TrackService(TrackRepository trackRepository, SessionRepository sessionRepository) {
        this.trackRepository = trackRepository;
        this.sessionRepository = sessionRepository;
    }

    @Transactional
    public Track uploadTrack(Long sessionId, String title, String artist, MultipartFile file) throws IOException {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        // Create directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique file name
        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = UUID.randomUUID().toString() + fileExtension;

        // Save file to disk
        Path filePath = uploadPath.resolve(newFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Create track entity
        Track track = new Track();
        track.setTitle(title);
        track.setArtist(artist);
        track.setFileName(newFilename);
        track.setFilePath(filePath.toString());
        track.setFileUrl(baseUrl + "/tracks/download/" + newFilename);
        track.setFileSize(file.getSize());
        track.setSession(session);

        return trackRepository.save(track);
    }

    public Track getTrack(Long trackId) {
        return trackRepository.findById(trackId)
                .orElseThrow(() -> new RuntimeException("Track not found"));
    }

    public List<TrackDto> getTracksBySession(Long sessionId) {
        List<Track> tracks = trackRepository.findBySessionIdOrderByUploadedAtDesc(sessionId);

        return tracks.stream()
                .map(track -> new TrackDto(
                        track.getId(),
                        track.getTitle(),
                        track.getArtist(),
                        track.getFileUrl(),
                        track.getDurationSeconds(),
                        track.getFileSize()
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteTrack(Long trackId) throws IOException {
        Track track = getTrack(trackId);

        // Delete file from disk
        Path filePath = Paths.get(track.getFilePath());
        Files.deleteIfExists(filePath);

        // Delete from database
        trackRepository.delete(track);
    }

    @Transactional
    public Track updateTrackMetadata(Long trackId, String title, String artist, Integer durationSeconds) {
        Track track = getTrack(trackId);

        if (title != null) {
            track.setTitle(title);
        }

        if (artist != null) {
            track.setArtist(artist);
        }

        if (durationSeconds != null) {
            track.setDurationSeconds(durationSeconds);
        }

        return trackRepository.save(track);
    }

    public byte[] getTrackFile(String fileName) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(fileName);
        return Files.readAllBytes(filePath);
    }
}
