package com.health.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminStatsOverviewResponse {
    private Long totalUsers;
    private Long newUsersToday;
    private Long activeUsersToday;
    private Long totalRecords;
    private Long newRecordsToday;
    private Long dietRecords;
    private Long exerciseRecords;
    private Long sleepRecords;
}
