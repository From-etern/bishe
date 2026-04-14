<template>
  <div class="users-page">
    <!-- 搜索和筛选 -->
    <div class="search-bar">
      <el-input
        v-model="searchForm.keyword"
        placeholder="搜索用户名或邮箱"
        clearable
        style="width: 300px"
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      
      <el-select v-model="searchForm.role" placeholder="角色筛选" clearable style="width: 150px">
        <el-option label="全部" value="" />
        <el-option label="管理员" value="ADMIN" />
        <el-option label="普通用户" value="USER" />
      </el-select>
      
      <el-select v-model="searchForm.status" placeholder="状态筛选" clearable style="width: 150px">
        <el-option label="全部" value="" />
        <el-option label="正常" value="ACTIVE" />
        <el-option label="禁用" value="DISABLED" />
      </el-select>
      
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>
        搜索
      </el-button>
      
      <el-button @click="handleReset">
        <el-icon><Refresh /></el-icon>
        重置
      </el-button>
    </div>

    <!-- 用户表格 -->
    <div class="table-container">
      <el-table :data="userList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="email" label="邮箱" width="200" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'primary'" size="small">
              {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="age" label="年龄" width="80" />
        <el-table-column prop="gender" label="性别" width="80" />
        <el-table-column label="BMI" width="100">
          <template #default="{ row }">
            {{ row.bmi ? row.bmi.toFixed(1) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="最后登录" width="180">
          <template #default="{ row }">
            {{ formatDate(row.lastLoginTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleViewDetail(row)">
              <el-icon><View /></el-icon>
              查看
            </el-button>
            <el-button 
              size="small" 
              :type="row.status === 'ACTIVE' ? 'warning' : 'success'"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
            </el-button>
            <el-button 
              size="small" 
              type="primary"
              @click="handleToggleRole(row)"
              v-if="row.id !== currentUserId"
            >
              {{ row.role === 'ADMIN' ? '设为用户' : '设为管理员' }}
            </el-button>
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

    <!-- 用户详情对话框 -->
    <el-dialog v-model="detailVisible" title="用户详情" width="600px">
      <div v-if="currentUser" class="user-detail">
        <div class="detail-row">
          <span class="label">用户ID：</span>
          <span class="value">{{ currentUser.id }}</span>
        </div>
        <div class="detail-row">
          <span class="label">用户名：</span>
          <span class="value">{{ currentUser.username }}</span>
        </div>
        <div class="detail-row">
          <span class="label">邮箱：</span>
          <span class="value">{{ currentUser.email }}</span>
        </div>
        <div class="detail-row">
          <span class="label">角色：</span>
          <el-tag :type="currentUser.role === 'ADMIN' ? 'danger' : 'primary'">
            {{ currentUser.role === 'ADMIN' ? '管理员' : '普通用户' }}
          </el-tag>
        </div>
        <div class="detail-row">
          <span class="label">状态：</span>
          <el-tag :type="getStatusType(currentUser.status)">
            {{ getStatusText(currentUser.status) }}
          </el-tag>
        </div>
        <div class="detail-row">
          <span class="label">年龄：</span>
          <span class="value">{{ currentUser.age || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="label">性别：</span>
          <span class="value">{{ currentUser.gender || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="label">身高：</span>
          <span class="value">{{ currentUser.height ? currentUser.height + ' cm' : '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="label">体重：</span>
          <span class="value">{{ currentUser.weight ? currentUser.weight + ' kg' : '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="label">BMI：</span>
          <span class="value">{{ currentUser.bmi ? currentUser.bmi.toFixed(1) : '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="label">注册时间：</span>
          <span class="value">{{ formatDate(currentUser.createdAt) }}</span>
        </div>
        <div class="detail-row">
          <span class="label">最后登录：</span>
          <span class="value">{{ formatDate(currentUser.lastLoginTime) }}</span>
        </div>
        <div class="detail-row">
          <span class="label">饮食记录：</span>
          <span class="value">
            {{ currentUser.dietRecordCount || 0 }} 条
            <el-button 
              v-if="currentUser.dietRecordCount > 0" 
              size="small" 
              type="primary" 
              @click="handleViewDietRecords(currentUser.id)"
            >
              查看
            </el-button>
          </span>
        </div>
        <div class="detail-row">
          <span class="label">运动记录：</span>
          <span class="value">
            {{ currentUser.exerciseRecordCount || 0 }} 条
            <el-button 
              v-if="currentUser.exerciseRecordCount > 0" 
              size="small" 
              type="primary" 
              @click="handleViewExerciseRecords(currentUser.id)"
            >
              查看
            </el-button>
          </span>
        </div>
        <div class="detail-row">
          <span class="label">睡眠记录：</span>
          <span class="value">
            {{ currentUser.sleepRecordCount || 0 }} 条
            <el-button 
              v-if="currentUser.sleepRecordCount > 0" 
              size="small" 
              type="primary" 
              @click="handleViewSleepRecords(currentUser.id)"
            >
              查看
            </el-button>
          </span>
        </div>
      </div>
    </el-dialog>

    <!-- 运动记录对话框 -->
    <el-dialog v-model="exerciseRecordsVisible" title="用户运动记录" width="800px">
      <div v-if="exerciseRecords.length > 0">
        <el-table :data="exerciseRecords" style="width: 100%">
          <el-table-column prop="exerciseType" label="运动类型" />
          <el-table-column prop="duration" label="时长(分钟)" />
          <el-table-column prop="caloriesBurned" label="热量消耗(卡路里)" />
          <el-table-column prop="recordTime" label="记录时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.recordTime) }}
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-else class="no-data">
        暂无运动记录
      </div>
    </el-dialog>

    <!-- 饮食记录对话框 -->
    <el-dialog v-model="dietRecordsVisible" title="用户饮食记录" width="800px">
      <div v-if="dietRecords.length > 0">
        <el-table :data="dietRecords" style="width: 100%">
          <el-table-column prop="foodName" label="食物名称" />
          <el-table-column prop="amount" label="摄入量(克)" />
          <el-table-column prop="calories" label="热量(kcal)" />
          <el-table-column prop="recordTime" label="记录时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.recordTime) }}
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-else class="no-data">
        暂无饮食记录
      </div>
    </el-dialog>

    <!-- 睡眠记录对话框 -->
    <el-dialog v-model="sleepRecordsVisible" title="用户睡眠记录" width="800px">
      <div v-if="sleepRecords.length > 0">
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
          <el-table-column prop="duration" label="睡眠时长(分钟)" />
          <el-table-column prop="qualityScore" label="睡眠质量" />
        </el-table>
      </div>
      <div v-else class="no-data">
        暂无睡眠记录
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, View } from '@element-plus/icons-vue'
import { getUserList, getUserDetail, updateUserStatus, updateUserRole, getUserExerciseRecords, getUserDietRecords, getUserSleepRecords } from '../../api/admin'

export default {
  name: 'AdminUsers',
  components: {
    Search,
    Refresh,
    View
  },
  setup() {
    const loading = ref(false)
    const userList = ref([])
    const detailVisible = ref(false)
    const currentUser = ref(null)
    const currentUserId = ref(parseInt(localStorage.getItem('userId') || '0'))
    const exerciseRecordsVisible = ref(false)
    const exerciseRecords = ref([])
    const dietRecordsVisible = ref(false)
    const dietRecords = ref([])
    const sleepRecordsVisible = ref(false)
    const sleepRecords = ref([])

    const searchForm = reactive({
      keyword: '',
      role: '',
      status: ''
    })

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const loadUsers = async () => {
      loading.value = true
      try {
        const params = {
          keyword: searchForm.keyword,
          role: searchForm.role,
          status: searchForm.status,
          page: pagination.page - 1,
          size: pagination.size
        }
        const data = await getUserList(params)
        userList.value = data.content || []
        pagination.total = data.totalElements || 0
      } catch (error) {
        ElMessage.error('加载用户列表失败')
      } finally {
        loading.value = false
      }
    }

    const handleSearch = () => {
      pagination.page = 1
      loadUsers()
    }

    const handleReset = () => {
      searchForm.keyword = ''
      searchForm.role = ''
      searchForm.status = ''
      handleSearch()
    }

    const handleViewDetail = async (row) => {
      try {
        const data = await getUserDetail(row.id)
        currentUser.value = data
        detailVisible.value = true
      } catch (error) {
        ElMessage.error('加载用户详情失败')
      }
    }

    const handleToggleStatus = async (row) => {
      const newStatus = row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
      const action = newStatus === 'DISABLED' ? '禁用' : '启用'
      
      try {
        await ElMessageBox.confirm(`确定要${action}用户 ${row.username} 吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await updateUserStatus(row.id, newStatus)
        ElMessage.success(`${action}成功`)
        loadUsers()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(`${action}失败`)
        }
      }
    }

    const handleToggleRole = async (row) => {
      const newRole = row.role === 'ADMIN' ? 'USER' : 'ADMIN'
      const action = newRole === 'ADMIN' ? '设为管理员' : '设为普通用户'
      
      try {
        await ElMessageBox.confirm(`确定要将用户 ${row.username} ${action}吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await updateUserRole(row.id, newRole)
        ElMessage.success(`${action}成功`)
        loadUsers()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(`${action}失败`)
        }
      }
    }

    const getStatusType = (status) => {
      const types = {
        'ACTIVE': 'success',
        'DISABLED': 'warning',
        'DELETED': 'danger'
      }
      return types[status] || 'info'
    }

    const getStatusText = (status) => {
      const texts = {
        'ACTIVE': '正常',
        'DISABLED': '禁用',
        'DELETED': '已删除'
      }
      return texts[status] || status
    }

    const formatDate = (dateStr) => {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    }

    const formatDateTime = (dateTime) => {
      if (!dateTime) return '-'
      const date = new Date(dateTime)
      return date.toLocaleString('zh-CN')
    }

    const handleViewExerciseRecords = async (userId) => {
      try {
        loading.value = true
        const data = await getUserExerciseRecords(userId)
        exerciseRecords.value = data
        exerciseRecordsVisible.value = true
      } catch (error) {
        ElMessage.error('加载运动记录失败')
      } finally {
        loading.value = false
      }
    }

    const handleViewDietRecords = async (userId) => {
      try {
        loading.value = true
        const data = await getUserDietRecords(userId)
        dietRecords.value = data
        dietRecordsVisible.value = true
      } catch (error) {
        ElMessage.error('加载饮食记录失败')
      } finally {
        loading.value = false
      }
    }

    const handleViewSleepRecords = async (userId) => {
      try {
        loading.value = true
        const data = await getUserSleepRecords(userId)
        sleepRecords.value = data
        sleepRecordsVisible.value = true
      } catch (error) {
        ElMessage.error('加载睡眠记录失败')
      } finally {
        loading.value = false
      }
    }

    onMounted(() => {
      loadUsers()
    })

    return {
      loading,
      userList,
      searchForm,
      pagination,
      detailVisible,
      currentUser,
      currentUserId,
      exerciseRecordsVisible,
      exerciseRecords,
      dietRecordsVisible,
      dietRecords,
      sleepRecordsVisible,
      sleepRecords,
      handleSearch,
      handleReset,
      handleViewDetail,
      handleToggleStatus,
      handleToggleRole,
      handleViewExerciseRecords,
      handleViewDietRecords,
      handleViewSleepRecords,
      getStatusType,
      getStatusText,
      formatDate,
      formatDateTime
    }
  }
}
</script>

<style scoped>
.users-page {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

.search-bar {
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

.user-detail {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.detail-row {
  display: flex;
  align-items: center;
  padding: var(--spacing-sm) 0;
  border-bottom: 1px solid var(--color-gray-100);
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-row .label {
  width: 120px;
  font-weight: var(--font-weight-semibold);
  color: var(--color-gray-700);
}

.detail-row .value {
  flex: 1;
  color: var(--color-gray-900);
}

.no-data {
  text-align: center;
  padding: 40px 0;
  color: var(--color-gray-500);
  font-size: 16px;
}
</style>
