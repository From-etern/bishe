<template>
  <div class="analytics-container">
    <header class="page-header">
      <div class="header-content">
        <div class="header-left">
          <el-button 
            :icon="ArrowLeft" 
            circle 
            @click="goBack"
            class="back-button"
          />
          <h2>数据可视化</h2>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="goToHome" :icon="HomeFilled">
            <span class="hide-on-mobile">首页</span>
          </el-button>
        </div>
      </div>
    </header>

    <div class="main-content">
      <div class="date-range-selector">
        <label>选择时间范围：</label>
        <input type="date" v-model="startDate" @change="loadAllData" />
        <span>至</span>
        <input type="date" v-model="endDate" @change="loadAllData" />
        <button @click="setLastWeek">最近7天</button>
        <button @click="setLastMonth">最近30天</button>
      </div>

      <div class="charts-grid">
        <div class="chart-card" v-if="weightStats.hasData" ref="weightCardRef">
          <h2>体重趋势</h2>
          <div ref="weightChartRef" class="chart"></div>
        </div>

        <div class="chart-card" v-if="nutritionStats.hasData" ref="nutritionCardRef">
          <h2>每日热量摄入</h2>
          <div ref="nutritionChartRef" class="chart"></div>
          <div class="stats">
            <p>总热量: {{ nutritionStats.totalCalories?.toFixed(0) }} kcal</p>
            <p>平均热量: {{ nutritionStats.avgCalories?.toFixed(0) }} kcal/天</p>
          </div>
        </div>

        <div class="chart-card" v-if="exerciseStats.hasData" ref="exerciseCardRef">
          <h2>每日运动时长</h2>
          <div ref="exerciseChartRef" class="chart"></div>
          <div class="stats">
            <p>总时长: {{ exerciseStats.totalDuration }} 分钟</p>
          </div>
        </div>

        <div class="chart-card" v-if="exerciseStats.hasData && Object.keys(exerciseStats.durationByType || {}).length > 0" ref="exerciseTypeCardRef">
          <h2>运动类型分布</h2>
          <div ref="exerciseTypeChartRef" class="chart"></div>
        </div>

        <div class="chart-card" v-if="sleepStats.hasData" ref="sleepCardRef">
          <h2>睡眠时长与质量</h2>
          <div ref="sleepChartRef" class="chart"></div>
          <div class="stats">
            <p>平均睡眠: {{ sleepStats.avgDuration?.toFixed(0) }} 分钟</p>
            <p>平均质量: {{ sleepStats.avgQuality?.toFixed(1) }} 分</p>
          </div>
        </div>

        <div class="chart-card no-data-card" v-if="!hasAnyData">
          <h2>暂无数据</h2>
          <div class="no-data-content">
            <el-empty description="暂无健康数据记录">
              <template #description>
                <p>请先添加您的健康数据</p>
              </template>
              <div class="no-data-actions">
                <el-button type="primary" @click="router.push('/diet')">添加饮食记录</el-button>
                <el-button type="success" @click="router.push('/exercise')">添加运动记录</el-button>
                <el-button type="warning" @click="router.push('/sleep')">添加睡眠记录</el-button>
              </div>
            </el-empty>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, onBeforeUnmount, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { ArrowLeft, HomeFilled } from '@element-plus/icons-vue'
import request from '../utils/request'

export default {
  name: 'Analytics',
  setup() {
    const router = useRouter()
    
    const startDate = ref('')
    const endDate = ref('')
    
    const weightChartRef = ref(null)
    const nutritionChartRef = ref(null)
    const exerciseChartRef = ref(null)
    const exerciseTypeChartRef = ref(null)
    const sleepChartRef = ref(null)
    
    const weightCardRef = ref(null)
    const nutritionCardRef = ref(null)
    const exerciseCardRef = ref(null)
    const exerciseTypeCardRef = ref(null)
    const sleepCardRef = ref(null)
    
    let weightChart = null
    let nutritionChart = null
    let exerciseChart = null
    let exerciseTypeChart = null
    let sleepChart = null
    
    const weightStats = ref({})
    const nutritionStats = ref({})
    const exerciseStats = ref({})
    const sleepStats = ref({})

    const hasAnyData = computed(() => {
      return weightStats.value.hasData || 
             nutritionStats.value.hasData || 
             exerciseStats.value.hasData || 
             sleepStats.value.hasData
    })

    const goBack = () => {
      router.back()
    }

    const goToHome = () => {
      router.push('/home')
    }

    const setLastWeek = () => {
      const end = new Date()
      const start = new Date()
      start.setDate(start.getDate() - 6)
      startDate.value = start.toISOString().split('T')[0]
      endDate.value = end.toISOString().split('T')[0]
      loadAllData()
    }

    const setLastMonth = () => {
      const end = new Date()
      const start = new Date()
      start.setDate(start.getDate() - 29)
      startDate.value = start.toISOString().split('T')[0]
      endDate.value = end.toISOString().split('T')[0]
      loadAllData()
    }

    const disposeCharts = () => {
      if (weightChart) { weightChart.dispose(); weightChart = null }
      if (nutritionChart) { nutritionChart.dispose(); nutritionChart = null }
      if (exerciseChart) { exerciseChart.dispose(); exerciseChart = null }
      if (exerciseTypeChart) { exerciseTypeChart.dispose(); exerciseTypeChart = null }
      if (sleepChart) { sleepChart.dispose(); sleepChart = null }
    }

    const initWeightChart = () => {
      if (!weightChartRef.value || weightChart) return
      weightChart = echarts.init(weightChartRef.value)
      renderWeightChart(weightStats.value)
      // 添加窗口大小变化监听，确保图表尺寸自适应
      window.addEventListener('resize', () => {
        weightChart?.resize()
      })
    }

    const initNutritionChart = () => {
      if (!nutritionChartRef.value || nutritionChart) return
      nutritionChart = echarts.init(nutritionChartRef.value)
      renderNutritionChart(nutritionStats.value)
      // 添加窗口大小变化监听，确保图表尺寸自适应
      window.addEventListener('resize', () => {
        nutritionChart?.resize()
      })
    }

    const initExerciseChart = () => {
      if (!exerciseChartRef.value || exerciseChart) return
      exerciseChart = echarts.init(exerciseChartRef.value)
      renderExerciseChart(exerciseStats.value)
      // 添加窗口大小变化监听，确保图表尺寸自适应
      window.addEventListener('resize', () => {
        exerciseChart?.resize()
      })
    }

    const initExerciseTypeChart = () => {
      if (!exerciseTypeChartRef.value || exerciseTypeChart) return
      exerciseTypeChart = echarts.init(exerciseTypeChartRef.value)
      renderExerciseTypeChart(exerciseStats.value)
      // 添加窗口大小变化监听，确保图表尺寸自适应
      window.addEventListener('resize', () => {
        exerciseTypeChart?.resize()
      })
    }

    const initSleepChart = () => {
      if (!sleepChartRef.value || sleepChart) return
      sleepChart = echarts.init(sleepChartRef.value)
      renderSleepChart(sleepStats.value)
      // 添加窗口大小变化监听，确保图表尺寸自适应
      window.addEventListener('resize', () => {
        sleepChart?.resize()
      })
    }

    const loadAllData = async () => {
      if (!startDate.value || !endDate.value) return
      
      // 先销毁旧图表
      disposeCharts()
      
      await Promise.all([
        loadWeightTrend(),
        loadNutritionSummary(),
        loadExerciseStats(),
        loadSleepQuality()
      ])
      
      // 数据加载完成后，等待DOM更新并重新初始化图表
      await nextTick()
      // 添加一个小延迟，确保DOM完全渲染
      setTimeout(async () => {
        if (weightStats.value.hasData) initWeightChart()
        if (nutritionStats.value.hasData) initNutritionChart()
        if (exerciseStats.value.hasData) {
          initExerciseChart()
          await nextTick()
          initExerciseTypeChart()
        }
        if (sleepStats.value.hasData) initSleepChart()
        
        // 初始化后强制调整所有图表尺寸
        setTimeout(() => {
          weightChart?.resize()
          nutritionChart?.resize()
          exerciseChart?.resize()
          exerciseTypeChart?.resize()
          sleepChart?.resize()
        }, 100)
      }, 100)
    }

    const loadWeightTrend = async () => {
      try {
        const data = await request.get('/analytics/weight-trend', {
          params: { startDate: startDate.value, endDate: endDate.value }
        })
        weightStats.value = data
      } catch (error) {
        console.error('加载体重趋势失败:', error)
      }
    }

    const loadNutritionSummary = async () => {
      try {
        const data = await request.get('/analytics/nutrition-summary', {
          params: { startDate: startDate.value, endDate: endDate.value }
        })
        nutritionStats.value = data
      } catch (error) {
        console.error('加载营养摄入失败:', error)
      }
    }

    const loadExerciseStats = async () => {
      try {
        const data = await request.get('/analytics/exercise-stats', {
          params: { startDate: startDate.value, endDate: endDate.value }
        })
        exerciseStats.value = data
      } catch (error) {
        console.error('加载运动统计失败:', error)
      }
    }

    const loadSleepQuality = async () => {
      try {
        const data = await request.get('/analytics/sleep-quality', {
          params: { startDate: startDate.value, endDate: endDate.value }
        })
        sleepStats.value = data
      } catch (error) {
        console.error('加载睡眠质量失败:', error)
      }
    }

    const renderWeightChart = (data) => {
      if (!weightChart || !data.hasData) return
      const minWeight = Math.min(...data.weights)
      const maxWeight = Math.max(...data.weights)
      const yMin = Math.max(0, minWeight - 2)
      const yMax = maxWeight + 2
      
      const option = {
        tooltip: { trigger: 'axis' },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          top: '15%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: data.dates,
          boundaryGap: false
        },
        yAxis: {
          type: 'value',
          name: '体重 (kg)',
          min: yMin,
          max: yMax,
          axisLine: { show: false },
          splitLine: { 
            lineStyle: { type: 'dashed' }
          }
        },
        series: [{
          data: data.weights,
          type: 'line',
          smooth: true,
          itemStyle: { color: '#5470c6' },
          symbol: 'circle',
          symbolSize: 10,
          lineStyle: { width: 3 }
        }]
      }
      weightChart.setOption(option)
    }

    const renderNutritionChart = (data) => {
      if (!nutritionChart || !data.hasData) return
      const maxCalories = Math.max(...data.calories)
      const yMax = Math.max(maxCalories * 1.2, 100)
      
      const option = {
        tooltip: { trigger: 'axis' },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          top: '15%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: data.dates
        },
        yAxis: {
          type: 'value',
          name: '热量 (kcal)',
          min: 0,
          max: yMax,
          axisLine: { show: false },
          splitLine: { 
            lineStyle: { type: 'dashed' }
          }
        },
        series: [{
          data: data.calories,
          type: 'bar',
          itemStyle: { color: '#91cc75' },
          barWidth: '60%'
        }]
      }
      nutritionChart.setOption(option)
    }

    const renderExerciseChart = (data) => {
      if (!exerciseChart || !data.hasData) return
      const maxDuration = Math.max(...data.durations)
      const yMax = Math.max(maxDuration * 1.2, 30)
      
      const option = {
        tooltip: { trigger: 'axis' },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          top: '15%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: data.dates
        },
        yAxis: {
          type: 'value',
          name: '时长 (分钟)',
          min: 0,
          max: yMax,
          axisLine: { show: false },
          splitLine: { 
            lineStyle: { type: 'dashed' }
          }
        },
        series: [{
          data: data.durations,
          type: 'bar',
          itemStyle: { color: '#fac858' },
          barWidth: '60%'
        }]
      }
      exerciseChart.setOption(option)
    }

    const renderExerciseTypeChart = (data) => {
      if (!exerciseTypeChart || !data.hasData) return
      const pieData = Object.entries(data.durationByType || {}).map(([name, value]) => ({
        name,
        value
      }))
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} 分钟 ({d}%)'
        },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: true,
            formatter: '{b}\n{c}分钟'
          },
          data: pieData
        }]
      }
      exerciseTypeChart.setOption(option)
    }

    const renderSleepChart = (data) => {
      if (!sleepChart || !data.hasData) return
      const maxDuration = Math.max(...data.durations)
      const yMax = Math.max(maxDuration * 1.2, 480)
      
      const option = {
        tooltip: { trigger: 'axis' },
        legend: {
          data: ['睡眠时长', '睡眠质量'],
          top: 10
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          top: '20%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: data.dates
        },
        yAxis: [
          {
            type: 'value',
            name: '时长 (分钟)',
            position: 'left',
            min: 0,
            max: yMax,
            axisLine: { show: false },
            splitLine: { 
              lineStyle: { type: 'dashed' }
            }
          },
          {
            type: 'value',
            name: '质量评分',
            position: 'right',
            min: 0,
            max: 5,
            interval: 1,
            axisLine: { show: false },
            splitLine: { show: false }
          }
        ],
        series: [
          {
            name: '睡眠时长',
            data: data.durations,
            type: 'bar',
            itemStyle: { color: '#73c0de' },
            barWidth: '50%'
          },
          {
            name: '睡眠质量',
            data: data.qualityScores,
            type: 'line',
            yAxisIndex: 1,
            smooth: true,
            itemStyle: { color: '#ee6666' },
            symbol: 'circle',
            symbolSize: 10,
            lineStyle: { width: 3 }
          }
        ]
      }
      sleepChart.setOption(option)
    }

    // 监听数据变化，在 DOM 更新后初始化图表
    watch(() => weightStats.value.hasData, async (hasData) => {
      if (hasData) {
        await nextTick()
        initWeightChart()
      }
    })

    watch(() => nutritionStats.value.hasData, async (hasData) => {
      if (hasData) {
        await nextTick()
        initNutritionChart()
      }
    })

    watch(() => exerciseStats.value.hasData, async (hasData) => {
      if (hasData) {
        await nextTick()
        initExerciseChart()
        await nextTick()
        initExerciseTypeChart()
      }
    })

    watch(() => sleepStats.value.hasData, async (hasData) => {
      if (hasData) {
        await nextTick()
        initSleepChart()
      }
    })

    onMounted(() => {
      setLastWeek()
    })

    onBeforeUnmount(() => {
      disposeCharts()
    })

    return {
      router,
      startDate,
      endDate,
      weightChartRef,
      nutritionChartRef,
      exerciseChartRef,
      exerciseTypeChartRef,
      sleepChartRef,
      weightCardRef,
      nutritionCardRef,
      exerciseCardRef,
      exerciseTypeCardRef,
      sleepCardRef,
      weightStats,
      nutritionStats,
      exerciseStats,
      sleepStats,
      hasAnyData,
      goBack,
      goToHome,
      setLastWeek,
      setLastMonth,
      loadAllData,
      ArrowLeft,
      HomeFilled
    }
  }
}
</script>

<style scoped>
.analytics-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.page-header {
  background-color: #909399;
  color: white;
  padding: 12px 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-content {
  max-width: 1400px;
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
  max-width: 1400px;
  margin: 0 auto;
}

.date-range-selector {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-bottom: 30px;
  padding: 15px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.date-range-selector label {
  font-weight: bold;
}

.date-range-selector input[type="date"] {
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.date-range-selector button {
  padding: 8px 16px;
  background: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.date-range-selector button:hover {
  background: #66b1ff;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(500px, 1fr));
  gap: 20px;
}

.chart-card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.chart-card h2 {
  margin-top: 0;
  margin-bottom: 15px;
  font-size: 18px;
  color: #333;
}

.chart {
  width: 100%;
  height: 300px;
}

.stats {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #eee;
  display: flex;
  gap: 20px;
}

.stats p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.no-data-card {
  grid-column: 1 / -1;
}

.no-data-content {
  padding: 40px 20px;
  text-align: center;
}

.no-data-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
  margin-top: 20px;
  flex-wrap: wrap;
}

@media (max-width: 768px) {
  .header-left h2 {
    font-size: 16px;
  }
  
  .hide-on-mobile {
    display: none;
  }
  
  .charts-grid {
    grid-template-columns: 1fr;
  }
  
  .date-range-selector {
    flex-wrap: wrap;
  }
  
  .no-data-actions {
    flex-direction: column;
    align-items: center;
  }
  
  .main-content {
    padding: 10px;
  }
}
</style>
