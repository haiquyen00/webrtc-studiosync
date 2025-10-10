package com.example.webrtc.service;

import com.example.webrtc.dto.ProjectFileDTO;
import com.example.webrtc.entity.ProjectFile;
import com.example.webrtc.repository.ProjectFileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service layer for ProjectFile operations
 * Handles DTO conversion, file existence checks, and business logic
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectFileService {

    private final ProjectFileRepository projectFileRepository;
    
    @Value("${file.upload-dir:uploads/tracks}")
    private String uploadDir;

    /**
     * Get all approved audio files for a project (only files that exist on disk)
     */
    public List<ProjectFileDTO> getApprovedAudioFiles(Long projectId) {
        log.info("📁 Fetching approved audio files for project {}", projectId);
        
        List<ProjectFile> files = projectFileRepository.findByProjectIdAndApprovalStatus(
                projectId, 
                ProjectFile.ApprovalStatus.APPROVED
        );
        
        return files.stream()
                .filter(this::isAudioFile)
                .map(this::convertToDTO)
                .filter(dto -> dto.getFileExists()) // Only return files that exist on disk
                .collect(Collectors.toList());
    }

    /**
     * Get a specific file by ID with DTO
     */
    public Optional<ProjectFileDTO> getFileById(Long fileId) {
        return projectFileRepository.findById(fileId)
                .map(this::convertToDTO);
    }

    /**
     * Check if file is audio type based on MIME type
     */
    private boolean isAudioFile(ProjectFile file) {
        return file.getMimeType() != null && file.getMimeType().startsWith("audio/");
    }

    /**
     * Check if file physically exists on disk
     */
    private boolean fileExists(String filePath) {
        if (filePath == null) return false;
        
        // Try absolute path first
        File file = new File(filePath);
        if (file.exists()) {
            return true;
        }
        
        // Try relative to upload directory
        String relativePath = filePath.replace("/uploads/tracks/", "");
        File relativeFile = new File(uploadDir, relativePath);
        return relativeFile.exists();
    }

    /**
     * Convert ProjectFile entity to DTO
     */
    private ProjectFileDTO convertToDTO(ProjectFile file) {
        boolean exists = fileExists(file.getFilePath());
        
        ProjectFileDTO dto = ProjectFileDTO.builder()
                .id(file.getId())
                .projectId(file.getProject() != null ? file.getProject().getId() : null)
                .projectTitle(file.getProject() != null ? file.getProject().getTitle() : null)
                .originalFilename(file.getOriginalFilename())
                .storedFilename(file.getStoredFilename())
                .filePath("/uploads/tracks/" + file.getStoredFilename()) // Use HTTP path instead of file system path
                .fileSize(file.getFileSize())
                .mimeType(file.getMimeType())
                .durationSeconds(file.getDurationSeconds())
                .sampleRate(file.getSampleRate())
                .bitRate(file.getBitRate())
                .version(file.getVersion())
                .isLatestVersion(file.getIsLatestVersion())
                .approvalStatus(file.getApprovalStatus() != null ? file.getApprovalStatus().name() : null)
                .fileCategory(file.getFileCategory() != null ? file.getFileCategory().name() : null)
                .uploadedById(file.getUploadedBy() != null ? file.getUploadedBy().getId() : null)
                .uploadedByUsername(file.getUploadedBy() != null ? file.getUploadedBy().getUsername() : null)
                .createdAt(file.getCreatedAt())
                .fileExists(exists)
                .downloadUrl(exists ? "/uploads/tracks/" + file.getStoredFilename() : null)
                .build();
        
        if (!exists) {
            log.warn("⚠️ File not found on disk: {}", file.getFilePath());
        }
        
        return dto;
    }
}
