package com.health.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@Data
public class UserProfileRequest {
    
    private String email;
    
    @Min(value = 1, message = "年龄必须大于0")
    @Max(value = 150, message = "年龄必须小于150")
    private Integer age;
    
    private String gender;
    
    @Min(value = 50, message = "身高必须在50-250cm之间")
    @Max(value = 250, message = "身高必须在50-250cm之间")
    private Double height;
    
    @Min(value = 20, message = "体重必须在20-300kg之间")
    @Max(value = 300, message = "体重必须在20-300kg之间")
    private Double weight;
}
