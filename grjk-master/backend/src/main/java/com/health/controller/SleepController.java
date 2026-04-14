package com.health.controller;

import com.health.dto.SleepRecordRequest;
import com.health.entity.SleepRecord;
import com.health.security.JwtUtil;
import com.health.service.SleepService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/sleep")
@CrossOrigin(origins = "*")
public class SleepController {
    
    @Autowired
    private SleepService sleepService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            String username = jwtUtil.extractUsername(token);
            return jwtUtil.extractUserId(token);
        }
        throw new RuntimeException("未授权访问");
    }
    
    @PostMapping
    public ResponseEntity<?> addSleepRecord(@RequestBody SleepRecordRequest request, HttpServletRequest httpRequest) {
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            SleepRecord record = sleepService.addRecord(userId, request);
            return ResponseEntity.ok(record);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("添加睡眠记录失败: " + e.getMessage());
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getSleepRecords(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            HttpServletRequest httpRequest) {
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            
            List<SleepRecord> records;
            if (startTime != null && endTime != null) {
                records = sleepService.getRecordsByDateRange(userId, startTime, endTime);
            } else {
                records = sleepService.getRecords(userId);
            }
            
            return ResponseEntity.ok(records);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("获取睡眠记录失败: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSleepRecord(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            sleepService.deleteRecord(userId, id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("删除记录失败: " + e.getMessage());
        }
    }
}
