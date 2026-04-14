package com.health.controller;

import com.health.entity.ExerciseType;
import com.health.service.ExerciseTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exercise-types")
@CrossOrigin(origins = "*")
public class ExerciseTypeController {
    
    @Autowired
    private ExerciseTypeService exerciseTypeService;
    
    @GetMapping("/search")
    public ResponseEntity<List<ExerciseType>> searchExerciseTypes(@RequestParam(required = false) String keyword) {
        // 清除运动类型缓存，确保获取最新数据
        exerciseTypeService.clearExerciseTypeCache();
        List<ExerciseType> exerciseTypes = exerciseTypeService.searchExerciseTypes(keyword);
        return ResponseEntity.ok(exerciseTypes);
    }
    
    @PostMapping("/clear-cache")
    public ResponseEntity<Void> clearExerciseTypeCache() {
        exerciseTypeService.clearExerciseTypeCache();
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ExerciseType> getExerciseTypeById(@PathVariable Long id) {
        return exerciseTypeService.getExerciseTypeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ExerciseType>> getExerciseTypesByCategory(@PathVariable String category) {
        List<ExerciseType> exerciseTypes = exerciseTypeService.getExerciseTypesByCategory(category);
        return ResponseEntity.ok(exerciseTypes);
    }
}