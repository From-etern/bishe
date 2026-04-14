package com.health.controller;

import com.health.dto.AdminUserDetailResponse;
import com.health.dto.AdminUserListResponse;
import com.health.dto.UpdateUserRoleRequest;
import com.health.dto.UpdateUserStatusRequest;
import com.health.entity.DietRecord;
import com.health.entity.ExerciseRecord;
import com.health.entity.SleepRecord;
import com.health.service.AdminLogService;
import com.health.service.AdminUserService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    
    private final AdminUserService adminUserService;
    private final AdminLogService adminLogService;
    
    /**
     * 获取用户列表
     */
    @GetMapping
    public ResponseEntity<Page<AdminUserListResponse>> getUserList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? 
                    Sort.by(sortBy).ascending() : 
                    Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<AdminUserListResponse> users;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            users = adminUserService.searchUsers(keyword, pageable);
        } else if (role != null && !role.trim().isEmpty()) {
            users = adminUserService.getUsersByRole(role, pageable);
        } else if (status != null && !status.trim().isEmpty()) {
            users = adminUserService.getUsersByStatus(status, pageable);
        } else {
            users = adminUserService.getUserList(pageable);
        }
        
        return ResponseEntity.ok(users);
    }
    
    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<AdminUserDetailResponse> getUserDetail(@PathVariable Long id) {
        AdminUserDetailResponse user = adminUserService.getUserDetail(id);
        return ResponseEntity.ok(user);
    }
    
    /**
     * 更新用户状态
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Void> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest
    ) {
        adminUserService.updateUserStatus(id, request.getStatus());
        
        // 记录日志
        adminLogService.log(
            getUserIdFromAuth(authentication),
            authentication.getName(),
            "更新用户状态: " + request.getStatus(),
            "USER",
            id,
            httpRequest
        );
        
        return ResponseEntity.ok().build();
    }
    
    /**
     * 更新用户角色
     */
    @PutMapping("/{id}/role")
    public ResponseEntity<Void> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRoleRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest
    ) {
        adminUserService.updateUserRole(id, request.getRole());
        
        // 记录日志
        adminLogService.log(
            getUserIdFromAuth(authentication),
            authentication.getName(),
            "更新用户角色: " + request.getRole(),
            "USER",
            id,
            httpRequest
        );
        
        return ResponseEntity.ok().build();
    }
    
    private Long getUserIdFromAuth(Authentication authentication) {
        // Extract user ID from authentication
        // This is a simplified implementation
        return 1L; // Should be extracted from JWT or UserDetails
    }
    
    /**
     * 获取用户运动记录
     */
    @GetMapping("/{id}/exercise-records")
    public ResponseEntity<List<ExerciseRecord>> getUserExerciseRecords(@PathVariable Long id) {
        List<ExerciseRecord> records = adminUserService.getUserExerciseRecords(id);
        return ResponseEntity.ok(records);
    }
    
    /**
     * 获取用户饮食记录
     */
    @GetMapping("/{id}/diet-records")
    public ResponseEntity<List<DietRecord>> getUserDietRecords(@PathVariable Long id) {
        List<DietRecord> records = adminUserService.getUserDietRecords(id);
        return ResponseEntity.ok(records);
    }
    
    /**
     * 获取用户睡眠记录
     */
    @GetMapping("/{id}/sleep-records")
    public ResponseEntity<List<SleepRecord>> getUserSleepRecords(@PathVariable Long id) {
        List<SleepRecord> records = adminUserService.getUserSleepRecords(id);
        return ResponseEntity.ok(records);
    }
}
