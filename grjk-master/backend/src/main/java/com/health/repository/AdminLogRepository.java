package com.health.repository;

import com.health.entity.AdminLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AdminLogRepository extends JpaRepository<AdminLog, Long> {
    
    Page<AdminLog> findByAdminIdOrderByCreatedAtDesc(Long adminId, Pageable pageable);
    
    Page<AdminLog> findByAdminNameContainingOrderByCreatedAtDesc(String adminName, Pageable pageable);
    
    Page<AdminLog> findByActionContainingOrderByCreatedAtDesc(String action, Pageable pageable);
    
    Page<AdminLog> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end, Pageable pageable);
    
    Page<AdminLog> findByAdminNameContainingAndActionContainingOrderByCreatedAtDesc(String adminName, String action, Pageable pageable);
    
    List<AdminLog> findTop100ByOrderByCreatedAtDesc();
}
