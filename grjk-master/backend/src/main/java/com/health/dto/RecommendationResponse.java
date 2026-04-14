package com.health.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResponse {
    private List<Recommendation> recommendations;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Recommendation {
        private String category; // DIET, EXERCISE, SLEEP
        private String title;
        private String content;
        private String priority; // HIGH, MEDIUM, LOW
    }
}
