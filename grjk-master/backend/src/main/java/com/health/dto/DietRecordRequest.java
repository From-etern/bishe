package com.health.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DietRecordRequest {
    private String foodName;
    private Double amount;
    private Double calories;
    private LocalDateTime recordTime;
}
