package com.health.service;

import com.health.dto.SleepRecordRequest;
import com.health.entity.SleepRecord;
import com.health.repository.SleepRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SleepService {
    
    @Autowired
    private SleepRecordRepository sleepRecordRepository;
    
    /**
     * Calculate sleep duration in minutes, handling cross-day scenarios
     * If wakeTime is before sleepTime, it's assumed to be the next day
     */
    public int calculateSleepDuration(LocalDateTime sleepTime, LocalDateTime wakeTime) {
        Duration duration = Duration.between(sleepTime, wakeTime);
        long minutes = duration.toMinutes();
        
        // Handle cross-day sleep: if duration is negative, the wake time is the next day
        if (minutes < 0) {
            // This shouldn't happen with proper LocalDateTime, but kept for safety
            minutes += 24 * 60;
        }
        
        return (int) minutes;
    }
    
    public SleepRecord addRecord(Long userId, SleepRecordRequest request) {
        // Validate quality score
        if (request.getQualityScore() < 1 || request.getQualityScore() > 5) {
            throw new IllegalArgumentException("睡眠质量评分必须在1-5之间");
        }
        
        // Calculate sleep duration
        int duration = calculateSleepDuration(request.getSleepTime(), request.getWakeTime());
        
        // Validate duration is positive
        if (duration <= 0) {
            throw new IllegalArgumentException("起床时间必须晚于入睡时间");
        }
        
        SleepRecord record = new SleepRecord();
        record.setUserId(userId);
        record.setSleepTime(request.getSleepTime());
        record.setWakeTime(request.getWakeTime());
        record.setDuration(duration);
        record.setQualityScore(request.getQualityScore());
        
        return sleepRecordRepository.save(record);
    }
    
    public List<SleepRecord> getRecords(Long userId) {
        return sleepRecordRepository.findByUserIdOrderBySleepTimeDesc(userId);
    }
    
    public List<SleepRecord> getRecordsByDateRange(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        return sleepRecordRepository.findByUserIdAndSleepTimeBetween(userId, startTime, endTime);
    }
    
    public void deleteRecord(Long userId, Long recordId) {
        SleepRecord record = sleepRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
        
        // 验证记录属于当前用户
        if (!record.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此记录");
        }
        
        sleepRecordRepository.deleteById(recordId);
    }
}
