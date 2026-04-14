package com.health.controller;

import com.health.entity.MedicalCheckup;
import com.health.security.JwtUtil;
import com.health.service.MedicalCheckupService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/checkups")
@RequiredArgsConstructor
public class MedicalCheckupController {
    
    private final MedicalCheckupService checkupService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 添加体检记录
     */
    @PostMapping
    public ResponseEntity<?> addCheckup(@RequestBody MedicalCheckup checkup, HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        checkup.setUserId(userId);
        
        MedicalCheckup saved = checkupService.addCheckup(checkup);
        return ResponseEntity.ok(saved);
    }
    
    /**
     * 获取用户所有体检记录
     */
    @GetMapping
    public ResponseEntity<?> getUserCheckups(HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        
        List<MedicalCheckup> checkups = checkupService.getUserCheckups(userId);
        return ResponseEntity.ok(checkups);
    }
    
    /**
     * 获取指定日期范围的体检记录
     */
    @GetMapping("/range")
    public ResponseEntity<?> getUserCheckupsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        
        List<MedicalCheckup> checkups = checkupService.getUserCheckupsByDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(checkups);
    }
    
    /**
     * 获取体检记录详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getCheckupById(@PathVariable Long id, HttpServletRequest request) {
        MedicalCheckup checkup = checkupService.getCheckupById(id);
        if (checkup == null) {
            return ResponseEntity.notFound().build();
        }
        
        Long userId = getUserIdFromToken(request);
        if (!checkup.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body("无权访问此记录");
        }
        
        return ResponseEntity.ok(checkup);
    }
    
    /**
     * 更新体检记录
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCheckup(@PathVariable Long id, @RequestBody MedicalCheckup checkup, 
                                          HttpServletRequest request) {
        MedicalCheckup existing = checkupService.getCheckupById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        
        Long userId = getUserIdFromToken(request);
        if (!existing.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body("无权修改此记录");
        }
        
        MedicalCheckup updated = checkupService.updateCheckup(id, checkup);
        return ResponseEntity.ok(updated);
    }
    
    /**
     * 删除体检记录
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCheckup(@PathVariable Long id, HttpServletRequest request) {
        MedicalCheckup existing = checkupService.getCheckupById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        
        Long userId = getUserIdFromToken(request);
        if (!existing.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body("无权删除此记录");
        }
        
        checkupService.deleteCheckup(id);
        return ResponseEntity.ok().build();
    }
    
    /**
     * 获取最新体检记录
     */
    @GetMapping("/latest")
    public ResponseEntity<?> getLatestCheckup(HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        
        MedicalCheckup checkup = checkupService.getLatestCheckup(userId);
        if (checkup == null) {
            return ResponseEntity.ok(new HashMap<>());
        }
        
        return ResponseEntity.ok(checkup);
    }
    
    /**
     * 分析体检指标
     */
    @GetMapping("/{id}/analysis")
    public ResponseEntity<?> analyzeCheckup(@PathVariable Long id, HttpServletRequest request) {
        MedicalCheckup checkup = checkupService.getCheckupById(id);
        if (checkup == null) {
            return ResponseEntity.notFound().build();
        }
        
        Long userId = getUserIdFromToken(request);
        if (!checkup.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body("无权访问此记录");
        }
        
        Map<String, Object> analysis = checkupService.analyzeCheckup(checkup);
        return ResponseEntity.ok(analysis);
    }
    
    private Long getUserIdFromToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtil.extractUserId(token);
        }
        throw new RuntimeException("Invalid token");
    }
}
