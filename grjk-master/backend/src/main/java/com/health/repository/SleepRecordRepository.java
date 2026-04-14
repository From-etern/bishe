package com.health.repository;

import com.health.entity.SleepRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SleepRecordRepository extends JpaRepository<SleepRecord, Long> {
    
    List<SleepRecord> findByUserIdOrderBySleepTimeDesc(Long userId);
    
    @Query("SELECT s FROM SleepRecord s WHERE s.userId = :userId AND s.sleepTime BETWEEN :startTime AND :endTime ORDER BY s.sleepTime DESC")
    List<SleepRecord> findByUserIdAndSleepTimeBetween(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    Long countByUserId(Long userId);
    
    Long countBySleepTimeAfter(LocalDateTime dateTime);
}
