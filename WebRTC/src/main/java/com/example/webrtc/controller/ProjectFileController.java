package com.example.webrtc.controller;

import com.example.webrtc.dto.ProjectFileDTO;
import com.example.webrtc.service.ProjectFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing project files (audio tracks, references, etc.)
 * Returns lightweight DTOs instead of full entities
 */
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class ProjectFileController {

    private final ProjectFileService projectFileService;

    /**
     * Get all approved audio files for a project (only files that exist on disk)
     * Returns lightweight DTOs without circular references
     */
    @GetMapping("/{projectId}/files")
    public ResponseEntity<List<ProjectFileDTO>> getProjectFiles(@PathVariable Long projectId) {
        log.info("📂 GET /api/projects/{}/files - Fetching approved audio files", projectId);
        List<ProjectFileDTO> files = projectFileService.getApprovedAudioFiles(projectId);
        log.info("✅ Found {} audio files", files.size());
        return ResponseEntity.ok(files);
    }

    /**
     * Get a specific file by ID
     */
    @GetMapping("/files/{fileId}")
    public ResponseEntity<ProjectFileDTO> getFileById(@PathVariable Long fileId) {
        log.info("📄 GET /api/projects/files/{} - Fetching file", fileId);
        return projectFileService.getFileById(fileId)
                .map(dto -> {
                    log.info("✅ File found: {}", dto.getOriginalFilename());
                    return ResponseEntity.ok(dto);
                })
                .orElseGet(() -> {
                    log.warn("❌ File not found: {}", fileId);
                    return ResponseEntity.notFound().build();
                });
    }
}
