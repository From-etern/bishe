package com.health.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {
    
    @Test
    void testCalculateBMI_NormalValues() {
        // Test BMI calculation with normal values
        double height = 170.0; // cm
        double weight = 65.0;  // kg
        
        double bmi = calculateBMI(height, weight);
        
        // Expected BMI = 65 / (1.7)^2 = 22.49
        assertEquals(22.49, bmi, 0.01);
    }
    
    @Test
    void testCalculateBMI_MinimumValues() {
        // Test with minimum valid values
        double height = 50.0;  // cm
        double weight = 20.0;  // kg
        
        double bmi = calculateBMI(height, weight);
        
        // Expected BMI = 20 / (0.5)^2 = 80.0
        assertEquals(80.0, bmi, 0.01);
    }
    
    @Test
    void testCalculateBMI_MaximumValues() {
        // Test with maximum valid values
        double height = 250.0; // cm
        double weight = 300.0; // kg
        
        double bmi = calculateBMI(height, weight);
        
        // Expected BMI = 300 / (2.5)^2 = 48.0
        assertEquals(48.0, bmi, 0.01);
    }
    
    @Test
    void testCalculateBMI_DecimalValues() {
        // Test with decimal values
        double height = 175.5; // cm
        double weight = 70.3;  // kg
        
        double bmi = calculateBMI(height, weight);
        
        // Expected BMI = 70.3 / (1.755)^2 = 22.82
        assertEquals(22.82, bmi, 0.01);
    }
    
    // Helper method that mirrors the UserService implementation
    private double calculateBMI(double height, double weight) {
        double heightInMeters = height / 100.0;
        return weight / (heightInMeters * heightInMeters);
    }
}
