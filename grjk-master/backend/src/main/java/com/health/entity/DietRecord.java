package com.health.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "diet_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DietRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long userId;
    
    @Column(nullable = false)
    private String foodName;
    
    @Column(nullable = false)
    private Double amount; // g
    
    @Column(nullable = false)
    private Double calories; // kcal
    
    @Column(nullable = false)
    private LocalDateTime recordTime;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
