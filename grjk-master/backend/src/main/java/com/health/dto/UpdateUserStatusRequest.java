package com.health.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserStatusRequest {
    
    @NotBlank(message = "状态不能为空")
    @Pattern(regexp = "ACTIVE|DISABLED|DELETED", message = "状态必须是 ACTIVE、DISABLED 或 DELETED")
    private String status;
}
