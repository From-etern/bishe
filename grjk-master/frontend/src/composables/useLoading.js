import { ref } from 'vue'
import { ElMessage } from 'element-plus'

export function useLoading() {
  const loading = ref(false)
  
  const withLoading = async (fn, errorMessage = '操作失败') => {
    loading.value = true
    try {
      return await fn()
    } catch (error) {
      if (!error.errors) {
        // Only show error if not a validation error
        ElMessage.error(errorMessage)
      }
      throw error
    } finally {
      loading.value = false
    }
  }
  
  return {
    loading,
    withLoading
  }
}

export function usePageLoading() {
  const pageLoading = ref(false)
  
  const loadData = async (fn, errorMessage = '加载数据失败') => {
    pageLoading.value = true
    try {
      return await fn()
    } catch (error) {
      ElMessage.error(errorMessage)
      throw error
    } finally {
      pageLoading.value = false
    }
  }
  
  return {
    pageLoading,
    loadData
  }
}
