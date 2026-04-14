package com.health.dto;

import com.health.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserListResponse {
    private Long id;
    private String username;
    private String email;
    private Integer age;
    private String gender;
    private String role;
    private String status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createdAt;
    
    public static AdminUserListResponse fromUser(User user) {
        return new AdminUserListResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getAge(),
            user.getGender(),
            user.getRole(),
            user.getStatus(),
            user.getLastLoginTime(),
            user.getCreatedAt()
        );
    }
}
