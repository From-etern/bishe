package com.health.service;

import com.health.dto.ExerciseRecordRequest;
import com.health.dto.WeeklySummaryResponse;
import com.health.entity.ExerciseRecord;
import com.health.entity.ExerciseType;
import com.health.repository.ExerciseRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class ExerciseService {
    
    @Autowired
    private ExerciseRecordRepository exerciseRecordRepository;
    
    @Autowired
    private ExerciseTypeService exerciseTypeService;
    
    public ExerciseRecord addRecord(Long userId, ExerciseRecordRequest request) {
        // Validate duration is not negative (Requirement 4.3)
        if (request.getDuration() != null && request.getDuration() < 0) {
            throw new IllegalArgumentException("运动时长不能为负数");
        }
        
        // Validate caloriesBurned is not negative
        if (request.getCaloriesBurned() != null && request.getCaloriesBurned() < 0) {
            throw new IllegalArgumentException("热量消耗不能为负数");
        }
        
        ExerciseRecord record = new ExerciseRecord();
        record.setUserId(userId);
        record.setExerciseType(request.getExerciseType());
        record.setDuration(request.getDuration());
        
        // Find exercise type by name and set exerciseTypeId
        List<ExerciseType> exerciseTypes = exerciseTypeService.searchExerciseTypes(request.getExerciseType());
        if (!exerciseTypes.isEmpty()) {
            ExerciseType exerciseType = exerciseTypes.get(0);
            record.setExerciseTypeId(exerciseType.getId());
            
            // Calculate calories burned if not provided
            if (request.getCaloriesBurned() == null) {
                int caloriesBurned = (int) (exerciseType.getCaloriesPerMinute() * request.getDuration());
                record.setCaloriesBurned(caloriesBurned);
            } else {
                record.setCaloriesBurned(request.getCaloriesBurned());
            }
        } else {
            // If exercise type not found, use provided calories or default
            record.setCaloriesBurned(request.getCaloriesBurned() != null ? request.getCaloriesBurned() : 0);
        }
        
        record.setRecordTime(request.getRecordTime() != null ? request.getRecordTime() : LocalDateTime.now());
        
        return exerciseRecordRepository.save(record);
    }
    
    public List<ExerciseRecord> getRecords(Long userId) {
        return exerciseRecordRepository.findByUserIdOrderByRecordTimeDesc(userId);
    }
    
    public List<ExerciseRecord> getRecordsByDateRange(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        return exerciseRecordRepository.findByUserIdAndRecordTimeBetweenOrderByRecordTimeDesc(
                userId, startTime, endTime
        );
    }
    
    public WeeklySummaryResponse getWeeklySummary(Long userId, LocalDate date) {
        // Calculate week start (Monday) and end (Sunday)
        LocalDate weekStart = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        
        LocalDateTime startDateTime = weekStart.atStartOfDay();
        LocalDateTime endDateTime = weekEnd.atTime(LocalTime.MAX);
        
        List<ExerciseRecord> records = exerciseRecordRepository.findByUserIdAndRecordTimeBetweenOrderByRecordTimeDesc(
                userId, startDateTime, endDateTime
        );
        
        Integer totalDuration = exerciseRecordRepository.sumDurationByUserIdAndTimeBetween(
                userId, startDateTime, endDateTime
        );
        
        if (totalDuration == null) {
            totalDuration = 0;
        }
        
        return new WeeklySummaryResponse(weekStart, weekEnd, totalDuration, records.size());
    }
    
    public void deleteRecord(Long userId, Long recordId) {
        ExerciseRecord record = exerciseRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
        
        // 验证记录属于当前用户
        if (!record.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此记录");
        }
        
        exerciseRecordRepository.deleteById(recordId);
    }
}
