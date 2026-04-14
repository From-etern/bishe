<template>
  <div class="recommendations-container">
    <header class="page-header">
      <div class="header-content">
        <div class="header-left">
          <el-button 
            :icon="ArrowLeft" 
            circle 
            @click="goBack"
            class="back-button"
          />
          <h2>健康建议</h2>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="goToHome" :icon="HomeFilled">
            <span class="hide-on-mobile">首页</span>
          </el-button>
        </div>
      </div>
    </header>

    <div class="main-content">
      <el-card class="info-card" shadow="hover">
        <p class="info-text">
          <el-icon><InfoFilled /></el-icon>
          基于您最近7天的健康数据，系统为您生成以下个性化建议
        </p>
      </el-card>

      <el-button 
        type="primary" 
        @click="loadRecommendations" 
        :loading="loading"
        style="margin-bottom: 20px;">
        <el-icon><Refresh /></el-icon>
        刷新建议
      </el-button>

      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="6" animated />
      </div>

      <div v-else-if="recommendations.length === 0" class="empty-state">
        <el-empty description="暂无健康建议，请先记录您的健康数据" />
      </div>

      <div v-else class="recommendations-list">
        <div v-if="highPriorityRecommendations.length > 0" class="priority-section">
          <h3 class="section-title high-priority">
            <el-icon><Warning /></el-icon>
            重要建议
          </h3>
          <el-card 
            v-for="(rec, index) in highPriorityRecommendations" 
            :key="'high-' + index"
            class="recommendation-card high"
            shadow="hover">
            <div class="card-header">
              <el-tag :type="getCategoryType(rec.category)" size="large">
                {{ getCategoryLabel(rec.category) }}
              </el-tag>
              <el-tag type="danger" size="small">高优先级</el-tag>
            </div>
            <h4 class="recommendation-title">{{ rec.title }}</h4>
            <p class="recommendation-content">{{ rec.content }}</p>
          </el-card>
        </div>

        <div v-if="mediumPriorityRecommendations.length > 0" class="priority-section">
          <h3 class="section-title medium-priority">
            <el-icon><InfoFilled /></el-icon>
            一般建议
          </h3>
          <el-card 
            v-for="(rec, index) in mediumPriorityRecommendations" 
            :key="'medium-' + index"
            class="recommendation-card medium"
            shadow="hover">
            <div class="card-header">
              <el-tag :type="getCategoryType(rec.category)" size="large">
                {{ getCategoryLabel(rec.category) }}
              </el-tag>
              <el-tag type="warning" size="small">中优先级</el-tag>
            </div>
            <h4 class="recommendation-title">{{ rec.title }}</h4>
            <p class="recommendation-content">{{ rec.content }}</p>
          </el-card>
        </div>

        <div v-if="lowPriorityRecommendations.length > 0" class="priority-section">
          <h3 class="section-title low-priority">
            <el-icon><SuccessFilled /></el-icon>
            保持建议
          </h3>
          <el-card 
            v-for="(rec, index) in lowPriorityRecommendations" 
            :key="'low-' + index"
            class="recommendation-card low"
            shadow="hover">
            <div class="card-header">
              <el-tag :type="getCategoryType(rec.category)" size="large">
                {{ getCategoryLabel(rec.category) }}
              </el-tag>
              <el-tag type="success" size="small">低优先级</el-tag>
            </div>
            <h4 class="recommendation-title">{{ rec.title }}</h4>
            <p class="recommendation-content">{{ rec.content }}</p>
          </el-card>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { InfoFilled, Warning, SuccessFilled, Refresh, ArrowLeft, HomeFilled } from '@element-plus/icons-vue'
import request from '../utils/request'

const router = useRouter()
const recommendations = ref([])
const loading = ref(false)

const highPriorityRecommendations = computed(() => 
  recommendations.value.filter(r => r.priority === 'HIGH')
)

const mediumPriorityRecommendations = computed(() => 
  recommendations.value.filter(r => r.priority === 'MEDIUM')
)

const lowPriorityRecommendations = computed(() => 
  recommendations.value.filter(r => r.priority === 'LOW')
)

const goBack = () => {
  router.back()
}

const goToHome = () => {
  router.push('/home')
}

const loadRecommendations = async () => {
  loading.value = true
  try {
    const response = await request.get('/recommendations')
    recommendations.value = response.recommendations || []
    
    if (recommendations.value.length === 0) {
      ElMessage.info('暂无健康建议，请先记录您的健康数据')
    }
  } catch (error) {
    console.error('加载建议失败:', error)
    ElMessage.error('加载建议失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const getCategoryLabel = (category) => {
  const labels = {
    'DIET': '饮食',
    'EXERCISE': '运动',
    'SLEEP': '睡眠'
  }
  return labels[category] || category
}

const getCategoryType = (category) => {
  const types = {
    'DIET': 'success',
    'EXERCISE': 'warning',
    'SLEEP': 'info'
  }
  return types[category] || 'info'
}

onMounted(() => {
  loadRecommendations()
})
</script>

<style scoped>
.recommendations-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.page-header {
  background-color: #f56c6c;
  color: white;
  padding: 12px 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.header-left h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 500;
}

.back-button {
  background-color: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
}

.back-button:hover {
  background-color: rgba(255, 255, 255, 0.3);
}

.main-content {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.info-card {
  margin-bottom: 20px;
  background: linear-gradient(135deg, #0ea5e9 0%, #14b8a6 100%);
  border: none;
}

.info-text {
  color: white;
  font-size: 16px;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.loading-container {
  padding: 20px;
}

.empty-state {
  padding: 60px 20px;
  text-align: center;
}

.recommendations-list {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.priority-section {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.section-title {
  font-size: 22px;
  margin: 0 0 10px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title.high-priority {
  color: #f56c6c;
}

.section-title.medium-priority {
  color: #e6a23c;
}

.section-title.low-priority {
  color: #67c23a;
}

.recommendation-card {
  transition: all 0.3s ease;
  border-left: 4px solid #dcdfe6;
}

.recommendation-card.high {
  border-left-color: #f56c6c;
  background: #fef0f0;
}

.recommendation-card.medium {
  border-left-color: #e6a23c;
  background: #fdf6ec;
}

.recommendation-card.low {
  border-left-color: #67c23a;
  background: #f0f9ff;
}

.recommendation-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.recommendation-title {
  font-size: 18px;
  color: #303133;
  margin: 0 0 10px 0;
  font-weight: 600;
}

.recommendation-content {
  font-size: 15px;
  color: #606266;
  line-height: 1.8;
  margin: 0;
  white-space: pre-line;
}

@media (max-width: 768px) {
  .header-left h2 {
    font-size: 16px;
  }
  
  .hide-on-mobile {
    display: none;
  }
  
  .main-content {
    padding: 15px;
  }

  .section-title {
    font-size: 18px;
  }

  .recommendation-title {
    font-size: 16px;
  }

  .recommendation-content {
    font-size: 14px;
  }
}
</style>
