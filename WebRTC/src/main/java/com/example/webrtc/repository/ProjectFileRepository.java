package com.example.webrtc.repository;

import com.example.webrtc.entity.ProjectFile;
import com.example.webrtc.entity.Project;
import com.example.webrtc.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectFileRepository extends JpaRepository<ProjectFile, Long> {
    
    List<ProjectFile> findByProject(Project project);
    
    List<ProjectFile> findByProjectAndIsLatestVersion(Project project, Boolean isLatestVersion);
    
    List<ProjectFile> findByProjectId(Long projectId);
    
    List<ProjectFile> findByUploadedBy(User uploadedBy);
    
    List<ProjectFile> findByFileCategory(ProjectFile.FileCategory fileCategory);
    
    List<ProjectFile> findByApprovalStatus(ProjectFile.ApprovalStatus approvalStatus);
    
    @Query("SELECT f FROM ProjectFile f WHERE f.project.id = :projectId AND f.isLatestVersion = true")
    List<ProjectFile> findLatestFilesByProject(@Param("projectId") Long projectId);
    
    @Query("SELECT f FROM ProjectFile f WHERE f.project = :project AND f.fileCategory = :category AND f.isLatestVersion = true")
    List<ProjectFile> findLatestFilesByProjectAndCategory(@Param("project") Project project, @Param("category") ProjectFile.FileCategory category);
    
    @Query("SELECT f FROM ProjectFile f WHERE f.parentFile.id = :parentId ORDER BY f.version DESC")
    List<ProjectFile> findVersionsByParentFile(@Param("parentId") Long parentId);
    
    @Query("SELECT f FROM ProjectFile f WHERE f.project = :project AND f.approvalStatus = :status")
    List<ProjectFile> findByProjectAndApprovalStatus(@Param("project") Project project, @Param("status") ProjectFile.ApprovalStatus status);
    
    @Query("SELECT f FROM ProjectFile f WHERE f.project.id = :projectId AND f.approvalStatus = :status")
    List<ProjectFile> findByProjectIdAndApprovalStatus(@Param("projectId") Long projectId, @Param("status") ProjectFile.ApprovalStatus status);
    
    @Query("SELECT f FROM ProjectFile f WHERE f.project.creator = :creator AND f.approvalStatus = 'PENDING'")
    List<ProjectFile> findPendingApprovalByCreator(@Param("creator") User creator);
    
    @Query("SELECT f FROM ProjectFile f WHERE f.project.client = :client AND f.approvalStatus = 'PENDING'")
    List<ProjectFile> findPendingApprovalByClient(@Param("client") User client);
    
    @Query("SELECT f FROM ProjectFile f WHERE LOWER(f.originalFilename) LIKE LOWER(CONCAT('%', :filename, '%'))")
    List<ProjectFile> searchByFilename(@Param("filename") String filename);
    
    @Query("SELECT COUNT(f) FROM ProjectFile f WHERE f.project = :project AND f.approvalStatus = :status")
    Long countByProjectAndApprovalStatus(@Param("project") Project project, @Param("status") ProjectFile.ApprovalStatus status);
    
    @Query("SELECT f FROM ProjectFile f WHERE f.durationSeconds IS NOT NULL ORDER BY f.durationSeconds DESC")
    List<ProjectFile> findAudioFilesOrderedByDuration();
    
    Optional<ProjectFile> findByStoredFilename(String storedFilename);
}