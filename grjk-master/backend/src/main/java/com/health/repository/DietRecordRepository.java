package com.health.repository;

import com.health.entity.DietRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DietRecordRepository extends JpaRepository<DietRecord, Long> {
    
    List<DietRecord> findByUserIdOrderByRecordTimeDesc(Long userId);
    
    @Query("SELECT d FROM DietRecord d WHERE d.userId = :userId AND d.recordTime BETWEEN :startTime AND :endTime ORDER BY d.recordTime DESC")
    List<DietRecord> findByUserIdAndRecordTimeBetween(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    Long countByUserId(Long userId);
    
    Long countByRecordTimeAfter(LocalDateTime dateTime);
}
