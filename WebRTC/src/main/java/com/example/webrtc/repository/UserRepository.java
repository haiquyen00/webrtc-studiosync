package com.example.webrtc.repository;

import com.example.webrtc.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByDemoLoginToken(String demoLoginToken);
    
    List<User> findByRole(User.UserRole role);
    
    List<User> findByIsDemoAccount(Boolean isDemoAccount);
    
    List<User> findByStatus(User.UserStatus status);
    
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.status = :status")
    List<User> findByRoleAndStatus(@Param("role") User.UserRole role, @Param("status") User.UserStatus status);
    
    @Query("SELECT u FROM User u WHERE u.isDemoAccount = true AND u.role = :role")
    List<User> findDemoUsersByRole(@Param("role") User.UserRole role);
    
    @Query("SELECT u FROM User u WHERE LOWER(u.fullName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(u.username) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> searchByNameOrUsername(@Param("name") String name);
    
    boolean existsByEmail(String email);
    
    boolean existsByUsername(String username);
}