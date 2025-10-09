package com.example.webrtc.repository;

import com.example.webrtc.entity.FileComment;
import com.example.webrtc.entity.ProjectFile;
import com.example.webrtc.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface FileCommentRepository extends JpaRepository<FileComment, Long> {
    
    List<FileComment> findByFile(ProjectFile file);
    
    List<FileComment> findByUser(User user);
    
    List<FileComment> findBySessionId(String sessionId);
    
    List<FileComment> findByCommentType(FileComment.CommentType commentType);
    
    @Query("SELECT c FROM FileComment c WHERE c.file.id = :fileId ORDER BY c.createdAt DESC")
    List<FileComment> findByFileIdOrderByCreatedAtDesc(@Param("fileId") Long fileId);
    
    @Query("SELECT c FROM FileComment c WHERE c.file = :file AND c.parentComment IS NULL ORDER BY c.timestampSeconds ASC, c.createdAt ASC")
    List<FileComment> findTopLevelCommentsByFile(@Param("file") ProjectFile file);
    
    @Query("SELECT c FROM FileComment c WHERE c.file = :file AND c.timestampSeconds IS NOT NULL ORDER BY c.timestampSeconds ASC")
    List<FileComment> findTimelineCommentsByFile(@Param("file") ProjectFile file);
    
    @Query("SELECT c FROM FileComment c WHERE c.file = :file AND c.timestampSeconds IS NULL ORDER BY c.createdAt DESC")
    List<FileComment> findGeneralCommentsByFile(@Param("file") ProjectFile file);
    
    @Query("SELECT c FROM FileComment c WHERE c.parentComment.id = :parentId ORDER BY c.createdAt ASC")
    List<FileComment> findRepliesByParentComment(@Param("parentId") Long parentId);
    
    @Query("SELECT c FROM FileComment c WHERE c.file = :file AND c.timestampSeconds BETWEEN :startTime AND :endTime")
    List<FileComment> findCommentsByTimeRange(@Param("file") ProjectFile file, @Param("startTime") BigDecimal startTime, @Param("endTime") BigDecimal endTime);
    
    @Query("SELECT c FROM FileComment c WHERE c.sessionId = :sessionId ORDER BY c.createdAt DESC")
    List<FileComment> findBySessionIdOrderByCreatedAtDesc(@Param("sessionId") String sessionId);
    
    @Query("SELECT c FROM FileComment c WHERE c.isResolved = false AND c.file.project.id = :projectId")
    List<FileComment> findUnresolvedCommentsByProject(@Param("projectId") Long projectId);
    
    @Query("SELECT COUNT(c) FROM FileComment c WHERE c.file = :file AND c.isResolved = false")
    Long countUnresolvedCommentsByFile(@Param("file") ProjectFile file);
    
    @Query("SELECT COUNT(c) FROM FileComment c WHERE c.sessionId = :sessionId")
    Long countCommentsBySession(@Param("sessionId") String sessionId);
    
    @Query("SELECT c FROM FileComment c WHERE c.user = :user AND c.createdAt >= CURRENT_DATE")
    List<FileComment> findTodaysCommentsByUser(@Param("user") User user);
}