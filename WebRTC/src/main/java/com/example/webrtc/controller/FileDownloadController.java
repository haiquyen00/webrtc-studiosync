package com.example.webrtc.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Controller for serving audio files
 */
@RestController
@RequestMapping("/uploads")
@Slf4j
public class FileDownloadController {

    private final String uploadBaseDir = "uploads/tracks";

    /**
     * Serve audio file by stored filename
     * Example: GET /uploads/tracks/1a3a6e26-6bc4-4be9-bf44-598800955055.mp3
     */
    @GetMapping("/tracks/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) {
        try {
            log.info("📥 Downloading file: {}", filename);
            
            // Try multiple possible paths
            File file = findFile(filename);
            
            if (!file.exists()) {
                log.error("❌ File not found: {}", filename);
                return ResponseEntity.notFound().build();
            }

            log.info("✅ File found at: {}", file.getAbsolutePath());
            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("audio/mpeg"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                    .header(HttpHeaders.CACHE_CONTROL, "public, max-age=3600")
                    .body(resource);

        } catch (Exception e) {
            log.error("❌ Error downloading file: {}", filename, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Try to find file in multiple possible locations
     */
    private File findFile(String filename) {
        // Try relative path first (from project root)
        Path relativePath = Paths.get(uploadBaseDir, filename);
        File file = relativePath.toFile();
        if (file.exists()) {
            return file;
        }

        // Try absolute path from current directory
        Path absolutePath = Paths.get("").toAbsolutePath().resolve(uploadBaseDir).resolve(filename);
        file = absolutePath.toFile();
        if (file.exists()) {
            return file;
        }

        // Try WebRTC subdirectory (if running from parent folder)
        Path webrtcPath = Paths.get("WebRTC", uploadBaseDir, filename);
        file = webrtcPath.toFile();
        if (file.exists()) {
            return file;
        }

        // Return the relative path as default (will fail if not found)
        return relativePath.toFile();
    }
}
