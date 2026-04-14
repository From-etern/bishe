package com.health.constant;

public class CacheConstants {
    
    // Cache key prefixes
    public static final String FOOD_PREFIX = "food:";
    public static final String FOOD_SEARCH_PREFIX = "food:search:";
    public static final String FOOD_ID_PREFIX = "food:id:";
    
    public static final String EXERCISE_TYPE_PREFIX = "exercise_type:";
    public static final String EXERCISE_TYPE_SEARCH_PREFIX = "exercise_type:search:";
    public static final String EXERCISE_TYPE_ID_PREFIX = "exercise_type:id:";
    public static final String EXERCISE_TYPE_CATEGORY_PREFIX = "exercise_type:category:";
    
    public static final String USER_PREFIX = "user:";
    public static final String USER_INFO_PREFIX = "user:info:";
    
    public static final String ANALYTICS_PREFIX = "analytics:";
    public static final String RECOMMENDATION_PREFIX = "recommendation:";
    
    // Cache expiration times (in seconds)
    public static final long FOOD_CACHE_EXPIRE = 24 * 60 * 60; // 24 hours
    public static final long EXERCISE_TYPE_CACHE_EXPIRE = 24 * 60 * 60; // 24 hours
    public static final long USER_CACHE_EXPIRE = 30 * 60; // 30 minutes
    public static final long ANALYTICS_CACHE_EXPIRE = 5 * 60; // 5 minutes
    public static final long RECOMMENDATION_CACHE_EXPIRE = 60 * 60; // 1 hour
    
    private CacheConstants() {
        // Utility class
    }
}
