package com.example.webrtc.controller;

import com.example.webrtc.dto.TrackDto;
import com.example.webrtc.entity.Track;
import com.example.webrtc.service.TrackService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tracks")
@CrossOrigin(origins = "*")
public class TrackController {

    private final TrackService trackService;

    public TrackController(TrackService trackService) {
        this.trackService = trackService;
    }

    @PostMapping("/{sessionId}/upload")
    public ResponseEntity<Map<String, Object>> uploadTrack(
            @PathVariable Long sessionId,
            @RequestParam("title") String title,
            @RequestParam("artist") String artist,
            @RequestParam("file") MultipartFile file) {

        try {
            Track track = trackService.uploadTrack(sessionId, title, artist, file);

            Map<String, Object> response = new HashMap<>();
            response.put("id", track.getId());
            response.put("title", track.getTitle());
            response.put("artist", track.getArtist());
            response.put("fileUrl", track.getFileUrl());
            response.put("fileSize", track.getFileSize());

            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to upload track: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<TrackDto>> getTracksBySession(@PathVariable Long sessionId) {
        List<TrackDto> tracks = trackService.getTracksBySession(sessionId);
        return ResponseEntity.ok(tracks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrackDto> getTrack(@PathVariable Long id) {
        Track track = trackService.getTrack(id);

        TrackDto trackDto = new TrackDto(
                track.getId(),
                track.getTitle(),
                track.getArtist(),
                track.getFileUrl(),
                track.getDurationSeconds(),
                track.getFileSize()
        );

        return ResponseEntity.ok(trackDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrack(@PathVariable Long id) {
        try {
            trackService.deleteTrack(id);
            return ResponseEntity.ok().build();
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<TrackDto> updateTrack(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        String title = (String) request.get("title");
        String artist = (String) request.get("artist");
        Integer durationSeconds = (Integer) request.get("durationSeconds");

        Track updatedTrack = trackService.updateTrackMetadata(id, title, artist, durationSeconds);

        TrackDto trackDto = new TrackDto(
                updatedTrack.getId(),
                updatedTrack.getTitle(),
                updatedTrack.getArtist(),
                updatedTrack.getFileUrl(),
                updatedTrack.getDurationSeconds(),
                updatedTrack.getFileSize()
        );

        return ResponseEntity.ok(trackDto);
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<byte[]> downloadTrack(@PathVariable String fileName) {
        try {
            byte[] fileContent = trackService.getTrackFile(fileName);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", fileName);

            return new ResponseEntity<>(fileContent, headers, HttpStatus.OK);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
