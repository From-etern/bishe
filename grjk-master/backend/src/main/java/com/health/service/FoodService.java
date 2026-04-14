package com.health.service;

import com.health.constant.CacheConstants;
import com.health.entity.Food;
import com.health.repository.FoodRepository;
import com.health.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class FoodService {
    
    @Autowired
    private FoodRepository foodRepository;
    
    @Autowired
    private RedisUtil redisUtil;
    
    @PostConstruct
    public void initFoodDatabase() {
        if (foodRepository.count() == 0) {
            loadChineseFoodData();
        }
    }
    
    private void loadChineseFoodData() {
        List<Food> foods = new ArrayList<>();
        
        // 主食类
        foods.add(new Food(null, "米饭", "主食", 116.0, "白米饭，中国主食"));
        foods.add(new Food(null, "馒头", "主食", 223.0, "白面馒头"));
        foods.add(new Food(null, "面条", "主食", 137.0, "煮面条"));
        foods.add(new Food(null, "包子", "主食", 227.0, "猪肉包子"));
        foods.add(new Food(null, "饺子", "主食", 198.0, "猪肉饺子"));
        foods.add(new Food(null, "油条", "主食", 388.0, "传统早餐"));
        foods.add(new Food(null, "烧饼", "主食", 326.0, "芝麻烧饼"));
        foods.add(new Food(null, "粥", "主食", 46.0, "白米粥"));
        foods.add(new Food(null, "炒饭", "主食", 174.0, "蛋炒饭"));
        foods.add(new Food(null, "煎饼", "主食", 336.0, "山东煎饼"));
        
        // 蔬菜类
        foods.add(new Food(null, "白菜", "蔬菜", 17.0, "大白菜"));
        foods.add(new Food(null, "菠菜", "蔬菜", 28.0, "新鲜菠菜"));
        foods.add(new Food(null, "西红柿", "蔬菜", 19.0, "番茄"));
        foods.add(new Food(null, "黄瓜", "蔬菜", 15.0, "新鲜黄瓜"));
        foods.add(new Food(null, "茄子", "蔬菜", 21.0, "紫茄子"));
        foods.add(new Food(null, "土豆", "蔬菜", 81.0, "马铃薯"));
        foods.add(new Food(null, "胡萝卜", "蔬菜", 39.0, "红萝卜"));
        foods.add(new Food(null, "青椒", "蔬菜", 22.0, "甜椒"));
        foods.add(new Food(null, "芹菜", "蔬菜", 20.0, "西芹"));
        foods.add(new Food(null, "豆角", "蔬菜", 28.0, "四季豆"));
        
        // 肉类
        foods.add(new Food(null, "猪肉", "肉类", 395.0, "五花肉"));
        foods.add(new Food(null, "牛肉", "肉类", 125.0, "瘦牛肉"));
        foods.add(new Food(null, "鸡肉", "肉类", 167.0, "鸡胸肉"));
        foods.add(new Food(null, "鸭肉", "肉类", 240.0, "鸭胸肉"));
        foods.add(new Food(null, "羊肉", "肉类", 203.0, "瘦羊肉"));
        foods.add(new Food(null, "鱼肉", "肉类", 104.0, "草鱼"));
        foods.add(new Food(null, "虾", "肉类", 93.0, "基围虾"));
        foods.add(new Food(null, "鸡蛋", "肉类", 147.0, "鸡蛋"));
        foods.add(new Food(null, "猪肝", "肉类", 129.0, "猪肝"));
        foods.add(new Food(null, "培根", "肉类", 541.0, "烟熏培根"));
        
        // 豆制品
        foods.add(new Food(null, "豆腐", "豆制品", 81.0, "嫩豆腐"));
        foods.add(new Food(null, "豆浆", "豆制品", 31.0, "无糖豆浆"));
        foods.add(new Food(null, "豆腐干", "豆制品", 140.0, "五香豆干"));
        foods.add(new Food(null, "腐竹", "豆制品", 459.0, "干腐竹"));
        foods.add(new Food(null, "豆皮", "豆制品", 409.0, "干豆皮"));
        
        // 水果类
        foods.add(new Food(null, "苹果", "水果", 52.0, "红富士苹果"));
        foods.add(new Food(null, "香蕉", "水果", 91.0, "香蕉"));
        foods.add(new Food(null, "橙子", "水果", 48.0, "脐橙"));
        foods.add(new Food(null, "葡萄", "水果", 69.0, "巨峰葡萄"));
        foods.add(new Food(null, "西瓜", "水果", 26.0, "西瓜"));
        foods.add(new Food(null, "梨", "水果", 44.0, "雪梨"));
        foods.add(new Food(null, "桃子", "水果", 48.0, "水蜜桃"));
        foods.add(new Food(null, "草莓", "水果", 30.0, "草莓"));
        foods.add(new Food(null, "芒果", "水果", 35.0, "芒果"));
        foods.add(new Food(null, "猕猴桃", "水果", 56.0, "奇异果"));
        
        // 零食类
        foods.add(new Food(null, "薯片", "零食", 548.0, "油炸薯片"));
        foods.add(new Food(null, "饼干", "零食", 433.0, "苏打饼干"));
        foods.add(new Food(null, "巧克力", "零食", 589.0, "黑巧克力"));
        foods.add(new Food(null, "瓜子", "零食", 606.0, "葵花籽"));
        foods.add(new Food(null, "花生", "零食", 574.0, "炒花生"));
        
        // 饮料类
        foods.add(new Food(null, "牛奶", "饮料", 54.0, "全脂牛奶"));
        foods.add(new Food(null, "酸奶", "饮料", 72.0, "原味酸奶"));
        foods.add(new Food(null, "可乐", "饮料", 43.0, "可口可乐"));
        foods.add(new Food(null, "橙汁", "饮料", 45.0, "鲜榨橙汁"));
        foods.add(new Food(null, "绿茶", "饮料", 0.0, "无糖绿茶"));
        
        foodRepository.saveAll(foods);
    }
    
    @SuppressWarnings("unchecked")
    public List<Food> searchFoods(String keyword) {
        String cacheKey = CacheConstants.FOOD_SEARCH_PREFIX + (keyword == null ? "all" : keyword.trim());
        
        // Try to get from cache
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            return (List<Food>) cached;
        }
        
        // Query from database
        List<Food> foods;
        if (keyword == null || keyword.trim().isEmpty()) {
            foods = foodRepository.findAll();
        } else {
            foods = foodRepository.searchByName(keyword.trim());
        }
        
        // Save to cache
        redisUtil.set(cacheKey, foods, CacheConstants.FOOD_CACHE_EXPIRE);
        
        return foods;
    }
    
    public Optional<Food> getFoodById(Long id) {
        String cacheKey = CacheConstants.FOOD_ID_PREFIX + id;
        
        // Try to get from cache
        Object cached = redisUtil.get(cacheKey);
        if (cached != null) {
            return Optional.of((Food) cached);
        }
        
        // Query from database
        Optional<Food> food = foodRepository.findById(id);
        
        // Save to cache if found
        food.ifPresent(f -> redisUtil.set(cacheKey, f, CacheConstants.FOOD_CACHE_EXPIRE));
        
        return food;
    }
    
    /**
     * Clear food cache (call when food data is updated)
     */
    public void clearFoodCache() {
        redisUtil.deleteByPattern(CacheConstants.FOOD_PREFIX + "*");
    }
}
