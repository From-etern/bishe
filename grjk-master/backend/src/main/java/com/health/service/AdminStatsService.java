package com.health.service;

import com.health.dto.AdminStatsOverviewResponse;
import com.health.entity.SystemStats;
import com.health.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminStatsService {
    
    private final UserRepository userRepository;
    private final DietRecordRepository dietRecordRepository;
    private final ExerciseRecordRepository exerciseRecordRepository;
    private final SleepRecordRepository sleepRecordRepository;
    private final MedicalCheckupRepository medicalCheckupRepository;
    private final SystemStatsRepository systemStatsRepository;
    
    /**
     * 获取系统概览统计
     */
    public AdminStatsOverviewResponse getOverview() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        
        Long totalUsers = userRepository.count();
        Long newUsersToday = userRepository.countByCreatedAtAfter(todayStart);
        Long activeUsersToday = userRepository.countByLastLoginTimeAfter(todayStart);
        
        Long dietRecords = dietRecordRepository.count();
        Long exerciseRecords = exerciseRecordRepository.count();
        Long sleepRecords = sleepRecordRepository.count();
        Long checkupRecords = medicalCheckupRepository.count();
        Long totalRecords = dietRecords + exerciseRecords + sleepRecords + checkupRecords;
        
        Long newDietRecords = dietRecordRepository.countByRecordTimeAfter(todayStart);
        Long newExerciseRecords = exerciseRecordRepository.countByRecordTimeAfter(todayStart);
        Long newSleepRecords = sleepRecordRepository.countBySleepTimeAfter(todayStart);
        Long newCheckupRecords = medicalCheckupRepository.countByCreatedAtAfter(todayStart);
        Long newRecordsToday = newDietRecords + newExerciseRecords + newSleepRecords + newCheckupRecords;
        
        return new AdminStatsOverviewResponse(
            totalUsers,
            newUsersToday,
            activeUsersToday,
            totalRecords,
            newRecordsToday,
            dietRecords,
            exerciseRecords,
            sleepRecords
        );
    }
    
    /**
     * 获取用户增长趋势
     */
    public Map<String, Object> getUserGrowthTrend(int days) {
        List<SystemStats> stats = systemStatsRepository.findTop30ByOrderByStatDateDesc();
        
        // 反转列表，使日期从旧到新排列
        java.util.Collections.reverse(stats);
        
        List<String> dates = stats.stream()
                .map(s -> s.getStatDate().toString())
                .collect(Collectors.toList());
        
        List<Integer> totalUsers = stats.stream()
                .map(SystemStats::getTotalUsers)
                .collect(Collectors.toList());
        
        List<Integer> newUsers = stats.stream()
                .map(SystemStats::getNewUsers)
                .collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("totalUsers", totalUsers);
        result.put("newUsers", newUsers);
        result.put("counts", newUsers); // 兼容旧字段名
        
        return result;
    }
    
    /**
     * 获取记录统计趋势
     */
    public Map<String, Object> getRecordTrend(int days) {
        List<SystemStats> stats = systemStatsRepository.findTop30ByOrderByStatDateDesc();
        
        // 反转列表，使日期从旧到新排列
        java.util.Collections.reverse(stats);
        
        List<String> dates = stats.stream()
                .map(s -> s.getStatDate().toString())
                .collect(Collectors.toList());
        
        List<Integer> totalRecords = stats.stream()
                .map(SystemStats::getTotalRecords)
                .collect(Collectors.toList());
        
        List<Integer> newRecords = stats.stream()
                .map(SystemStats::getNewRecords)
                .collect(Collectors.toList());
        
        // 注意：当前SystemStats没有分类记录数据，这里返回模拟数据
        // TODO: 需要在SystemStats中添加dietRecords, exerciseRecords, sleepRecords字段
        List<Integer> dietCounts = newRecords.stream()
                .map(n -> n / 3)
                .collect(Collectors.toList());
        
        List<Integer> exerciseCounts = newRecords.stream()
                .map(n -> n / 3)
                .collect(Collectors.toList());
        
        List<Integer> sleepCounts = newRecords.stream()
                .map(n -> n / 3)
                .collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("totalRecords", totalRecords);
        result.put("newRecords", newRecords);
        result.put("dietCounts", dietCounts);
        result.put("exerciseCounts", exerciseCounts);
        result.put("sleepCounts", sleepCounts);
        
        return result;
    }
    
    /**
     * 更新每日统计数据（定时任务调用）
     */
    @Transactional
    public void updateDailyStats() {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime yesterdayStart = today.minusDays(1).atStartOfDay();
        
        SystemStats stats = systemStatsRepository.findByStatDate(today)
                .orElse(new SystemStats());
        
        stats.setStatDate(today);
        stats.setTotalUsers(Math.toIntExact(userRepository.count()));
        stats.setNewUsers(Math.toIntExact(userRepository.countByCreatedAtAfter(yesterdayStart)));
        stats.setActiveUsers(Math.toIntExact(userRepository.countByLastLoginTimeAfter(todayStart)));
        
        Long totalRecords = dietRecordRepository.count() + 
                           exerciseRecordRepository.count() + 
                           sleepRecordRepository.count() +
                           medicalCheckupRepository.count();
        stats.setTotalRecords(Math.toIntExact(totalRecords));
        
        Long newRecords = dietRecordRepository.countByRecordTimeAfter(yesterdayStart) +
                         exerciseRecordRepository.countByRecordTimeAfter(yesterdayStart) +
                         sleepRecordRepository.countBySleepTimeAfter(yesterdayStart) +
                         medicalCheckupRepository.countByCreatedAtAfter(yesterdayStart);
        stats.setNewRecords(Math.toIntExact(newRecords));
        
        systemStatsRepository.save(stats);
    }
}
