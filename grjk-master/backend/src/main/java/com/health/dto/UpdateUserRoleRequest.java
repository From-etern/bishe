package com.health.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRoleRequest {
    
    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "ADMIN|USER", message = "角色必须是 ADMIN 或 USER")
    private String role;
}
