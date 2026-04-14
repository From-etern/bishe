package com.health.service;

import com.health.dto.RecommendationResponse;
import com.health.dto.RecommendationResponse.Recommendation;
import com.health.entity.DietRecord;
import com.health.entity.ExerciseRecord;
import com.health.entity.SleepRecord;
import com.health.entity.User;
import com.health.repository.DietRecordRepository;
import com.health.repository.ExerciseRecordRepository;
import com.health.repository.SleepRecordRepository;
import com.health.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationService {
    
    private final UserRepository userRepository;
    private final DietRecordRepository dietRecordRepository;
    private final ExerciseRecordRepository exerciseRecordRepository;
    private final SleepRecordRepository sleepRecordRepository;
    private final RecommendationEngine recommendationEngine;
    
    /**
     * 生成个性化健康建议
     */
    public RecommendationResponse generateRecommendations(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        List<Recommendation> allRecommendations = new ArrayList<>();
        
        // 分析最近7天的数据
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(6); // 最近7天
        
        // 1. 生成饮食建议
        double avgDailyCalories = calculateAvgDailyCalories(userId, startDate, endDate);
        allRecommendations.addAll(recommendationEngine.generateDietRecommendations(user, avgDailyCalories));
        
        // 2. 生成运动建议
        int weeklyExerciseDuration = calculateWeeklyExerciseDuration(userId, startDate, endDate);
        allRecommendations.addAll(recommendationEngine.generateExerciseRecommendations(user, weeklyExerciseDuration));
        
        // 3. 生成睡眠建议
        double avgDailySleepDuration = calculateAvgDailySleepDuration(userId, startDate, endDate);
        allRecommendations.addAll(recommendationEngine.generateSleepRecommendations(user, avgDailySleepDuration));
        
        return new RecommendationResponse(allRecommendations);
    }
    
    /**
     * 计算平均每日热量摄入
     */
    private double calculateAvgDailyCalories(Long userId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        
        List<DietRecord> records = dietRecordRepository.findByUserIdAndRecordTimeBetween(
                userId, startDateTime, endDateTime);
        
        if (records.isEmpty()) {
            return 0.0;
        }
        
        double totalCalories = records.stream()
                .mapToDouble(DietRecord::getCalories)
                .sum();
        
        long days = endDate.toEpochDay() - startDate.toEpochDay() + 1;
        return totalCalories / days;
    }
    
    /**
     * 计算每周运动总时长
     */
    private int calculateWeeklyExerciseDuration(Long userId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        
        List<ExerciseRecord> records = exerciseRecordRepository.findByUserIdAndRecordTimeBetweenOrderByRecordTimeDesc(
                userId, startDateTime, endDateTime);
        
        return records.stream()
                .mapToInt(ExerciseRecord::getDuration)
                .sum();
    }
    
    /**
     * 计算平均每日睡眠时长
     */
    private double calculateAvgDailySleepDuration(Long userId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        
        List<SleepRecord> records = sleepRecordRepository.findByUserIdAndSleepTimeBetween(
                userId, startDateTime, endDateTime);
        
        if (records.isEmpty()) {
            return 0.0;
        }
        
        int totalDuration = records.stream()
                .mapToInt(SleepRecord::getDuration)
                .sum();
        
        long days = endDate.toEpochDay() - startDate.toEpochDay() + 1;
        return (double) totalDuration / days;
    }
}
