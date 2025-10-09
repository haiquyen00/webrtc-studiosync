package com.example.webrtc.service;

import com.example.webrtc.entity.Project;
import com.example.webrtc.entity.User;
import com.example.webrtc.repository.ProjectRepository;
import com.example.webrtc.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private UserRepository userRepository;

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public Project findById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
    }

    public List<Project> getProjectsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return projectRepository.findByCreatorOrClient(user);
    }

    public List<Project> getDemoProjects() {
        return projectRepository.findByDemoScenarioIsNotNull();
    }

    @Transactional
    public Project createDemoProject(String title, String description, Long creatorId, Long clientId) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("Creator not found"));
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(description);
        project.setCreator(creator);
        project.setClient(client);
        project.setStatus(Project.ProjectStatus.IN_PROGRESS);
        project.setDemoScenario("Demo project for testing purposes");

        return projectRepository.save(project);
    }
}