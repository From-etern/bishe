<template>
  <div class="sleep-container">
    <header class="page-header">
      <div class="header-content">
        <div class="header-left">
          <el-button 
            :icon="ArrowLeft" 
            circle 
            @click="goBack"
            class="back-button"
          />
          <h2>睡眠记录</h2>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="goToHome" :icon="HomeFilled">
            <span class="hide-on-mobile">首页</span>
          </el-button>
        </div>
      </div>
    </header>

    <el-card class="form-card">
      <h3>添加睡眠记录</h3>
      <el-form :model="sleepForm" label-width="120px">
        <el-form-item label="入睡时间">
          <el-date-picker
            v-model="sleepForm.sleepTime"
            type="datetime"
            placeholder="选择入睡时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        
        <el-form-item label="起床时间">
          <el-date-picker
            v-model="sleepForm.wakeTime"
            type="datetime"
            placeholder="选择起床时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        
        <el-form-item label="睡眠质量评分">
          <el-rate v-model="sleepForm.qualityScore" :max="5" />
          <span style="margin-left: 10px;">{{ sleepForm.qualityScore }} 分</span>
        </el-form-item>
        
        <el-form-item v-if="estimatedDuration" label="预计时长">
          <span class="duration-info">{{ estimatedDuration }}</span>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="addSleepRecord">添加记录</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="list-card">
      <h3>睡眠记录列表</h3>
      <el-table :data="sleepRecords" style="width: 100%">
        <el-table-column prop="sleepTime" label="入睡时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.sleepTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="wakeTime" label="起床时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.wakeTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="睡眠时长" width="120">
          <template #default="scope">
            {{ formatDuration(scope.row.duration) }}
          </template>
        </el-table-column>
        <el-table-column prop="qualityScore" label="质量评分" width="120">
          <template #default="scope">
            <el-rate v-model="scope.row.qualityScore" disabled :max="5" />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="danger" size="small" @click="deleteSleepRecord(scope.row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, HomeFilled } from '@element-plus/icons-vue'
import request from '../utils/request'

export default {
  name: 'Sleep',
  setup() {
    const router = useRouter()
    const sleepForm = ref({
      sleepTime: '',
      wakeTime: '',
      qualityScore: 3
    })
    const sleepRecords = ref([])

    const estimatedDuration = computed(() => {
      if (!sleepForm.value.sleepTime || !sleepForm.value.wakeTime) {
        return null
      }
      
      const sleep = new Date(sleepForm.value.sleepTime)
      const wake = new Date(sleepForm.value.wakeTime)
      const diffMinutes = Math.floor((wake - sleep) / (1000 * 60))
      
      if (diffMinutes <= 0) {
        return '起床时间必须晚于入睡时间'
      }
      
      return formatDuration(diffMinutes)
    })

    const goBack = () => {
      router.back()
    }

    const goToHome = () => {
      router.push('/home')
    }

    const addSleepRecord = async () => {
      if (!sleepForm.value.sleepTime || !sleepForm.value.wakeTime || !sleepForm.value.qualityScore) {
        ElMessage.warning('请填写完整信息')
        return
      }

      const sleep = new Date(sleepForm.value.sleepTime)
      const wake = new Date(sleepForm.value.wakeTime)
      
      if (wake <= sleep) {
        ElMessage.warning('起床时间必须晚于入睡时间')
        return
      }

      try {
        await request.post('/sleep', sleepForm.value)
        ElMessage.success('添加成功')
        resetForm()
        loadSleepRecords()
      } catch (error) {
        ElMessage.error(error.response?.data || '添加失败')
      }
    }

    const resetForm = () => {
      sleepForm.value = {
        sleepTime: '',
        wakeTime: '',
        qualityScore: 3
      }
    }

    const loadSleepRecords = async () => {
      try {
        sleepRecords.value = await request.get('/sleep')
      } catch (error) {
        ElMessage.error('加载记录失败')
      }
    }

    const formatDateTime = (dateTime) => {
      return new Date(dateTime).toLocaleString('zh-CN')
    }

    const formatDuration = (minutes) => {
      const hours = Math.floor(minutes / 60)
      const mins = minutes % 60
      return `${hours}小时${mins}分钟`
    }

    const deleteSleepRecord = async (id) => {
      try {
        await request.delete(`/sleep/${id}`)
        ElMessage.success('删除成功')
        loadSleepRecords()
      } catch (error) {
        ElMessage.error('删除失败: ' + (error.response?.data || '未知错误'))
      }
    }

    onMounted(() => {
      loadSleepRecords()
    })

    return {
      sleepForm,
      sleepRecords,
      estimatedDuration,
      addSleepRecord,
      deleteSleepRecord,
      resetForm,
      formatDateTime,
      formatDuration,
      goBack,
      goToHome,
      ArrowLeft,
      HomeFilled
    }
  }
}
</script>

<style scoped>
.sleep-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 20px;
}

.page-header {
  background-color: #e6a23c;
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

.form-card,
.list-card {
  margin: 20px auto;
  max-width: 1200px;
}

.duration-info {
  font-size: 16px;
  color: #67c23a;
  font-weight: bold;
}

@media (max-width: 768px) {
  .header-left h2 {
    font-size: 16px;
  }
  
  .hide-on-mobile {
    display: none;
  }
  
  .form-card,
  .list-card {
    margin: 10px;
  }
}
</style>
