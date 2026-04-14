package com.health.controller;

import com.health.dto.DailySummaryResponse;
import com.health.dto.DietRecordRequest;
import com.health.entity.DietRecord;
import com.health.security.JwtUtil;
import com.health.service.DietService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/diet")
@CrossOrigin(origins = "*")
public class DietController {
    
    @Autowired
    private DietService dietService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping
    public ResponseEntity<DietRecord> addDietRecord(
            @RequestBody DietRecordRequest request,
            HttpServletRequest httpRequest) {
        Long userId = getUserIdFromToken(httpRequest);
        DietRecord record = dietService.addRecord(userId, request);
        return ResponseEntity.ok(record);
    }
    
    @GetMapping
    public ResponseEntity<List<DietRecord>> getDietRecords(HttpServletRequest httpRequest) {
        Long userId = getUserIdFromToken(httpRequest);
        List<DietRecord> records = dietService.getRecords(userId);
        return ResponseEntity.ok(records);
    }
    
    @GetMapping("/daily-summary")
    public ResponseEntity<DailySummaryResponse> getDailySummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpServletRequest httpRequest) {
        Long userId = getUserIdFromToken(httpRequest);
        DailySummaryResponse summary = dietService.getDailySummary(userId, date);
        return ResponseEntity.ok(summary);
    }
    
    private Long getUserIdFromToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtil.extractUserId(token);
        }
        throw new RuntimeException("Invalid token");
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDietRecord(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        try {
            Long userId = getUserIdFromToken(httpRequest);
            dietService.deleteRecord(userId, id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("删除记录失败: " + e.getMessage());
        }
    }
}
