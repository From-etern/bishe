package com.health.service;

import com.health.dto.DailySummaryResponse;
import com.health.dto.DietRecordRequest;
import com.health.entity.DietRecord;
import com.health.repository.DietRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class DietService {
    
    @Autowired
    private DietRecordRepository dietRecordRepository;
    
    public DietRecord addRecord(Long userId, DietRecordRequest request) {
        DietRecord record = new DietRecord();
        record.setUserId(userId);
        record.setFoodName(request.getFoodName());
        record.setAmount(request.getAmount());
        record.setCalories(request.getCalories());
        record.setRecordTime(request.getRecordTime() != null ? request.getRecordTime() : LocalDateTime.now());
        
        return dietRecordRepository.save(record);
    }
    
    public List<DietRecord> getRecords(Long userId) {
        return dietRecordRepository.findByUserIdOrderByRecordTimeDesc(userId);
    }
    
    public List<DietRecord> getRecordsByDateRange(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        return dietRecordRepository.findByUserIdAndRecordTimeBetween(userId, startTime, endTime);
    }
    
    public DailySummaryResponse getDailySummary(Long userId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        
        List<DietRecord> records = dietRecordRepository.findByUserIdAndRecordTimeBetween(
                userId, startOfDay, endOfDay
        );
        
        double totalCalories = records.stream()
                .mapToDouble(DietRecord::getCalories)
                .sum();
        
        return new DailySummaryResponse(date, totalCalories, records.size());
    }
    
    public void deleteRecord(Long userId, Long recordId) {
        DietRecord record = dietRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
        
        // 验证记录属于当前用户
        if (!record.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此记录");
        }
        
        dietRecordRepository.deleteById(recordId);
    }
}
