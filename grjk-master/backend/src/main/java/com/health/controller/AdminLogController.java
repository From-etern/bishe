package com.health.controller;

import com.health.dto.AdminLogResponse;
import com.health.service.AdminLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/admin/logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminLogController {
    
    private final AdminLogService adminLogService;
    
    /**
     * 获取操作日志列表
     * 支持多条件组合搜索
     */
    @GetMapping
    public ResponseEntity<Page<AdminLogResponse>> getLogs(
            @RequestParam(required = false) Long adminId,
            @RequestParam(required = false) String adminName,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        
        Page<AdminLogResponse> logs;
        
        // 优先级：时间范围 > 组合搜索 > 单一条件搜索 > 全部
        if (startTime != null && endTime != null) {
            logs = adminLogService.getLogsByDateRange(startTime, endTime, pageable);
        } else if (adminName != null && !adminName.trim().isEmpty() && action != null && !action.trim().isEmpty()) {
            logs = adminLogService.searchLogsByAdminAndAction(adminName, action, pageable);
        } else if (adminId != null) {
            logs = adminLogService.getLogsByAdminId(adminId, pageable);
        } else if (adminName != null && !adminName.trim().isEmpty()) {
            logs = adminLogService.getLogsByAdminName(adminName, pageable);
        } else if (action != null && !action.trim().isEmpty()) {
            logs = adminLogService.searchLogs(action, pageable);
        } else {
            logs = adminLogService.getLogs(pageable);
        }
        
        return ResponseEntity.ok(logs);
    }
}
