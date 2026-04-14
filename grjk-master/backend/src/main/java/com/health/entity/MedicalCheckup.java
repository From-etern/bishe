package com.health.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 体检记录实体类
 */
@Data
@Entity
@Table(name = "medical_checkups")
public class MedicalCheckup {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "checkup_date", nullable = false)
    private LocalDate checkupDate;
    
    @Column(name = "hospital")
    private String hospital;
    
    // 基础指标
    @Column(name = "blood_pressure_high")
    private Integer bloodPressureHigh; // 收缩压
    
    @Column(name = "blood_pressure_low")
    private Integer bloodPressureLow; // 舒张压
    
    @Column(name = "heart_rate")
    private Integer heartRate; // 心率
    
    @Column(name = "blood_sugar")
    private Double bloodSugar; // 血糖
    
    @Column(name = "cholesterol")
    private Double cholesterol; // 总胆固醇
    
    @Column(name = "triglycerides")
    private Double triglycerides; // 甘油三酯
    
    @Column(name = "hdl")
    private Double hdl; // 高密度脂蛋白
    
    @Column(name = "ldl")
    private Double ldl; // 低密度脂蛋白
    
    @Column(name = "hemoglobin")
    private Double hemoglobin; // 血红蛋白
    
    @Column(name = "white_blood_cells")
    private Double whiteBloodCells; // 白细胞
    
    @Column(name = "platelets")
    private Double platelets; // 血小板
    
    // 肝功能
    @Column(name = "alt")
    private Double alt; // 谷丙转氨酶
    
    @Column(name = "ast")
    private Double ast; // 谷草转氨酶
    
    // 肾功能
    @Column(name = "creatinine")
    private Double creatinine; // 肌酐
    
    @Column(name = "uric_acid")
    private Double uricAcid; // 尿酸
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes; // 备注
    
    @Column(name = "created_at")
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
