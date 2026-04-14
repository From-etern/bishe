package com.health.service;

import com.health.dto.AdminLogResponse;
import com.health.entity.AdminLog;
import com.health.repository.AdminLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminLogService {
    
    private final AdminLogRepository adminLogRepository;
    
    /**
     * 记录管理员操作
     */
    public void log(Long adminId, String adminName, String action, String targetType, Long targetId, HttpServletRequest request) {
        AdminLog log = new AdminLog();
        log.setAdminId(adminId);
        log.setAdminName(adminName);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setIpAddress(getClientIp(request));
        log.setUserAgent(request.getHeader("User-Agent"));
        
        adminLogRepository.save(log);
    }
    
    /**
     * 获取操作日志列表
     */
    public Page<AdminLogResponse> getLogs(Pageable pageable) {
        return adminLogRepository.findAll(pageable)
                .map(AdminLogResponse::fromAdminLog);
    }
    
    /**
     * 按管理员ID获取日志
     */
    public Page<AdminLogResponse> getLogsByAdminId(Long adminId, Pageable pageable) {
        return adminLogRepository.findByAdminIdOrderByCreatedAtDesc(adminId, pageable)
                .map(AdminLogResponse::fromAdminLog);
    }
    
    /**
     * 按管理员名称搜索日志
     */
    public Page<AdminLogResponse> getLogsByAdminName(String adminName, Pageable pageable) {
        return adminLogRepository.findByAdminNameContainingOrderByCreatedAtDesc(adminName, pageable)
                .map(AdminLogResponse::fromAdminLog);
    }
    
    /**
     * 按操作类型搜索日志
     */
    public Page<AdminLogResponse> searchLogs(String action, Pageable pageable) {
        return adminLogRepository.findByActionContainingOrderByCreatedAtDesc(action, pageable)
                .map(AdminLogResponse::fromAdminLog);
    }
    
    /**
     * 组合搜索：管理员名称 + 操作类型
     */
    public Page<AdminLogResponse> searchLogsByAdminAndAction(String adminName, String action, Pageable pageable) {
        return adminLogRepository.findByAdminNameContainingAndActionContainingOrderByCreatedAtDesc(adminName, action, pageable)
                .map(AdminLogResponse::fromAdminLog);
    }
    
    /**
     * 按时间范围获取日志
     */
    public Page<AdminLogResponse> getLogsByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        return adminLogRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end, pageable)
                .map(AdminLogResponse::fromAdminLog);
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
