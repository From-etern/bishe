<template>
  <PageLayout title="个人信息">
    <el-card v-loading="pageLoading">
      <template #header>
        <div class="card-header">
          <span>基本信息</span>
        </div>
      </template>
      
      <el-form 
        ref="profileFormRef"
        :model="profileForm" 
        :rules="rules"
        label-width="100px"
        class="profile-form"
      >
        <el-form-item label="用户名">
          <el-input v-model="profileForm.username" disabled />
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input 
            v-model="profileForm.email" 
            placeholder="请输入邮箱"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="年龄" prop="age">
          <el-input-number 
            v-model="profileForm.age" 
            :min="1" 
            :max="150"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="profileForm.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="身高(cm)" prop="height">
          <el-input-number 
            v-model="profileForm.height" 
            :min="50" 
            :max="250"
            :precision="1"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="体重(kg)" prop="weight">
          <el-input-number 
            v-model="profileForm.weight" 
            :min="20" 
            :max="300"
            :precision="1"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="BMI" v-if="profileForm.bmi">
          <el-tag :type="getBMIType(profileForm.bmi)" size="large">
            {{ profileForm.bmi.toFixed(2) }} - {{ getBMIStatus(profileForm.bmi) }}
          </el-tag>
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            @click="submitForm"
            :loading="loading"
          >
            {{ loading ? '保存中...' : '保存信息' }}
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </PageLayout>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import PageLayout from '../components/PageLayout.vue'
import request from '../utils/request'

export default {
  name: 'Profile',
  components: {
    PageLayout
  },
  setup() {
    const profileFormRef = ref(null)
    const loading = ref(false)
    const pageLoading = ref(false)
    const originalProfile = ref({})
    
    const profileForm = reactive({
      username: '',
      email: '',
      age: null,
      gender: '',
      height: null,
      weight: null,
      bmi: null
    })
    
    const rules = {
      email: [
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
      ],
      age: [
        { required: true, message: '请输入年龄', trigger: 'blur' },
        { type: 'number', min: 1, max: 150, message: '年龄必须在1-150之间', trigger: 'blur' }
      ],
      gender: [
        { required: true, message: '请选择性别', trigger: 'change' }
      ],
      height: [
        { required: true, message: '请输入身高', trigger: 'blur' },
        { type: 'number', min: 50, max: 250, message: '身高必须在50-250cm之间', trigger: 'blur' }
      ],
      weight: [
        { required: true, message: '请输入体重', trigger: 'blur' },
        { type: 'number', min: 20, max: 300, message: '体重必须在20-300kg之间', trigger: 'blur' }
      ]
    }
    
    const loadProfile = async () => {
      pageLoading.value = true
      try {
        const response = await request.get('/users/profile')
        Object.assign(profileForm, response)
        originalProfile.value = { ...response }
      } catch (error) {
        // Error handled by interceptor
      } finally {
        pageLoading.value = false
      }
    }
    
    const submitForm = async () => {
      if (!profileFormRef.value) return
      
      try {
        await profileFormRef.value.validate()
        loading.value = true
        
        const response = await request.put('/users/profile', {
          email: profileForm.email,
          age: profileForm.age,
          gender: profileForm.gender,
          height: profileForm.height,
          weight: profileForm.weight
        })
        
        Object.assign(profileForm, response)
        originalProfile.value = { ...response }
        ElMessage.success('个人信息更新成功')
      } catch (error) {
        if (error.errors) {
          // Form validation error
          return
        }
        // API error handled by interceptor
      } finally {
        loading.value = false
      }
    }
    
    const resetForm = () => {
      Object.assign(profileForm, originalProfile.value)
      profileFormRef.value?.clearValidate()
    }
    
    const getBMIType = (bmi) => {
      if (bmi < 18.5) return 'info'
      if (bmi < 24) return 'success'
      if (bmi < 28) return 'warning'
      return 'danger'
    }
    
    const getBMIStatus = (bmi) => {
      if (bmi < 18.5) return '偏瘦'
      if (bmi < 24) return '正常'
      if (bmi < 28) return '偏胖'
      return '肥胖'
    }
    
    onMounted(() => {
      loadProfile()
    })
    
    return {
      profileFormRef,
      profileForm,
      rules,
      loading,
      pageLoading,
      submitForm,
      resetForm,
      getBMIType,
      getBMIStatus
    }
  }
}
</script>

<style scoped>
.card-header {
  font-size: 18px;
  font-weight: 500;
}

.profile-form {
  max-width: 600px;
}

.el-form-item {
  margin-bottom: 22px;
}

/* Mobile responsive */
@media (max-width: 768px) {
  .profile-form {
    max-width: 100%;
  }
  
  :deep(.el-form-item__label) {
    width: 80px !important;
  }
}
</style>
