package com.health.controller;

import com.health.dto.ExerciseRecordRequest;
import com.health.dto.WeeklySummaryResponse;
import com.health.entity.ExerciseRecord;
import com.health.security.JwtUtil;
import com.health.service.ExerciseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/exercise")
@CrossOrigin(origins = "*")
public class ExerciseController {
    
    @Autowired
    private ExerciseService exerciseService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping
    public ResponseEntity<ExerciseRecord> addExerciseRecord(
            @RequestBody ExerciseRecordRequest request,
            HttpServletRequest httpRequest) {
        Long userId = getUserIdFromToken(httpRequest);
        ExerciseRecord record = exerciseService.addRecord(userId, request);
        return ResponseEntity.ok(record);
    }
    
    @GetMapping
    public ResponseEntity<List<ExerciseRecord>> getExerciseRecords(HttpServletRequest httpRequest) {
        Long userId = getUserIdFromToken(httpRequest);
        List<ExerciseRecord> records = exerciseService.getRecords(userId);
        return ResponseEntity.ok(records);
    }
    
    @GetMapping("/weekly-summary")
    public ResponseEntity<WeeklySummaryResponse> getWeeklySummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpServletRequest httpRequest) {
        Long userId = getUserIdFromToken(httpRequest);
        WeeklySummaryResponse summary = exerciseService.getWeeklySummary(userId, date);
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
    public ResponseEntity<?> deleteExerciseRecord(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        try {
            Long userId = getUserIdFromToken(httpRequest);
            exerciseService.deleteRecord(userId, id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("删除记录失败: " + e.getMessage());
        }
    }
}
