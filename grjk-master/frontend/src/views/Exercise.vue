<template>
  <div class="exercise-container">
    <header class="page-header">
      <div class="header-content">
        <div class="header-left">
          <el-button 
            :icon="ArrowLeft" 
            circle 
            @click="goBack"
            class="back-button"
          />
          <h2>运动记录</h2>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="goToHome" :icon="HomeFilled">
            <span class="hide-on-mobile">首页</span>
          </el-button>
        </div>
      </div>
    </header>

    <el-card class="form-card">
      <h3>添加运动记录</h3>
      <el-form :model="exerciseForm" label-width="100px">
        <el-form-item label="运动类型">
          <el-select
            v-model="exerciseForm.exerciseType"
            filterable
            remote
            :remote-method="searchExerciseTypes"
            :loading="exerciseTypeLoading"
            placeholder="搜索或选择运动类型"
            @change="onExerciseTypeSelect"
            clearable
            style="width: 100%"
          >
            <el-option-group
              v-for="group in exerciseTypeGroups"
              :key="group.label"
              :label="group.label"
            >
              <el-option
                v-for="type in group.options"
                :key="type.id"
                :label="type.name"
                :value="type.name"
              >
                <div class="exercise-type-option">
                  <span class="exercise-type-name">{{ type.name }}</span>
                  <span class="exercise-type-calories">{{ type.caloriesPerMinute }} kcal/分钟</span>
                </div>
              </el-option>
            </el-option-group>
          </el-select>
          <div v-if="selectedExerciseType" class="exercise-type-info">
            <el-tag type="info" size="small">{{ selectedExerciseType.category }}</el-tag>
            <span class="exercise-type-desc">{{ selectedExerciseType.description || '暂无描述' }}</span>
          </div>
        </el-form-item>
        
        <el-form-item label="时长(分钟)">
          <el-input-number 
            v-model="exerciseForm.duration" 
            :min="1" 
            :max="1440"
            @change="calculateCalories"
          />
        </el-form-item>
        
        <el-form-item label="热量消耗(卡路里)">
          <el-input-number 
            v-model="exerciseForm.caloriesBurned" 
            :min="0" 
            :precision="1"
            :disabled="!!selectedExerciseType"
          />
          <span v-if="selectedExerciseType" class="calories-tip">
            (自动计算: {{ selectedExerciseType.caloriesPerMinute }} kcal/分钟 × {{ exerciseForm.duration }}分钟)
          </span>
        </el-form-item>
        
        <el-form-item label="记录时间">
          <el-date-picker
            v-model="exerciseForm.recordTime"
            type="datetime"
            placeholder="选择日期时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="addExerciseRecord">添加记录</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="summary-card">
      <h3>每周汇总</h3>
      <el-date-picker
        v-model="summaryDate"
        type="date"
        placeholder="选择日期"
        @change="loadWeeklySummary"
      />
      <div v-if="weeklySummary" class="summary-info">
        <p>周期: {{ weeklySummary.weekStart }} 至 {{ weeklySummary.weekEnd }}</p>
        <p>总时长: {{ weeklySummary.totalDuration }} 分钟 ({{ (weeklySummary.totalDuration / 60).toFixed(1) }} 小时)</p>
        <p>记录数: {{ weeklySummary.recordCount }}</p>
      </div>
    </el-card>

    <el-card class="list-card">
      <h3>运动记录列表</h3>
      <el-table :data="exerciseRecords" style="width: 100%">
        <el-table-column prop="exerciseType" label="运动类型" />
        <el-table-column prop="duration" label="时长(分钟)" />
        <el-table-column prop="caloriesBurned" label="热量消耗(卡路里)" />
        <el-table-column prop="recordTime" label="记录时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.recordTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="danger" size="small" @click="deleteExerciseRecord(scope.row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, HomeFilled } from '@element-plus/icons-vue'
import request from '../utils/request'

export default {
  name: 'Exercise',
  setup() {
    const router = useRouter()
    const exerciseForm = ref({
      exerciseType: '',
      duration: 30,
      caloriesBurned: 300,
      recordTime: new Date().toISOString().slice(0, 19)
    })
    const exerciseRecords = ref([])
    const summaryDate = ref(new Date())
    const weeklySummary = ref(null)
    const exerciseTypes = ref([])
    const selectedExerciseType = ref(null)
    const exerciseTypeLoading = ref(false)

    const exerciseTypeGroups = computed(() => {
      const groups = {}
      exerciseTypes.value.forEach(type => {
        if (!groups[type.category]) {
          groups[type.category] = {
            label: type.category,
            options: []
          }
        }
        groups[type.category].options.push(type)
      })
      return Object.values(groups)
    })

    const goBack = () => {
      router.back()
    }

    const goToHome = () => {
      router.push('/home')
    }

    const searchExerciseTypes = async (query) => {
      if (!query) {
        exerciseTypes.value = []
        return
      }
      exerciseTypeLoading.value = true
      try {
        const response = await request.get('/exercise-types/search', {
          params: { keyword: query }
        })
        exerciseTypes.value = response || []
      } catch (error) {
        console.error('搜索运动类型失败:', error)
      } finally {
        exerciseTypeLoading.value = false
      }
    }

    const onExerciseTypeSelect = (exerciseTypeName) => {
      if (!exerciseTypeName) {
        selectedExerciseType.value = null
        exerciseForm.value.caloriesBurned = 300
        return
      }
      const type = exerciseTypes.value.find(t => t.name === exerciseTypeName)
      if (type) {
        selectedExerciseType.value = type
        calculateCalories()
      }
    }

    const calculateCalories = () => {
      if (selectedExerciseType.value) {
        exerciseForm.value.caloriesBurned = Math.round(
          selectedExerciseType.value.caloriesPerMinute * exerciseForm.value.duration
        )
      }
    }

    const addExerciseRecord = async () => {
      if (!exerciseForm.value.exerciseType || !exerciseForm.value.duration || !exerciseForm.value.caloriesBurned) {
        ElMessage.warning('请填写完整信息')
        return
      }

      try {
        await request.post('/exercise', exerciseForm.value)
        ElMessage.success('添加成功')
        resetForm()
        loadExerciseRecords()
        loadWeeklySummary()
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '添加失败')
      }
    }

    const resetForm = () => {
      exerciseForm.value = {
        exerciseType: '',
        duration: 30,
        caloriesBurned: 300,
        recordTime: new Date().toISOString().slice(0, 19)
      }
      selectedExerciseType.value = null
      exerciseTypes.value = []
    }

    const loadExerciseRecords = async () => {
      try {
        exerciseRecords.value = await request.get('/exercise')
      } catch (error) {
        ElMessage.error('加载记录失败')
      }
    }

    const loadWeeklySummary = async () => {
      try {
        const dateStr = summaryDate.value.toISOString().split('T')[0]
        weeklySummary.value = await request.get('/exercise/weekly-summary', {
          params: { date: dateStr }
        })
      } catch (error) {
        ElMessage.error('加载汇总失败')
      }
    }

    const formatDateTime = (dateTime) => {
      return new Date(dateTime).toLocaleString('zh-CN')
    }

    const deleteExerciseRecord = async (id) => {
      try {
        await request.delete(`/exercise/${id}`)
        ElMessage.success('删除成功')
        loadExerciseRecords()
        loadWeeklySummary()
      } catch (error) {
        ElMessage.error('删除失败: ' + (error.response?.data || '未知错误'))
      }
    }

    onMounted(() => {
      loadExerciseRecords()
      loadWeeklySummary()
    })

    return {
      exerciseForm,
      exerciseRecords,
      summaryDate,
      weeklySummary,
      exerciseTypes,
      exerciseTypeGroups,
      selectedExerciseType,
      exerciseTypeLoading,
      searchExerciseTypes,
      onExerciseTypeSelect,
      calculateCalories,
      addExerciseRecord,
      deleteExerciseRecord,
      resetForm,
      loadWeeklySummary,
      formatDateTime,
      goBack,
      goToHome,
      ArrowLeft,
      HomeFilled
    }
  }
}
</script>

<style scoped>
.exercise-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 20px;
}

.page-header {
  background-color: #67c23a;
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
.summary-card,
.list-card {
  margin: 20px auto;
  max-width: 1200px;
}

.exercise-type-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.exercise-type-name {
  font-weight: 500;
}

.exercise-type-calories {
  color: #999;
  font-size: 12px;
}

.exercise-type-info {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.exercise-type-desc {
  color: #666;
  font-size: 12px;
}

.calories-tip {
  color: #999;
  font-size: 12px;
  margin-left: 10px;
}

.summary-info {
  margin-top: 15px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.summary-info p {
  margin: 8px 0;
  font-size: 16px;
}

@media (max-width: 768px) {
  .header-left h2 {
    font-size: 16px;
  }
  
  .hide-on-mobile {
    display: none;
  }
  
  .form-card,
  .summary-card,
  .list-card {
    margin: 10px;
  }
}
</style>
