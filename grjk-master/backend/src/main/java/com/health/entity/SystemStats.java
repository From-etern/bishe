package com.health.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_stats")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemStats {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "stat_date", nullable = false, unique = true)
    private LocalDate statDate;
    
    @Column(name = "total_users")
    private Integer totalUsers = 0;
    
    @Column(name = "new_users")
    private Integer newUsers = 0;
    
    @Column(name = "active_users")
    private Integer activeUsers = 0;
    
    @Column(name = "total_records")
    private Integer totalRecords = 0;
    
    @Column(name = "new_records")
    private Integer newRecords = 0;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
