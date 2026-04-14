package com.health.controller;

import com.health.entity.Food;
import com.health.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/foods")
@CrossOrigin(origins = "*")
public class FoodController {
    
    @Autowired
    private FoodService foodService;
    
    @GetMapping("/search")
    public ResponseEntity<List<Food>> searchFoods(@RequestParam(required = false) String keyword) {
        // 清除食物缓存，确保获取最新数据
        foodService.clearFoodCache();
        List<Food> foods = foodService.searchFoods(keyword);
        return ResponseEntity.ok(foods);
    }
    
    @PostMapping("/clear-cache")
    public ResponseEntity<Void> clearFoodCache() {
        foodService.clearFoodCache();
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Food> getFoodById(@PathVariable Long id) {
        return foodService.getFoodById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
