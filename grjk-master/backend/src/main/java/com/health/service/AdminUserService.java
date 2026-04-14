package com.health.service;

import com.health.dto.AdminUserDetailResponse;
import com.health.dto.AdminUserListResponse;
import com.health.entity.DietRecord;
import com.health.entity.ExerciseRecord;
import com.health.entity.SleepRecord;
import com.health.entity.User;
import com.health.repository.DietRecordRepository;
import com.health.repository.ExerciseRecordRepository;
import com.health.repository.SleepRecordRepository;
import com.health.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminUserService {
    
    private final UserRepository userRepository;
    private final DietRecordRepository dietRecordRepository;
    private final ExerciseRecordRepository exerciseRecordRepository;
    private final SleepRecordRepository sleepRecordRepository;
    
    /**
     * 获取用户列表（分页）
     */
    public Page<AdminUserListResponse> getUserList(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(AdminUserListResponse::fromUser);
    }
    
    /**
     * 搜索用户
     */
    public Page<AdminUserListResponse> searchUsers(String keyword, Pageable pageable) {
        return userRepository.findByUsernameContainingOrEmailContaining(keyword, keyword, pageable)
                .map(AdminUserListResponse::fromUser);
    }
    
    /**
     * 按角色筛选用户
     */
    public Page<AdminUserListResponse> getUsersByRole(String role, Pageable pageable) {
        return userRepository.findByRole(role, pageable)
                .map(AdminUserListResponse::fromUser);
    }
    
    /**
     * 按状态筛选用户
     */
    public Page<AdminUserListResponse> getUsersByStatus(String status, Pageable pageable) {
        return userRepository.findByStatus(status, pageable)
                .map(AdminUserListResponse::fromUser);
    }
    
    /**
     * 获取用户详情
     */
    public AdminUserDetailResponse getUserDetail(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        AdminUserDetailResponse response = AdminUserDetailResponse.fromUser(user);
        
        // 统计用户数据
        response.setDietRecordCount(dietRecordRepository.countByUserId(userId));
        response.setExerciseRecordCount(exerciseRecordRepository.countByUserId(userId));
        response.setSleepRecordCount(sleepRecordRepository.countByUserId(userId));
        
        return response;
    }
    
    /**
     * 更新用户状态
     */
    @Transactional
    public void updateUserStatus(Long userId, String status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setStatus(status);
        userRepository.save(user);
    }
    
    /**
     * 更新用户角色
     */
    @Transactional
    public void updateUserRole(Long userId, String role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setRole(role);
        userRepository.save(user);
    }
    
    /**
     * 更新最后登录时间
     */
    @Transactional
    public void updateLastLoginTime(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);
    }
    
    /**
     * 获取用户运动记录
     */
    public List<ExerciseRecord> getUserExerciseRecords(Long userId) {
        return exerciseRecordRepository.findByUserIdOrderByRecordTimeDesc(userId);
    }
    
    /**
     * 获取用户饮食记录
     */
    public List<DietRecord> getUserDietRecords(Long userId) {
        return dietRecordRepository.findByUserIdOrderByRecordTimeDesc(userId);
    }
    
    /**
     * 获取用户睡眠记录
     */
    public List<SleepRecord> getUserSleepRecords(Long userId) {
        return sleepRecordRepository.findByUserIdOrderBySleepTimeDesc(userId);
    }
}
