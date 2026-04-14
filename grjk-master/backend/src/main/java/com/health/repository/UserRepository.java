package com.health.repository;

import com.health.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    // Admin queries
    Page<User> findByUsernameContainingOrEmailContaining(String username, String email, Pageable pageable);
    
    Page<User> findByRole(String role, Pageable pageable);
    
    Page<User> findByStatus(String status, Pageable pageable);
    
    Long countByCreatedAtAfter(LocalDateTime dateTime);
    
    Long countByLastLoginTimeAfter(LocalDateTime dateTime);
}
