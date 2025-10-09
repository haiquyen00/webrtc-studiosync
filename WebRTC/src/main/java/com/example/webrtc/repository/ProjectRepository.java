package com.example.webrtc.repository;

import com.example.webrtc.entity.Project;
import com.example.webrtc.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    List<Project> findByCreator(User creator);
    
    List<Project> findByClient(User client);
    
    List<Project> findByStatus(Project.ProjectStatus status);
    
    List<Project> findByGenre(String genre);
    
    List<Project> findByIsDemoProject(Boolean isDemoProject);
    
    List<Project> findByDemoScenarioIsNotNull();
    
    Optional<Project> findByDemoScenario(String demoScenario);
    
    @Query("SELECT p FROM Project p WHERE p.creator = :user OR p.client = :user")
    List<Project> findByCreatorOrClient(@Param("user") User user);
    
    @Query("SELECT DISTINCT p FROM Project p " +
           "LEFT JOIN p.members pm " +
           "WHERE p.creator = :user OR p.client = :user OR pm.user = :user")
    List<Project> findByUserInvolvement(@Param("user") User user);
    
    @Query("SELECT p FROM Project p WHERE p.status = :status AND p.creator = :creator")
    List<Project> findByStatusAndCreator(@Param("status") Project.ProjectStatus status, @Param("creator") User creator);
    
    @Query("SELECT p FROM Project p WHERE p.isDemoProject = true AND p.demoScenario = :scenario")
    List<Project> findDemoProjectsByScenario(@Param("scenario") String scenario);
    
    @Query("SELECT p FROM Project p WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Project> searchByTitleOrDescription(@Param("keyword") String keyword);
    
    @Query("SELECT COUNT(p) FROM Project p WHERE p.creator = :creator AND p.status = :status")
    Long countByCreatorAndStatus(@Param("creator") User creator, @Param("status") Project.ProjectStatus status);
    
    @Query("SELECT p FROM Project p WHERE p.status IN ('IN_PROGRESS', 'REVISION') ORDER BY p.updatedAt DESC")
    List<Project> findActiveProjects();
}