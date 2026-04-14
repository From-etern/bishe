<template>
  <div class="checkup-container">
    <header class="page-header">
      <div class="header-content">
        <div class="header-left">
          <el-button 
            :icon="ArrowLeft" 
            circle 
            @click="goBack"
            class="back-button"
          />
          <h2>体检记录</h2>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="goToHome" :icon="HomeFilled">
            <span class="hide-on-mobile">首页</span>
          </el-button>
        </div>
      </div>
    </header>

    <el-card class="form-card">
      <h3>添加体检记录</h3>
      <el-form :model="checkupForm" label-width="120px">
        <el-form-item label="体检日期">
          <el-date-picker v-model="checkupForm.checkupDate" type="date" placeholder="选择体检日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="体检医院">
          <el-input v-model="checkupForm.hospital" placeholder="请输入医院名称" />
        </el-form-item>
        <el-form-item label="收缩压(mmHg)">
          <el-input-number v-model="checkupForm.bloodPressureHigh" :min="60" :max="250" />
        </el-form-item>
        <el-form-item label="舒张压(mmHg)">
          <el-input-number v-model="checkupForm.bloodPressureLow" :min="40" :max="150" />
        </el-form-item>
        <el-form-item label="心率(次/分)">
          <el-input-number v-model="checkupForm.heartRate" :min="40" :max="200" />
        </el-form-item>
        <el-form-item label="血糖(mmol/L)">
          <el-input-number v-model="checkupForm.bloodSugar" :min="0" :max="30" :precision="1" />
        </el-form-item>
        <el-form-item label="总胆固醇(mmol/L)">
          <el-input-number v-model="checkupForm.cholesterol" :min="0" :max="15" :precision="2" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="checkupForm.notes" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitCheckup">添加记录</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="list-card">
      <h3>体检记录列表</h3>
      <el-table :data="checkupRecords" style="width: 100%">
        <el-table-column prop="checkupDate" label="体检日期" width="120" />
        <el-table-column prop="hospital" label="医院" width="150" />
        <el-table-column label="血压" width="120">
          <template #default="scope">{{ scope.row.bloodPressureHigh }}/{{ scope.row.bloodPressureLow }}</template>
        </el-table-column>
        <el-table-column prop="heartRate" label="心率" width="80" />
        <el-table-column prop="bloodSugar" label="血糖" width="80" />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="text" size="small" @click="deleteCheckup(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, HomeFilled } from '@element-plus/icons-vue'
import checkupApi from '../api/checkup'

export default {
  name: 'Checkup',
  setup() {
    const router = useRouter()
    const checkupForm = ref({ checkupDate: '', hospital: '', bloodPressureHigh: null, bloodPressureLow: null, heartRate: null, bloodSugar: null, cholesterol: null, notes: '' })
    const checkupRecords = ref([])

    const goBack = () => {
      router.back()
    }

    const goToHome = () => {
      router.push('/home')
    }

    const submitCheckup = async () => {
      if (!checkupForm.value.checkupDate) { ElMessage.warning('请选择体检日期'); return }
      try { await checkupApi.addCheckup(checkupForm.value); ElMessage.success('添加成功'); resetForm(); loadCheckupRecords() } catch (error) { ElMessage.error('添加失败') }
    }
    const resetForm = () => { checkupForm.value = { checkupDate: '', hospital: '', bloodPressureHigh: null, bloodPressureLow: null, heartRate: null, bloodSugar: null, cholesterol: null, notes: '' } }
    const deleteCheckup = async (id) => {
      try { await ElMessageBox.confirm('确定要删除这条体检记录吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }); await checkupApi.deleteCheckup(id); ElMessage.success('删除成功'); loadCheckupRecords() } catch (error) { if (error !== 'cancel') { ElMessage.error('删除失败') } }
    }
    const loadCheckupRecords = async () => { try { const response = await checkupApi.getCheckups(); checkupRecords.value = response.data } catch (error) { console.error('加载记录失败', error) } }
    onMounted(() => { loadCheckupRecords() })
    return { checkupForm, checkupRecords, submitCheckup, resetForm, deleteCheckup, goBack, goToHome, ArrowLeft, HomeFilled }
  }
}
</script>

<style scoped>
.checkup-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 20px;
}

.page-header {
  background-color: #9b59b6;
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
