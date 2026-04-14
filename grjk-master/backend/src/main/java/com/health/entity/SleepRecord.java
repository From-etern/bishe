package com.health.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sleep_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SleepRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long userId;
    
    @Column(nullable = false)
    private LocalDateTime sleepTime;
    
    @Column(nullable = false)
    private LocalDateTime wakeTime;
    
    @Column(nullable = false)
    private Integer duration; // minutes
    
    @Column(nullable = false)
    private Integer qualityScore; // 1-5
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
