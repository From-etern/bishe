package com.health.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SleepRecordRequest {
    private LocalDateTime sleepTime;
    private LocalDateTime wakeTime;
    private Integer qualityScore;
}
