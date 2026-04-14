package com.health.service;

import com.health.constant.CacheConstants;
import com.health.entity.ExerciseType;
import com.health.repository.ExerciseTypeRepository;
import com.health.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ExerciseTypeService {
    
    @Autowired
    private ExerciseTypeRepository exerciseTypeRepository;
    
    @Autowired
    private RedisUtil redisUtil;
    
    @PostConstruct
    public void initExerciseTypeDatabase() {
        if (exerciseTypeRepository.count() == 0) {
            loadExerciseTypeData();
        }
    }
    
    private void loadExerciseTypeData() {
        List<ExerciseType> exerciseTypes = new ArrayList<>();
        
        // 有氧运动
        exerciseTypes.add(new ExerciseType(null, "跑步", "有氧运动", 10.0, "慢跑或快跑，是最常见的有氧运动", null, null));
        exerciseTypes.add(new ExerciseType(null, "游泳", "有氧运动", 8.0, "全身性运动，对关节压力小", null, null));
        exerciseTypes.add(new ExerciseType(null, "骑行", "有氧运动", 6.8, "骑自行车，适合长时间锻炼", null, null));
        exerciseTypes.add(new ExerciseType(null, "快走", "有氧运动", 5.0, "快速步行，适合初学者", null, null));
        exerciseTypes.add(new ExerciseType(null, "跳绳", "有氧运动", 13.0, "高强度有氧运动，消耗热量快", null, null));
        
        // 球类运动
        exerciseTypes.add(new ExerciseType(null, "篮球", "球类运动", 7.5, "团队球类运动，综合性强", null, null));
        exerciseTypes.add(new ExerciseType(null, "足球", "球类运动", 8.0, "团队球类运动，全身性锻炼", null, null));
        exerciseTypes.add(new ExerciseType(null, "羽毛球", "球类运动", 6.5, "灵活性要求高，适合双人锻炼", null, null));
        exerciseTypes.add(new ExerciseType(null, "乒乓球", "球类运动", 5.5, "反应速度要求高，适合室内锻炼", null, null));
        exerciseTypes.add(new ExerciseType(null, "网球", "球类运动", 7.0, "高强度球类运动，需要技巧", null, null));
        
        // 体操类
        exerciseTypes.add(new ExerciseType(null, "健身操", "体操类", 6.0, "有节奏的全身性运动", null, null));
        exerciseTypes.add(new ExerciseType(null, "瑜伽", "体操类", 3.5, "注重柔韧性和平衡能力", null, null));
        exerciseTypes.add(new ExerciseType(null, "普拉提", "体操类", 4.0, "核心力量训练，改善体态", null, null));
        exerciseTypes.add(new ExerciseType(null, "舞蹈", "体操类", 5.5, "有节奏的全身性运动，趣味性强", null, null));
        
        // 力量训练
        exerciseTypes.add(new ExerciseType(null, "力量训练", "力量训练", 5.0, "增强肌肉力量的训练", null, null));
        exerciseTypes.add(new ExerciseType(null, "俯卧撑", "力量训练", 4.5, "上肢力量训练", null, null));
        exerciseTypes.add(new ExerciseType(null, "深蹲", "力量训练", 5.0, "下肢力量训练", null, null));
        exerciseTypes.add(new ExerciseType(null, "引体向上", "力量训练", 6.0, "背部和上肢力量训练", null, null));
        exerciseTypes.add(new ExerciseType(null, "仰卧起坐", "力量训练", 3.5, "腹部力量训练", null, null));
        
        // 户外活动
        exerciseTypes.add(new ExerciseType(null, "爬山", "户外活动", 7.0, "全身性有氧运动，自然环境锻炼", null, null));
        exerciseTypes.add(new ExerciseType(null, "徒步", "户外活动", 5.0, "低强度长时间户外活动", null, null));
        exerciseTypes.add(new ExerciseType(null, "攀岩", "户外活动", 9.0, "高强度全身性运动，需要技巧", null, null));
        exerciseTypes.add(new ExerciseType(null, "滑雪", "户外活动", 8.5, "冬季户外活动，全身性锻炼", null, null));
        exerciseTypes.add(new ExerciseType(null, "冲浪", "户外活动", 7.5, "水上运动，需要平衡能力", null, null));
        
        exerciseTypeRepository.saveAll(exerciseTypes);
    }
    
    @SuppressWarnings("unchecked")
    public List<ExerciseType> searchExerciseTypes(String keyword) {
        String cacheKey = CacheConstants.EXERCISE_TYPE_SEARCH_PREFIX + (keyword == null ? "all" : keyword.trim());
        
        // Try to get from cache
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            return (List<ExerciseType>) cached;
        }
        
        // Query from database
        List<ExerciseType> exerciseTypes;
        if (keyword == null || keyword.trim().isEmpty()) {
            exerciseTypes = exerciseTypeRepository.findAll();
        } else {
            exerciseTypes = exerciseTypeRepository.searchByName(keyword.trim());
        }
        
        // Save to cache
        redisUtil.set(cacheKey, exerciseTypes, CacheConstants.EXERCISE_TYPE_CACHE_EXPIRE);
        
        return exerciseTypes;
    }
    
    public Optional<ExerciseType> getExerciseTypeById(Long id) {
        String cacheKey = CacheConstants.EXERCISE_TYPE_ID_PREFIX + id;
        
        // Try to get from cache
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            return Optional.of((ExerciseType) cached);
        }
        
        // Query from database
        Optional<ExerciseType> exerciseType = exerciseTypeRepository.findById(id);
        
        // Save to cache if found
        exerciseType.ifPresent(et -> redisUtil.set(cacheKey, et, CacheConstants.EXERCISE_TYPE_CACHE_EXPIRE));
        
        return exerciseType;
    }
    
    public List<ExerciseType> getExerciseTypesByCategory(String category) {
        String cacheKey = CacheConstants.EXERCISE_TYPE_CATEGORY_PREFIX + category;
        
        // Try to get from cache
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            return (List<ExerciseType>) cached;
        }
        
        // Query from database
        List<ExerciseType> exerciseTypes = exerciseTypeRepository.findByCategory(category);
        
        // Save to cache
        redisUtil.set(cacheKey, exerciseTypes, CacheConstants.EXERCISE_TYPE_CACHE_EXPIRE);
        
        return exerciseTypes;
    }
    
    /**
     * Clear exercise type cache (call when exercise type data is updated)
     */
    public void clearExerciseTypeCache() {
        redisUtil.deleteByPattern(CacheConstants.EXERCISE_TYPE_PREFIX + "*");
    }
}