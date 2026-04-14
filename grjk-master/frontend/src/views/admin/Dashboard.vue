<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon" style="background: #E3F2FD;">
          <el-icon :size="32" color="#0066CC"><User /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.totalUsers || 0 }}</div>
          <div class="stat-label">总用户数</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: #E8F5E9;">
          <el-icon :size="32" color="#10B981"><UserFilled /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.activeUsersToday || 0 }}</div>
          <div class="stat-label">活跃用户</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: #FFF3E0;">
          <el-icon :size="32" color="#F59E0B"><Document /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.totalRecords || 0 }}</div>
          <div class="stat-label">总记录数</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: #FCE4EC;">
          <el-icon :size="32" color="#EF4444"><TrendCharts /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.newRecordsToday || 0 }}</div>
          <div class="stat-label">今日新增</div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-grid">
      <div class="chart-card">
        <div class="card-header">
          <h3>用户增长趋势</h3>
          <el-button size="small" @click="loadUserTrend">刷新</el-button>
        </div>
        <div ref="userChartRef" class="chart"></div>
      </div>

      <div class="chart-card">
        <div class="card-header">
          <h3>记录统计趋势</h3>
          <el-button size="small" @click="loadRecordTrend">刷新</el-button>
        </div>
        <div ref="recordChartRef" class="chart"></div>
      </div>
    </div>

    <!-- 快捷操作 -->
    <div class="quick-actions">
      <h3>快捷操作</h3>
      <div class="action-buttons">
        <el-button type="primary" @click="$router.push('/admin/users')">
          <el-icon><User /></el-icon>
          用户管理
        </el-button>
        <el-button type="success" @click="handleUpdateStats">
          <el-icon><Refresh /></el-icon>
          更新统计
        </el-button>
        <el-button type="info" @click="$router.push('/admin/logs')">
          <el-icon><Document /></el-icon>
          查看日志
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { User, UserFilled, Document, TrendCharts, Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getStatsOverview, getUserTrend, getRecordTrend, updateStats } from '../../api/admin'

export default {
  name: 'AdminDashboard',
  components: {
    User,
    UserFilled,
    Document,
    TrendCharts,
    Refresh
  },
  setup() {
    const stats = ref({})
    const userChartRef = ref(null)
    const recordChartRef = ref(null)
    let userChart = null
    let recordChart = null

    const loadStats = async () => {
      try {
        const data = await getStatsOverview()
        console.log('统计数据:', data) // 调试日志
        stats.value = data
      } catch (error) {
        console.error('加载统计数据失败:', error)
        ElMessage.error('加载统计数据失败')
      }
    }

    const loadUserTrend = async () => {
      try {
        const data = await getUserTrend({ days: 30 })
        
        console.log('用户趋势数据:', data) // 调试日志
        
        if (!userChart) {
          userChart = echarts.init(userChartRef.value)
        }

        const option = {
          tooltip: {
            trigger: 'axis'
          },
          xAxis: {
            type: 'category',
            data: data.dates || []
          },
          yAxis: {
            type: 'value',
            name: '用户数'
          },
          series: [{
            name: '新增用户',
            data: data.newUsers || data.counts || [],
            type: 'line',
            smooth: true,
            itemStyle: { color: '#0ea5e9' },
            areaStyle: {
              color: {
                type: 'linear',
                x: 0,
                y: 0,
                x2: 0,
                y2: 1,
                colorStops: [
                  { offset: 0, color: 'rgba(14, 165, 233, 0.3)' },
                  { offset: 1, color: 'rgba(14, 165, 233, 0.05)' }
                ]
              }
            }
          }]
        }

        userChart.setOption(option)
      } catch (error) {
        console.error('加载用户趋势失败:', error)
        ElMessage.error('加载用户趋势失败')
      }
    }

    const loadRecordTrend = async () => {
      try {
        const data = await getRecordTrend({ days: 30 })
        
        console.log('记录趋势数据:', data) // 调试日志
        
        if (!recordChart) {
          recordChart = echarts.init(recordChartRef.value)
        }

        const option = {
          tooltip: {
            trigger: 'axis'
          },
          legend: {
            data: ['饮食记录', '运动记录', '睡眠记录']
          },
          xAxis: {
            type: 'category',
            data: data.dates || []
          },
          yAxis: {
            type: 'value',
            name: '记录数'
          },
          series: [
            {
              name: '饮食记录',
              data: data.dietCounts || [],
              type: 'line',
              smooth: true,
              itemStyle: { color: '#10B981' }
            },
            {
              name: '运动记录',
              data: data.exerciseCounts || [],
              type: 'line',
              smooth: true,
              itemStyle: { color: '#F59E0B' }
            },
            {
              name: '睡眠记录',
              data: data.sleepCounts || [],
              type: 'line',
              smooth: true,
              itemStyle: { color: '#0ea5e9' }
            }
          ]
        }

        recordChart.setOption(option)
      } catch (error) {
        console.error('加载记录趋势失败:', error)
        ElMessage.error('加载记录趋势失败')
      }
    }

    const handleUpdateStats = async () => {
      try {
        await updateStats()
        ElMessage.success('统计数据已更新')
        await loadStats()
      } catch (error) {
        ElMessage.error('更新统计失败')
      }
    }

    const handleResize = () => {
      userChart?.resize()
      recordChart?.resize()
    }

    onMounted(async () => {
      await loadStats()
      await loadUserTrend()
      await loadRecordTrend()
      window.addEventListener('resize', handleResize)
    })

    onBeforeUnmount(() => {
      userChart?.dispose()
      recordChart?.dispose()
      window.removeEventListener('resize', handleResize)
    })

    return {
      stats,
      userChartRef,
      recordChartRef,
      loadUserTrend,
      loadRecordTrend,
      handleUpdateStats
    }
  }
}
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xl);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: var(--spacing-lg);
}

.stat-card {
  background: var(--color-white);
  border-radius: var(--radius-lg);
  padding: var(--spacing-xl);
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-base);
}

.stat-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: var(--font-size-3xl);
  font-weight: var(--font-weight-bold);
  color: var(--color-gray-900);
  line-height: 1;
  margin-bottom: var(--spacing-sm);
}

.stat-label {
  font-size: var(--font-size-sm);
  color: var(--color-gray-600);
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: var(--spacing-lg);
}

.chart-card {
  background: var(--color-white);
  border-radius: var(--radius-lg);
  padding: var(--spacing-xl);
  box-shadow: var(--shadow-sm);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
}

.card-header h3 {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--color-gray-900);
  margin: 0;
}

.chart {
  width: 100%;
  height: 300px;
}

.quick-actions {
  background: var(--color-white);
  border-radius: var(--radius-lg);
  padding: var(--spacing-xl);
  box-shadow: var(--shadow-sm);
}

.quick-actions h3 {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--color-gray-900);
  margin: 0 0 var(--spacing-lg) 0;
}

.action-buttons {
  display: flex;
  gap: var(--spacing-md);
  flex-wrap: wrap;
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .charts-grid {
    grid-template-columns: 1fr;
  }
}
</style>
