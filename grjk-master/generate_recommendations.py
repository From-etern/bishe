import json
import random

# 生成推荐数据的函数
def generate_recommendations():
    recommendations = []
    
    # 饮食推荐模板
    diet_templates = [
        {
            "category": "DIET",
            "title": "热量摄入超标",
            "content": "您的平均每日热量摄入超标，建议减少高热量食物摄入，增加蔬菜和水果的比例。",
            "priority": "HIGH"
        },
        {
            "category": "DIET",
            "title": "热量摄入偏高",
            "content": "您的平均每日热量摄入略高于推荐值，建议适当控制饮食，增加运动量。",
            "priority": "MEDIUM"
        },
        {
            "category": "DIET",
            "title": "热量摄入不足",
            "content": "您的平均每日热量摄入低于推荐值，建议增加