<template>
  <div class="logs-page">
    <!-- 筛选条件 -->
    <div class="filter-bar">
      <el-input
        v-model="filterForm.adminName"
        placeholder="管理员名称"
        clearable
        style="width: 200px"
      >
        <template #prefix>
          <el-icon><User /></el-icon>
        </template>
      </el-input>
      
      <el-input
        v-model="filterForm.action"
        placeholder="操作类型"
        clearable
        style="width: 200px"
      >
        <template #prefix>
          <el-icon><Operation /></el-icon>
        </template>
      </el-input>
      
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        style="width: 300px"
      />
      
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>
        搜索
      </el-button>
      
      <el-button @click="handleReset">
        <el-icon><Refresh /></el-icon>
        重置
      </el-button>
    </div>

    <!-- 日志表格 -->
    <div class="table-container">
      <el-table :data="logList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="adminName" label="管理员" width="120" />
        <el-table-column prop="action" label="操作" width="200">
          <template #default="{ row }">
            <el-tag size="small">{{ row.action }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="目标" width="150">
          <template #default="{ row }">
            <span v-if="row.targetType">
              {{ row.targetType }}
              <span v-if="row.targetId">(ID: {{ row.targetId }})</span>
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="ipAddress" label="IP地址" width="150" />
        <el-table-column prop="userAgent" label="User-Agent" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSearch"
          @current-change="handleSearch"
        />
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Operation, Search, Refresh } from '@element-plus/icons-vue'
import { getLogList } from '../../api/admin'

export default {
  name: 'AdminLogs',
  components: {
    User,
    Operation,
    Search,
    Refresh
  },
  setup() {
    const loading = ref(false)
    const logList = ref([])
    const dateRange = ref([])

    const filterForm = reactive({
      adminName: '',
      action: ''
    })

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const loadLogs = async () => {
      loading.value = true
      try {
        const params = {
          page: pagination.page - 1,
          size: pagination.size
        }

        // 添加管理员名称搜索
        if (filterForm.adminName && filterForm.adminName.trim()) {
          params.adminName = filterForm.adminName.trim()
        }

        // 添加操作类型搜索
        if (filterForm.action && filterForm.action.trim()) {
          params.action = filterForm.action.trim()
        }

        // 添加日期范围搜索（转换为ISO格式）
        if (dateRange.value && dateRange.value.length === 2) {
          const startDate = new Date(dateRange.value[0])
          const endDate = new Date(dateRange.value[1])
          
          // 设置开始时间为当天00:00:00
          startDate.setHours(0, 0, 0, 0)
          // 设置结束时间为当天23:59:59
          endDate.setHours(23, 59, 59, 999)
          
          params.startTime = startDate.toISOString()
          params.endTime = endDate.toISOString()
        }

        const data = await getLogList(params)
        logList.value = data.content || []
        pagination.total = data.totalElements || 0
      } catch (error) {
        console.error('加载日志失败:', error)
        ElMessage.error('加载日志列表失败')
      } finally {
        loading.value = false
      }
    }

    const handleSearch = () => {
      pagination.page = 1
      loadLogs()
    }

    const handleReset = () => {
      filterForm.adminName = ''
      filterForm.action = ''
      dateRange.value = []
      handleSearch()
    }

    const formatDate = (dateStr) => {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    }

    onMounted(() => {
      loadLogs()
    })

    return {
      loading,
      logList,
      filterForm,
      dateRange,
      pagination,
      handleSearch,
      handleReset,
      formatDate
    }
  }
}
</script>

<style scoped>
.logs-page {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

.filter-bar {
  background: var(--color-white);
  padding: var(--spacing-lg);
  border-radius: var(--radius-lg);
  display: flex;
  gap: var(--spacing-md);
  flex-wrap: wrap;
  box-shadow: var(--shadow-sm);
}

.table-container {
  background: var(--color-white);
  padding: var(--spacing-lg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
}

.pagination {
  margin-top: var(--spacing-lg);
  display: flex;
  justify-content: flex-end;
}
</style>
