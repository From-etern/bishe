package com.health.service;

import com.health.constant.CacheConstants;
import com.health.dto.*;
import com.health.entity.User;
import com.health.repository.UserRepository;
import com.health.security.JwtUtil;
import com.health.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private RedisUtil redisUtil;
    
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        
        // Check if email already exists
        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("邮箱已被使用");
        }
        
        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setRole("USER");
        user.setStatus("ACTIVE");
        
        user = userRepository.save(user);
        
        // Generate JWT token
        String token = jwtUtil.generateToken(user.getUsername(), user.getId());
        
        return new AuthResponse(token, user.getUsername(), user.getId(), user.getRole());
    }
    
    @Transactional
    public AuthResponse login(LoginRequest request) {
        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        // Get user
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // Update last login time
        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);
        
        // Generate JWT token
        String token = jwtUtil.generateToken(user.getUsername(), user.getId());
        
        return new AuthResponse(token, user.getUsername(), user.getId(), user.getRole());
    }
    
    public UserProfileResponse getUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        String cacheKey = CacheConstants.USER_INFO_PREFIX + user.getId();
        
        // Try to get from cache
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            return (UserProfileResponse) cached;
        }
        
        UserProfileResponse response = UserProfileResponse.fromUser(user);
        
        // Save to cache
        redisUtil.set(cacheKey, response, CacheConstants.USER_CACHE_EXPIRE);
        
        return response;
    }
    
    @Transactional
    public UserProfileResponse updateUserProfile(String username, UserProfileRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // Update fields if provided
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getAge() != null) {
            user.setAge(request.getAge());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getHeight() != null) {
            user.setHeight(request.getHeight());
        }
        if (request.getWeight() != null) {
            user.setWeight(request.getWeight());
        }
        
        // Calculate BMI if height and weight are available
        if (user.getHeight() != null && user.getWeight() != null) {
            double bmi = calculateBMI(user.getHeight(), user.getWeight());
            user.setBmi(bmi);
        }
        
        user = userRepository.save(user);
        
        // Clear cache
        String cacheKey = CacheConstants.USER_INFO_PREFIX + user.getId();
        redisUtil.delete(cacheKey);
        
        return UserProfileResponse.fromUser(user);
    }
    
    public double calculateBMI(double height, double weight) {
        // height in cm, weight in kg
        // BMI = weight / (height in meters)^2
        double heightInMeters = height / 100.0;
        return weight / (heightInMeters * heightInMeters);
    }
}
