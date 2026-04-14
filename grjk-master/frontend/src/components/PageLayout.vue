<template>
  <div class="page-layout">
    <el-container>
      <el-header>
        <div class="header-content">
          <div class="header-left">
            <el-button 
              :icon="ArrowLeft" 
              circle 
              @click="goBack"
              class="back-button"
            />
            <h1>{{ title }}</h1>
          </div>
          <div class="header-actions">
            <el-button type="primary" @click="goToHome" :icon="HomeFilled">
              <span class="hide-on-mobile">首页</span>
            </el-button>
            <el-button @click="logout" :icon="SwitchButton">
              <span class="hide-on-mobile">退出</span>
            </el-button>
          </div>
        </div>
      </el-header>
      <el-main>
        <div class="page-content">
          <slot></slot>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, HomeFilled, SwitchButton } from '@element-plus/icons-vue'

export default {
  name: 'PageLayout',
  props: {
    title: {
      type: String,
      required: true
    }
  },
  setup() {
    const router = useRouter()
    
    const goBack = () => {
      router.back()
    }
    
    const goToHome = () => {
      router.push('/home')
    }
    
    const logout = () => {
      localStorage.removeItem('token')
      ElMessage.success('已退出登录')
      router.push('/login')
    }
    
    return {
      goBack,
      goToHome,
      logout,
      ArrowLeft,
      HomeFilled,
      SwitchButton
    }
  }
}
</script>

<style scoped>
.page-layout {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.el-header {
  background-color: #409eff;
  color: white;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.back-button {
  background-color: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
}

.back-button:hover {
  background-color: rgba(255, 255, 255, 0.3);
}

.header-content h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 500;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.el-main {
  padding: 20px;
  min-height: calc(100vh - 60px);
}

.page-content {
  max-width: 1200px;
  margin: 0 auto;
}

/* Mobile responsive */
@media (max-width: 768px) {
  .header-content h1 {
    font-size: 18px;
  }
  
  .hide-on-mobile {
    display: none;
  }
  
  .header-actions {
    gap: 5px;
  }
  
  .header-actions .el-button {
    padding: 8px 12px;
  }
  
  .header-left {
    gap: 10px;
  }
  
  .el-main {
    padding: 10px;
  }
}

@media (max-width: 480px) {
  .header-content h1 {
    font-size: 16px;
  }
}
</style>
