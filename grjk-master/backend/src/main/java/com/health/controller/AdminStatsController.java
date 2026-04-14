package com.health.controller;

import com.health.dto.AdminStatsOverviewResponse;
import com.health.service.AdminStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/stats")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminStatsController {
    
    private final AdminStatsService adminStatsService;
    
    /**
     * 获取系统概览
     */
    @GetMapping("/overview")
    public ResponseEntity<AdminStatsOverviewResponse> getOverview() {
        AdminStatsOverviewResponse overview = adminStatsService.getOverview();
        return ResponseEntity.ok(overview);
    }
    
    /**
     * 获取用户增长趋势
     */
    @GetMapping("/users/trend")
    public ResponseEntity<Map<String, Object>> getUserGrowthTrend(
            @RequestParam(defaultValue = "30") int days
    ) {
        Map<String, Object> trend = adminStatsService.getUserGrowthTrend(days);
        return ResponseEntity.ok(trend);
    }
    
    /**
     * 获取记录统计趋势
     */
    @GetMapping("/records/trend")
    public ResponseEntity<Map<String, Object>> getRecordTrend(
            @RequestParam(defaultValue = "30") int days
    ) {
        Map<String, Object> trend = adminStatsService.getRecordTrend(days);
        return ResponseEntity.ok(trend);
    }
    
    /**
     * 手动触发统计更新
     */
    @PostMapping("/update")
    public ResponseEntity<Void> updateStats() {
        adminStatsService.updateDailyStats();
        return ResponseEntity.ok().build();
    }
}
