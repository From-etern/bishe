package com.health.repository;

import com.health.entity.ExerciseRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExerciseRecordRepository extends JpaRepository<ExerciseRecord, Long> {
    
    List<ExerciseRecord> findByUserIdOrderByRecordTimeDesc(Long userId);
    
    List<ExerciseRecord> findByUserIdAndRecordTimeBetweenOrderByRecordTimeDesc(
            Long userId, LocalDateTime startTime, LocalDateTime endTime);
    
    @Query("SELECT SUM(e.duration) FROM ExerciseRecord e WHERE e.userId = :userId " +
           "AND e.recordTime BETWEEN :startTime AND :endTime")
    Integer sumDurationByUserIdAndTimeBetween(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    Long countByUserId(Long userId);
    
    Long countByRecordTimeAfter(LocalDateTime dateTime);
}
