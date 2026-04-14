package com.health.service;

import com.health.constant.CacheConstants;
import com.health.entity.DietRecord;
import com.health.entity.ExerciseRecord;
import com.health.entity.SleepRecord;
import com.health.entity.User;
import com.health.repository.DietRecordRepository;
import com.health.repository.ExerciseRecordRepository;
import com.health.repository.SleepRecordRepository;
import com.health.repository.UserRepository;
import com.health.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    
    private final UserRepository userRepository;
    private final DietRecordRepository dietRecordRepository;
    private final ExerciseRecordRepository exerciseRecordRepository;
    private final SleepRecordRepository sleepRecordRepository;
    
    @Autowired
    private RedisUtil redisUtil;
    
    /**
     * 获取体重趋势数据
     */
    public Map<String, Object> getWeightTrend(Long userId, LocalDate startDate, LocalDate endDate) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        List<String> dates = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        
        // 生成日期范围内的每一天
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            dates.add(current.toString());
            weights.add(user.getWeight());
            current = current.plusDays(1);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("hasData", user.getWeight() != null && !weights.isEmpty());
        result.put("dates", dates);
        result.put("weights", weights);
        
        return result;
    }
    
    /**
     * 获取营养摄入汇总
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getNutritionSummary(Long userId, LocalDate startDate, LocalDate endDate) {
        String cacheKey = CacheConstants.ANALYTICS_PREFIX + userId + ":nutrition:" + startDate + ":" + endDate;
        
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            return (Map<String, Object>) cached;
        }
        
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        
        List<DietRecord> records = dietRecordRepository.findByUserIdAndRecordTimeBetween(
                userId, startDateTime, endDateTime);
        
        Map<LocalDate, Double> dailyCalories = records.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getRecordTime().toLocalDate(),
                        Collectors.summingDouble(DietRecord::getCalories)
                ));
        
        List<String> dates = new ArrayList<>();
        List<Double> calories = new ArrayList<>();
        
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            dates.add(current.toString());
            calories.add(dailyCalories.getOrDefault(current, 0.0));
            current = current.plusDays(1);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("hasData", !records.isEmpty());
        result.put("dates", dates);
        result.put("calories", calories);
        result.put("totalCalories", calories.stream().mapToDouble(Double::doubleValue).sum());
        result.put("avgCalories", calories.stream().mapToDouble(Double::doubleValue).average().orElse(0.0));
        
        redisUtil.set(cacheKey, result, CacheConstants.ANALYTICS_CACHE_EXPIRE);
        
        return result;
    }
    
    /**
     * 获取运动统计
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getExerciseStats(Long userId, LocalDate startDate, LocalDate endDate) {
        String cacheKey = CacheConstants.ANALYTICS_PREFIX + userId + ":exercise:" + startDate + ":" + endDate;
        
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            return (Map<String, Object>) cached;
        }
        
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        
        List<ExerciseRecord> records = exerciseRecordRepository.findByUserIdAndRecordTimeBetweenOrderByRecordTimeDesc(
                userId, startDateTime, endDateTime);
        
        Map<LocalDate, Integer> dailyDuration = records.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getRecordTime().toLocalDate(),
                        Collectors.summingInt(ExerciseRecord::getDuration)
                ));
        
        Map<String, Integer> durationByType = records.stream()
                .collect(Collectors.groupingBy(
                        ExerciseRecord::getExerciseType,
                        Collectors.summingInt(ExerciseRecord::getDuration)
                ));
        
        List<String> dates = new ArrayList<>();
        List<Integer> durations = new ArrayList<>();
        
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            dates.add(current.toString());
            durations.add(dailyDuration.getOrDefault(current, 0));
            current = current.plusDays(1);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("hasData", !records.isEmpty());
        result.put("dates", dates);
        result.put("durations", durations);
        result.put("totalDuration", durations.stream().mapToInt(Integer::intValue).sum());
        result.put("durationByType", durationByType);
        
        redisUtil.set(cacheKey, result, CacheConstants.ANALYTICS_CACHE_EXPIRE);
        
        return result;
    }
    
    /**
     * 获取睡眠质量分析
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getSleepQuality(Long userId, LocalDate startDate, LocalDate endDate) {
        String cacheKey = CacheConstants.ANALYTICS_PREFIX + userId + ":sleep:" + startDate + ":" + endDate;
        
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            return (Map<String, Object>) cached;
        }
        
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        
        List<SleepRecord> records = sleepRecordRepository.findByUserIdAndSleepTimeBetween(
                userId, startDateTime, endDateTime);
        
        Map<LocalDate, List<SleepRecord>> recordsByDate = records.stream()
                .collect(Collectors.groupingBy(r -> r.getSleepTime().toLocalDate()));
        
        List<String> dates = new ArrayList<>();
        List<Integer> durations = new ArrayList<>();
        List<Integer> qualityScores = new ArrayList<>();
        
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            dates.add(current.toString());
            List<SleepRecord> dayRecords = recordsByDate.getOrDefault(current, Collections.emptyList());
            
            int totalDuration = dayRecords.stream().mapToInt(SleepRecord::getDuration).sum();
            double avgQuality = dayRecords.stream()
                    .mapToInt(SleepRecord::getQualityScore)
                    .average()
                    .orElse(0.0);
            
            durations.add(totalDuration);
            qualityScores.add((int) Math.round(avgQuality));
            
            current = current.plusDays(1);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("hasData", !records.isEmpty());
        result.put("dates", dates);
        result.put("durations", durations);
        result.put("qualityScores", qualityScores);
        result.put("avgDuration", durations.stream().mapToInt(Integer::intValue).average().orElse(0.0));
        result.put("avgQuality", qualityScores.stream().filter(q -> q > 0).mapToInt(Integer::intValue).average().orElse(0.0));
        
        redisUtil.set(cacheKey, result, CacheConstants.ANALYTICS_CACHE_EXPIRE);
        
        return result;
    }
    
    /**
     * Clear analytics cache for a user (call when new records are added)
     */
    public void clearAnalyticsCache(Long userId) {
        redisUtil.deleteByPattern(CacheConstants.ANALYTICS_PREFIX + userId + ":*");
    }
}
