package com.health.controller;

import com.health.security.JwtUtil;
import com.health.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    
    private final AnalyticsService analyticsService;
    private final JwtUtil jwtUtil;
    
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return jwtUtil.extractUserId(token);
        }
        throw new RuntimeException("无法获取用户ID");
    }
    
    /**
     * 获取体重趋势数据
     */
    @GetMapping("/weight-trend")
    public ResponseEntity<Map<String, Object>> getWeightTrend(
            HttpServletRequest request,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        Long userId = getUserIdFromRequest(request);
        Map<String, Object> data = analyticsService.getWeightTrend(userId, startDate, endDate);
        return ResponseEntity.ok(data);
    }
    
    /**
     * 获取营养摄入汇总
     */
    @GetMapping("/nutrition-summary")
    public ResponseEntity<Map<String, Object>> getNutritionSummary(
            HttpServletRequest request,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        Long userId = getUserIdFromRequest(request);
        Map<String, Object> data = analyticsService.getNutritionSummary(userId, startDate, endDate);
        return ResponseEntity.ok(data);
    }
    
    /**
     * 获取运动统计
     */
    @GetMapping("/exercise-stats")
    public ResponseEntity<Map<String, Object>> getExerciseStats(
            HttpServletRequest request,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        Long userId = getUserIdFromRequest(request);
        Map<String, Object> data = analyticsService.getExerciseStats(userId, startDate, endDate);
        return ResponseEntity.ok(data);
    }
    
    /**
     * 获取睡眠质量分析
     */
    @GetMapping("/sleep-quality")
    public ResponseEntity<Map<String, Object>> getSleepQuality(
            HttpServletRequest request,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        Long userId = getUserIdFromRequest(request);
        Map<String, Object> data = analyticsService.getSleepQuality(userId, startDate, endDate);
        return ResponseEntity.ok(data);
    }
}
