<template>
  <div class="diet-container">
    <header class="page-header">
      <div class="header-content">
        <div class="header-left">
          <el-button 
            :icon="ArrowLeft" 
            circle 
            @click="goBack"
            class="back-button"
          />
          <h2>饮食记录</h2>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="goToHome" :icon="HomeFilled">
            <span class="hide-on-mobile">首页</span>
          </el-button>
        </div>
      </div>
    </header>

    <el-card class="form-card">
      <h3>添加饮食记录</h3>
      <el-form :model="dietForm" label-width="100px">
        <el-form-item label="食物名称">
          <el-select
            v-model="dietForm.foodName"
            filterable
            remote
            :remote-method="searchFoods"
            :loading="foodLoading"
            placeholder="搜索或选择食物"
            @change="onFoodSelect"
            clearable
            style="width: 100%"
          >
            <el-option-group
              v-for="group in foodGroups"
              :key="group.label"
              :label="group.label"
            >
              <el-option
                v-for="food in group.options"
                :key="food.id"
                :label="food.name"
                :value="food.name"
              >
                <div class="food-option">
                  <span class="food-name">{{ food.name }}</span>
                  <span class="food-calories">{{ food.caloriesPer100g }} kcal/100g</span>
                </div>
              </el-option>
            </el-option-group>
          </el-select>
          <div v-if="selectedFood" class="food-info">
            <el-tag type="info" size="small">{{ selectedFood.category }}</el-tag>
            <span class="food-desc">{{ selectedFood.description || '暂无描述' }}</span>
          </div>
        </el-form-item>
        
        <el-form-item label="摄入量(克)">
          <el-input-number 
            v-model="dietForm.amount" 
            :min="1" 
            :max="10000"
            @change="calculateCalories"
          />
        </el-form-item>
        
        <el-form-item label="热量(kcal)">
          <el-input-number 
            v-model="dietForm.calories" 
            :min="0" 
            :precision="1"
            :disabled="!!selectedFood"
          />
          <span v-if="selectedFood" class="calories-tip">
            (自动计算: {{ selectedFood.caloriesPer100g }} kcal/100g × {{ dietForm.amount }}g)
          </span>
        </el-form-item>
        
        <el-form-item label="记录时间">
          <el-date-picker
            v-model="dietForm.recordTime"
            type="datetime"
            placeholder="选择日期时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="addDietRecord">添加记录</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="summary-card">
      <h3>每日汇总</h3>
      <el-date-picker
        v-model="summaryDate"
        type="date"
        placeholder="选择日期"
        @change="loadDailySummary"
      />
      <div v-if="dailySummary" class="summary-info">
        <p>日期: {{ dailySummary.date }}</p>
        <p>总热量: {{ dailySummary.totalCalories.toFixed(1) }} kcal</p>
        <p>记录数: {{ dailySummary.recordCount }}</p>
      </div>
    </el-card>

    <el-card class="list-card">
      <h3>饮食记录列表</h3>
      <el-table :data="dietRecords" style="width: 100%">
        <el-table-column prop="foodName" label="食物名称" />
        <el-table-column prop="amount" label="摄入量(克)" />
        <el-table-column prop="calories" label="热量(kcal)" />
        <el-table-column prop="recordTime" label="记录时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.recordTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="danger" size="small" @click="deleteDietRecord(scope.row.id)">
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
  name: 'Diet',
  setup() {
    const router = useRouter()
    const dietForm = ref({
      foodName: '',
      amount: 100,
      calories: 0,
      recordTime: new Date().toISOString().slice(0, 19)
    })
    const dietRecords = ref([])
    const summaryDate = ref(new Date())
    const dailySummary = ref(null)
    const foods = ref([])
    const selectedFood = ref(null)
    const foodLoading = ref(false)

    const foodGroups = computed(() => {
      const groups = {}
      foods.value.forEach(food => {
        if (!groups[food.category]) {
          groups[food.category] = {
            label: food.category,
            options: []
          }
        }
        groups[food.category].options.push(food)
      })
      return Object.values(groups)
    })

    const goBack = () => {
      router.back()
    }

    const goToHome = () => {
      router.push('/home')
    }

    const searchFoods = async (query) => {
      if (!query) {
        foods.value = []
        return
      }
      foodLoading.value = true
      try {
        const response = await request.get('/foods/search', {
          params: { keyword: query }
        })
        foods.value = response || []
      } catch (error) {
        console.error('搜索食物失败:', error)
      } finally {
        foodLoading.value = false
      }
    }

    const onFoodSelect = (foodName) => {
      if (!foodName) {
        selectedFood.value = null
        dietForm.value.calories = 0
        return
      }
      const food = foods.value.find(f => f.name === foodName)
      if (food) {
        selectedFood.value = food
        calculateCalories()
      }
    }

    const calculateCalories = () => {
      if (selectedFood.value) {
        dietForm.value.calories = Math.round(
          selectedFood.value.caloriesPer100g * dietForm.value.amount / 100
        )
      }
    }

    const addDietRecord = async () => {
      if (!dietForm.value.foodName || !dietForm.value.amount || dietForm.value.calories === null) {
        ElMessage.warning('请填写完整信息')
        return
      }

      try {
        await request.post('/diet', dietForm.value)
        ElMessage.success('添加成功')
        resetForm()
        loadDietRecords()
        loadDailySummary()
      } catch (error) {
        ElMessage.error('添加失败')
      }
    }

    const resetForm = () => {
      dietForm.value = {
        foodName: '',
        amount: 100,
        calories: 0,
        recordTime: new Date().toISOString().slice(0, 19)
      }
      selectedFood.value = null
      foods.value = []
    }

    const loadDietRecords = async () => {
      try {
        dietRecords.value = await request.get('/diet')
      } catch (error) {
        ElMessage.error('加载记录失败')
      }
    }

    const loadDailySummary = async () => {
      try {
        const dateStr = summaryDate.value.toISOString().split('T')[0]
        dailySummary.value = await request.get('/diet/daily-summary', {
          params: { date: dateStr }
        })
      } catch (error) {
        ElMessage.error('加载汇总失败')
      }
    }

    const formatDateTime = (dateTime) => {
      return new Date(dateTime).toLocaleString('zh-CN')
    }

    const deleteDietRecord = async (id) => {
      try {
        await request.delete(`/diet/${id}`)
        ElMessage.success('删除成功')
        loadDietRecords()
        loadDailySummary()
      } catch (error) {
        ElMessage.error('删除失败: ' + (error.response?.data || '未知错误'))
      }
    }

    onMounted(() => {
      loadDietRecords()
      loadDailySummary()
    })

    return {
      dietForm,
      dietRecords,
      summaryDate,
      dailySummary,
      foods,
      foodGroups,
      selectedFood,
      foodLoading,
      searchFoods,
      onFoodSelect,
      calculateCalories,
      addDietRecord,
      deleteDietRecord,
      resetForm,
      loadDailySummary,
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
.diet-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 20px;
}

.page-header {
  background-color: #409eff;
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

.food-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.food-name {
  font-weight: 500;
}

.food-calories {
  color: #999;
  font-size: 12px;
}

.food-info {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.food-desc {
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
