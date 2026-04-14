package com.health.controller;

import com.health.dto.RecommendationResponse;
import com.health.security.JwtUtil;
import com.health.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/recommendations")
@RequiredArgsConstructor
public class RecommendationController {
    
    private final RecommendationService recommendationService;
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
     * 获取个性化健康建议
     */
    @GetMapping
    public ResponseEntity<RecommendationResponse> getRecommendations(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        RecommendationResponse recommendations = recommendationService.generateRecommendations(userId);
        return ResponseEntity.ok(recommendations);
    }
}
