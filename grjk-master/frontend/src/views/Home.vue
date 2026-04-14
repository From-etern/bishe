<template>
  <div class="home-container">
    <header class="home-header">
      <div class="logo">
        <span class="logo-icon">🏥</span>
        <span class="logo-text">个人健康管理系统</span>
      </div>
      <div class="header-right">
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-avatar :size="36" class="user-avatar">{{ username?.charAt(0) }}</el-avatar>
            <span class="username hide-on-mobile">{{ username }}</span>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>
                个人设置
              </el-dropdown-item>
              <el-dropdown-item command="admin" v-if="isAdmin">
                <el-icon><Setting /></el-icon>
                管理后台
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>

    <main class="home-main">
      <div class="health-tip-card">
        <div class="tip-icon">💡</div>
        <div class="tip-content">
          <div class="tip-title">今日健康提示</div>
          <div class="tip-text">{{ currentTip }}</div>
        </div>
        <el-button text @click="refreshTip" class="refresh-btn">
          换一条
        </el-button>
      </div>

      <div class="overview-cards">
        <div class="overview-card diet" @click="goToDiet">
          <div class="card-icon">🍚</div>
          <div class="card-content">
            <div class="card-title">今日饮食</div>
            <div class="card-value">{{ todayCalories }} kcal</div>
          </div>
        </div>
        
        <div class="overview-card exercise" @click="goToExercise">
          <div class="card-icon">🏃</div>
          <div class="card-content">
            <div class="card-title">今日运动</div>
            <div class="card-value">{{ todayExercise }} 分钟</div>
          </div>
        </div>
        
        <div class="overview-card sleep" @click="goToSleep">
          <div class="card-icon">😴</div>
          <div class="card-content">
            <div class="card-title">昨晚睡眠</div>
            <div class="card-value">{{ lastSleep }} 小时</div>
          </div>
        </div>
        
        <div class="overview-card bmi" @click="goToProfile">
          <div class="card-icon">📊</div>
          <div class="card-content">
            <div class="card-title">BMI指数</div>
            <div class="card-value">{{ bmi || '--' }}</div>
            <div class="card-status" :class="bmiStatusClass" v-if="bmi">{{ bmiStatus }}</div>
          </div>
        </div>
      </div>

      <div class="quick-actions">
        <h3>快捷操作</h3>
        <div class="action-buttons">
          <el-button type="primary" size="large" @click="goToDiet">
            <el-icon><Food /></el-icon>
            记录饮食
          </el-button>
          <el-button type="success" size="large" @click="goToExercise">
            <el-icon><Bicycle /></el-icon>
            记录运动
          </el-button>
          <el-button type="warning" size="large" @click="goToSleep">
            <el-icon><Moon /></el-icon>
            记录睡眠
          </el-button>
          <el-button type="info" size="large" @click="goToAnalytics">
            <el-icon><DataAnalysis /></el-icon>
            数据分析
          </el-button>
          <el-button type="danger" size="large" @click="goToRecommendations">
            <el-icon><Document /></el-icon>
            健康建议
          </el-button>
          <el-button size="large" @click="goToCheckup">
            <el-icon><Checked /></el-icon>
            体检记录
          </el-button>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, SwitchButton, Food, Bicycle, Moon, DataAnalysis, Document, Setting, Checked } from '@element-plus/icons-vue'
import request from '../utils/request'

export default {
  name: 'Home',
  components: {
    User,
    SwitchButton,
    Setting,
    Food,
    Bicycle,
    Moon,
    DataAnalysis,
    Document,
    Checked
  },
  setup() {
    const router = useRouter()
    const username = ref(localStorage.getItem('username') || '')
    const isAdmin = ref(localStorage.getItem('userRole') === 'ADMIN')
    
    const todayCalories = ref(0)
    const todayExercise = ref(0)
    const lastSleep = ref(0)
    const bmi = ref(null)
    const profileLoaded = ref(false)
    
    const healthTips = [
      "每天保持7-8小时睡眠，有助于提高免疫力和记忆力。",
      "建议每天饮水1500-2000ml，保持身体水分平衡。",
      "久坐办公每小时起身活动5分钟，预防颈椎和腰椎问题。",
      "每天摄入300-500克蔬菜，补充膳食纤维和维生素。",
      "饭后散步30分钟，有助于消化和控制血糖。",
      "每周至少进行150分钟中等强度有氧运动。",
      "睡前1小时避免使用电子设备，提高睡眠质量。",
      "控制盐摄入量，每天不超过6克，预防高血压。",
      "早餐要吃好，晚餐要吃少，保持规律饮食习惯。",
      "保持乐观心态，学会释放压力，有益身心健康。",
      "每天吃一份水果，补充维生素和抗氧化物质。",
      "定期体检，早发现早治疗，预防胜于治疗。",
      "保持正确的坐姿和站姿，保护脊椎健康。",
      "适量摄入坚果，补充优质脂肪和蛋白质。",
      "养成定时排便的习惯，维护肠道健康。"
    ]
    
    const currentTip = ref(healthTips[Math.floor(Math.random() * healthTips.length)])
    
    const refreshTip = () => {
      let newTip = currentTip.value
      while (newTip === currentTip.value) {
        newTip = healthTips[Math.floor(Math.random() * healthTips.length)]
      }
      currentTip.value = newTip
    }
    
    const bmiStatus = computed(() => {
      if (!bmi.value) return ''
      if (bmi.value < 18.5) return '偏瘦'
      if (bmi.value < 24) return '正常'
      if (bmi.value < 28) return '偏胖'
      return '肥胖'
    })
    
    const bmiStatusClass = computed(() => {
      if (!bmi.value) return ''
      if (bmi.value < 18.5) return 'thin'
      if (bmi.value < 24) return 'normal'
      if (bmi.value < 28) return 'overweight'
      return 'obese'
    })
    
    const loadProfile = async () => {
      try {
        const response = await request.get('/users/profile')
        bmi.value = response.bmi
        profileLoaded.value = true
        
        if (!response.height || !response.weight || !response.age) {
          ElMessageBox.confirm(
            '完善个人信息可以获得更精准的健康建议，是否现在完善？',
            '提示',
            {
              confirmButtonText: '去完善',
              cancelButtonText: '稍后再说',
              type: 'info'
            }
          ).then(() => {
            router.push('/profile')
          }).catch(() => {})
        }
      } catch (error) {
        console.error('加载个人信息失败:', error)
      }
    }
    
    const loadTodayData = async () => {
      const today = new Date().toISOString().split('T')[0]
      
      try {
        const dietSummary = await request.get('/diet/daily-summary', {
          params: { date: today }
        })
        todayCalories.value = dietSummary.totalCalories ? Math.round(dietSummary.totalCalories) : 0
      } catch (error) {
        console.error('加载饮食数据失败:', error)
      }
      
      try {
        const exerciseStats = await request.get('/analytics/exercise-stats', {
          params: { startDate: today, endDate: today }
        })
        todayExercise.value = exerciseStats.totalDuration || 0
      } catch (error) {
        console.error('加载运动数据失败:', error)
      }
      
      try {
        const yesterday = new Date()
        yesterday.setDate(yesterday.getDate() - 1)
        const yesterdayStr = yesterday.toISOString().split('T')[0]
        const sleepStats = await request.get('/analytics/sleep-quality', {
          params: { startDate: yesterdayStr, endDate: yesterdayStr }
        })
        lastSleep.value = sleepStats.avgDuration ? (sleepStats.avgDuration / 60).toFixed(1) : 0
      } catch (error) {
        console.error('加载睡眠数据失败:', error)
      }
    }
    
    const handleCommand = (command) => {
      if (command === 'profile') {
        router.push('/profile')
      } else if (command === 'admin') {
        router.push('/admin/dashboard')
      } else if (command === 'logout') {
        logout()
      }
    }
    
    const goToProfile = () => {
      router.push('/profile')
    }
    
    const goToDiet = () => {
      router.push('/diet')
    }
    
    const goToExercise = () => {
      router.push('/exercise')
    }
    
    const goToSleep = () => {
      router.push('/sleep')
    }
    
    const goToAnalytics = () => {
      router.push('/analytics')
    }
    
    const goToRecommendations = () => {
      router.push('/recommendations')
    }
    
    const goToCheckup = () => {
      router.push('/checkup')
    }
    
    const logout = () => {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      localStorage.removeItem('userRole')
      localStorage.removeItem('userId')
      ElMessage.success('已退出登录')
      router.push('/login')
    }
    
    onMounted(() => {
      loadProfile()
      loadTodayData()
    })
    
    return {
      username,
      isAdmin,
      currentTip,
      todayCalories,
      todayExercise,
      lastSleep,
      bmi,
      bmiStatus,
      bmiStatusClass,
      refreshTip,
      handleCommand,
      goToProfile,
      goToDiet,
      goToExercise,
      goToSleep,
      goToAnalytics,
      goToRecommendations,
      goToCheckup,
      logout,
      User,
      SwitchButton,
      Setting,
      Food,
      Bicycle,
      Moon,
      DataAnalysis,
      Document,
      Checked
    }
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.home-header {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  font-size: 28px;
}

.logo-text {
  color: white;
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 4px 12px;
  border-radius: 20px;
  transition: background 0.3s;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.2);
}

.user-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.username {
  color: white;
  font-weight: 500;
}

.home-main {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.health-tip-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  padding: 20px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.tip-icon {
  font-size: 36px;
  flex-shrink: 0;
}

.tip-content {
  flex: 1;
}

.tip-title {
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
  font-size: 14px;
}

.tip-text {
  color: #666;
  font-size: 15px;
  line-height: 1.5;
}

.refresh-btn {
  color: #667eea;
  flex-shrink: 0;
}

.overview-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.overview-card {
  background: white;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.overview-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.card-icon {
  font-size: 40px;
  flex-shrink: 0;
}

.card-content {
  flex: 1;
}

.card-title {
  font-size: 14px;
  color: #999;
  margin-bottom: 4px;
}

.card-value {
  font-size: 24px;
  font-weight: 700;
  color: #333;
}

.card-status {
  display: inline-block;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  margin-top: 4px;
}

.card-status.normal {
  background: #e8f5e9;
  color: #4caf50;
}

.card-status.thin {
  background: #e3f2fd;
  color: #2196f3;
}

.card-status.overweight {
  background: #fff3e0;
  color: #ff9800;
}

.card-status.obese {
  background: #ffebee;
  color: #f44336;
}

.quick-actions {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.quick-actions h3 {
  margin: 0 0 20px 0;
  font-size: 18px;
  color: #333;
}

.action-buttons {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 12px;
}

.action-buttons .el-button {
  height: 50px;
  font-size: 15px;
  font-weight: 500;
  border-radius: 12px;
}

@media (max-width: 768px) {
  .home-header {
    padding: 12px 16px;
  }
  
  .logo-text {
    font-size: 16px;
  }
  
  .home-main {
    padding: 16px;
  }
  
  .health-tip-card {
    flex-direction: column;
    text-align: center;
    padding: 16px;
  }
  
  .tip-icon {
    font-size: 28px;
  }
  
  .overview-cards {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
  
  .overview-card {
    padding: 16px;
    flex-direction: column;
    text-align: center;
    gap: 8px;
  }
  
  .card-icon {
    font-size: 32px;
  }
  
  .card-value {
    font-size: 20px;
  }
  
  .action-buttons {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .hide-on-mobile {
    display: none;
  }
}

@media (max-width: 480px) {
  .overview-cards {
    grid-template-columns: 1fr;
  }
  
  .action-buttons {
    grid-template-columns: 1fr;
  }
}
</style>
