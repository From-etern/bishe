package com.health.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeeklySummaryResponse {
    private LocalDate weekStart;
    private LocalDate weekEnd;
    private Integer totalDuration; // minutes
    private Integer recordCount;
}
