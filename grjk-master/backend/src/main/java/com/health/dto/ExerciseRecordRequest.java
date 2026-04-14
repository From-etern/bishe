package com.health.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseRecordRequest {
    private String exerciseType;
    private Integer duration; // minutes
    private Integer caloriesBurned; // calories
    private LocalDateTime recordTime;
}
