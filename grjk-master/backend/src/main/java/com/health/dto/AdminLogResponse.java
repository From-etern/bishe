package com.health.dto;

import com.health.entity.AdminLog;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminLogResponse {
    private Long id;
    private Long adminId;
    private String adminName;
    private String action;
    private String targetType;
    private Long targetId;
    private String ipAddress;
    private LocalDateTime createdAt;
    
    public static AdminLogResponse fromAdminLog(AdminLog log) {
        return new AdminLogResponse(
            log.getId(),
            log.getAdminId(),
            log.getAdminName(),
            log.getAction(),
            log.getTargetType(),
            log.getTargetId(),
            log.getIpAddress(),
            log.getCreatedAt()
        );
    }
}
