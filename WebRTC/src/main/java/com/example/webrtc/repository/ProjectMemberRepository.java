package com.example.webrtc.repository;

import com.example.webrtc.entity.ProjectMember;
import com.example.webrtc.entity.Project;
import com.example.webrtc.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {
    
    List<ProjectMember> findByProject(Project project);
    
    List<ProjectMember> findByUser(User user);
    
    List<ProjectMember> findByProjectRole(ProjectMember.ProjectRole role);
    
    Optional<ProjectMember> findByProjectAndUser(Project project, User user);
    
    @Query("SELECT pm FROM ProjectMember pm WHERE pm.project.id = :projectId")
    List<ProjectMember> findByProjectId(@Param("projectId") Long projectId);
    
    @Query("SELECT pm FROM ProjectMember pm WHERE pm.project = :project AND pm.projectRole = :role")
    List<ProjectMember> findByProjectAndRole(@Param("project") Project project, @Param("role") ProjectMember.ProjectRole role);
    
    @Query("SELECT pm FROM ProjectMember pm WHERE pm.user = :user AND pm.canHostSessions = true")
    List<ProjectMember> findByUserAndCanHostSessions(@Param("user") User user);
    
    @Query("SELECT pm FROM ProjectMember pm WHERE pm.project = :project AND pm.canUploadFiles = true")
    List<ProjectMember> findByProjectAndCanUploadFiles(@Param("project") Project project);
    
    @Query("SELECT COUNT(pm) FROM ProjectMember pm WHERE pm.project = :project")
    Long countByProject(@Param("project") Project project);
    
    @Query("SELECT pm.project FROM ProjectMember pm WHERE pm.user = :user")
    List<Project> findProjectsByUser(@Param("user") User user);
    
    boolean existsByProjectAndUser(Project project, User user);
}