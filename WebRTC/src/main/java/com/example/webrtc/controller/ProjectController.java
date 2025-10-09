package com.example.webrtc.controller;

import com.example.webrtc.dto.response.ProjectDetailDto;
import com.example.webrtc.dto.response.ProjectSummaryDto;
import com.example.webrtc.entity.Project;
import com.example.webrtc.mapper.EntityMapper;
import com.example.webrtc.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = "*")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @GetMapping
    public ResponseEntity<List<ProjectSummaryDto>> getAllProjects() {
        List<Project> projects = projectService.getAllProjects();
        List<ProjectSummaryDto> projectDtos = projects.stream()
                .map(EntityMapper::toProjectSummary)
                .collect(Collectors.toList());
        return ResponseEntity.ok(projectDtos);
    }

    @GetMapping("/demo")
    public ResponseEntity<List<ProjectSummaryDto>> getDemoProjects() {
        List<Project> projects = projectService.getDemoProjects();
        List<ProjectSummaryDto> projectDtos = projects.stream()
                .map(EntityMapper::toProjectSummary)
                .collect(Collectors.toList());
        return ResponseEntity.ok(projectDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectDetailDto> getProject(@PathVariable Long id) {
        try {
            Project project = projectService.findById(id);
            ProjectDetailDto projectDto = EntityMapper.toProjectDetail(project);
            return ResponseEntity.ok(projectDto);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ProjectSummaryDto>> getProjectsByUser(@PathVariable Long userId) {
        try {
            List<Project> projects = projectService.getProjectsByUser(userId);
            List<ProjectSummaryDto> projectDtos = projects.stream()
                    .map(EntityMapper::toProjectSummary)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(projectDtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/demo/create")
    public ResponseEntity<ProjectDetailDto> createDemoProject(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam Long creatorId,
            @RequestParam Long clientId) {
        try {
            Project project = projectService.createDemoProject(title, description, creatorId, clientId);
            ProjectDetailDto projectDto = EntityMapper.toProjectDetail(project);
            return ResponseEntity.ok(projectDto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}