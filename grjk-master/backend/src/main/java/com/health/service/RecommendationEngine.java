package com.health.service;

import com.health.dto.RecommendationResponse.Recommendation;
import com.health.entity.User;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 建议生成引擎
 * 根据用户数据生成个性化健康建议
 */
@Component
public class RecommendationEngine {
    
    private static final int RECOMMENDED_WEEKLY_EXERCISE = 150;
    
    private static final int RECOMMENDED_DAILY_SLEEP = 420;
    
    /**
     * 生成饮食建议
     */
    public List<Recommendation> generateDietRecommendations(User user, double avgDailyCalories) {
        List<Recommendation> recommendations = new ArrayList<>();
        
        double recommendedCalories = getRecommendedCalories(user);
        
        if (avgDailyCalories > 0 && avgDailyCalories > recommendedCalories * 1.2) {
            double difference = (avgDailyCalories - recommendedCalories) / recommendedCalories * 100;
            StringBuilder content = new StringBuilder();
            content.append(String.format("您的平均每日热量摄入为%.0f千卡，超过推荐值%.0f千卡（超标%.1f%%）。\n", 
                    avgDailyCalories, recommendedCalories, difference));
            
            if (user.getHeight() != null && user.getWeight() != null && user.getAge() != null) {
                content.append(String.format("根据您的身体数据（身高%.0fcm，体重%.1fkg，%d岁），建议每日摄入约%.0f千卡。\n\n",
                        user.getHeight(), user.getWeight(), user.getAge(), recommendedCalories));
            } else {
                content.append(String.format("建议每日摄入约%.0f千卡。\n\n", recommendedCalories));
            }
            
            content.append("建议：\n");
            content.append("1. 减少高热量食物摄入，如油炸食品、甜点\n");
            content.append("2. 增加蔬菜和水果的比例\n");
            content.append("3. 控制每餐的食量，采用少食多餐的方式\n");
            content.append("4. 避免夜宵和高糖饮料");
            
            recommendations.add(new Recommendation(
                    "DIET",
                    "热量摄入超标",
                    content.toString(),
                    "HIGH"
            ));
        } else if (avgDailyCalories > 0 && avgDailyCalories > recommendedCalories * 1.1) {
            recommendations.add(new Recommendation(
                    "DIET",
                    "热量摄入偏高",
                    String.format("您的平均每日热量摄入为%.0f千卡，略高于推荐值%.0f千卡。建议适当控制饮食，增加运动量。",
                            avgDailyCalories, recommendedCalories),
                    "MEDIUM"
            ));
        } else if (avgDailyCalories > 0 && avgDailyCalories < recommendedCalories * 0.8) {
            recommendations.add(new Recommendation(
                    "DIET",
                    "热量摄入不足",
                    String.format("您的平均每日热量摄入为%.0f千卡，低于推荐值%.0f千卡。建议增加营养摄入，保证身体所需能量。",
                            avgDailyCalories, recommendedCalories),
                    "MEDIUM"
            ));
        }
        
        if (user.getBmi() != null) {
            if (user.getBmi() > 28) {
                recommendations.add(new Recommendation(
                        "DIET",
                        "体重管理建议",
                        String.format("您的BMI为%.1f，属于肥胖范围。建议咨询营养师制定科学的减重计划，控制热量摄入。", user.getBmi()),
                        "HIGH"
                ));
            } else if (user.getBmi() > 24) {
                recommendations.add(new Recommendation(
                        "DIET",
                        "体重管理建议",
                        String.format("您的BMI为%.1f，属于超重范围。建议适当控制饮食，增加运动。", user.getBmi()),
                        "MEDIUM"
                ));
            } else if (user.getBmi() < 18.5) {
                recommendations.add(new Recommendation(
                        "DIET",
                        "体重管理建议",
                        String.format("您的BMI为%.1f，属于偏瘦范围。建议增加营养摄入，适当增重。", user.getBmi()),
                        "MEDIUM"
                ));
            }
        }
        
        return recommendations;
    }
    
    /**
     * 生成运动建议
     */
    public List<Recommendation> generateExerciseRecommendations(User user, int weeklyExerciseDuration) {
        List<Recommendation> recommendations = new ArrayList<>();
        
        if (weeklyExerciseDuration < RECOMMENDED_WEEKLY_EXERCISE * 0.5) {
            recommendations.add(new Recommendation(
                    "EXERCISE",
                    "运动量严重不足",
                    String.format("您本周运动时长为%d分钟，远低于推荐的%d分钟。建议：\n" +
                            "1. 每天至少进行30分钟中等强度运动\n" +
                            "2. 可以选择快走、慢跑、游泳、骑行等有氧运动\n" +
                            "3. 从低强度开始，逐步增加运动量\n" +
                            "4. 将运动融入日常生活，如爬楼梯代替电梯",
                            weeklyExerciseDuration, RECOMMENDED_WEEKLY_EXERCISE),
                    "HIGH"
            ));
        } else if (weeklyExerciseDuration < RECOMMENDED_WEEKLY_EXERCISE) {
            recommendations.add(new Recommendation(
                    "EXERCISE",
                    "运动量不足",
                    String.format("您本周运动时长为%d分钟，低于推荐的%d分钟。建议增加运动频率和时长。",
                            weeklyExerciseDuration, RECOMMENDED_WEEKLY_EXERCISE),
                    "MEDIUM"
            ));
        } else {
            recommendations.add(new Recommendation(
                    "EXERCISE",
                    "运动量达标",
                    String.format("您本周运动时长为%d分钟，已达到推荐标准。继续保持！可以尝试增加运动强度或多样性。",
                            weeklyExerciseDuration),
                    "LOW"
            ));
        }
        
        if (user.getAge() != null) {
            if (user.getAge() > 60) {
                recommendations.add(new Recommendation(
                        "EXERCISE",
                        "适龄运动建议",
                        "建议选择低冲击性运动，如太极、瑜伽、游泳等，注意运动安全，避免过度运动。",
                        "LOW"
                ));
            } else if (user.getAge() < 30) {
                recommendations.add(new Recommendation(
                        "EXERCISE",
                        "适龄运动建议",
                        "年轻人可以尝试更多样化的运动，如球类运动、力量训练等，培养长期运动习惯。",
                        "LOW"
                ));
            }
        }
        
        return recommendations;
    }
    
    /**
     * 生成睡眠建议
     */
    public List<Recommendation> generateSleepRecommendations(User user, double avgDailySleepDuration) {
        List<Recommendation> recommendations = new ArrayList<>();
        
        int avgSleepMinutes = (int) avgDailySleepDuration;
        
        if (avgSleepMinutes < RECOMMENDED_DAILY_SLEEP * 0.8) {
            recommendations.add(new Recommendation(
                    "SLEEP",
                    "睡眠严重不足",
                    String.format("您的平均每日睡眠时长为%.1f小时，远低于推荐的7小时。建议：\n" +
                            "1. 建立规律的作息时间，每天同一时间入睡和起床\n" +
                            "2. 睡前1小时避免使用电子设备\n" +
                            "3. 保持卧室安静、黑暗、凉爽\n" +
                            "4. 避免睡前饮用咖啡因饮料\n" +
                            "5. 如持续失眠，建议咨询医生",
                            avgSleepMinutes / 60.0),
                    "HIGH"
            ));
        } else if (avgSleepMinutes < RECOMMENDED_DAILY_SLEEP) {
            recommendations.add(new Recommendation(
                    "SLEEP",
                    "睡眠不足",
                    String.format("您的平均每日睡眠时长为%.1f小时，低于推荐的7小时。建议适当提前入睡时间，保证充足睡眠。",
                            avgSleepMinutes / 60.0),
                    "MEDIUM"
            ));
        } else if (avgSleepMinutes > 540) {
            recommendations.add(new Recommendation(
                    "SLEEP",
                    "睡眠时间偏长",
                    String.format("您的平均每日睡眠时长为%.1f小时，超过9小时。过长的睡眠可能影响精神状态，建议保持7-8小时的睡眠。",
                            avgSleepMinutes / 60.0),
                    "LOW"
            ));
        } else {
            recommendations.add(new Recommendation(
                    "SLEEP",
                    "睡眠充足",
                    String.format("您的平均每日睡眠时长为%.1f小时，睡眠充足。继续保持良好的睡眠习惯！",
                            avgSleepMinutes / 60.0),
                    "LOW"
            ));
        }
        
        return recommendations;
    }
    
    /**
     * 计算推荐的每日热量摄入
     * 使用 Mifflin-St Jeor 公式计算基础代谢率(BMR)
     * BMR = 10×体重 + 6.25×身高 - 5×年龄 + s
     * 其中 s = 5（男性）或 -161（女性）
     */
    private double getRecommendedCalories(User user) {
        if (user.getWeight() == null || user.getHeight() == null || user.getAge() == null) {
            return getDefaultCalories(user);
        }
        
        double weight = user.getWeight();
        double height = user.getHeight();
        int age = user.getAge();
        
        double bmr;
        if ("男".equals(user.getGender()) || "male".equalsIgnoreCase(user.getGender())) {
            bmr = 10 * weight + 6.25 * height - 5 * age + 5;
        } else {
            bmr = 10 * weight + 6.25 * height - 5 * age - 161;
        }
        
        double activityFactor = 1.375;
        
        return bmr * activityFactor;
    }
    
    /**
     * 获取默认热量值（当缺少用户数据时）
     */
    private double getDefaultCalories(User user) {
        if ("男".equals(user.getGender()) || "male".equalsIgnoreCase(user.getGender())) {
            return 2400;
        } else if ("女".equals(user.getGender()) || "female".equalsIgnoreCase(user.getGender())) {
            return 2000;
        }
        return 2200;
    }
}
