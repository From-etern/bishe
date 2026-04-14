import request from '../utils/request'

// ==================== 用户管理 ====================

/**
 * 获取用户列表
 * @param {Object} params - 查询参数
 * @param {string} params.keyword - 搜索关键词
 * @param {string} params.role - 角色筛选
 * @param {string} params.status - 状态筛选
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页数量
 */
export const getUserList = (params) => {
  return request.get('/admin/users', { params })
}

/**
 * 获取用户详情
 * @param {number} id - 用户ID
 */
export const getUserDetail = (id) => {
  return request.get(`/admin/users/${id}`)
}

/**
 * 更新用户状态
 * @param {number} id - 用户ID
 * @param {string} status - 状态（ACTIVE/DISABLED/DELETED）
 */
export const updateUserStatus = (id, status) => {
  return request.put(`/admin/users/${id}/status`, { status })
}

/**
 * 更新用户角色
 * @param {number} id - 用户ID
 * @param {string} role - 角色（ADMIN/USER）
 */
export const updateUserRole = (id, role) => {
  return request.put(`/admin/users/${id}/role`, { role })
}

/**
 * 获取用户运动记录
 * @param {number} id - 用户ID
 */
export const getUserExerciseRecords = (id) => {
  return request.get(`/admin/users/${id}/exercise-records`)
}

/**
 * 获取用户饮食记录
 * @param {number} id - 用户ID
 */
export const getUserDietRecords = (id) => {
  return request.get(`/admin/users/${id}/diet-records`)
}

/**
 * 获取用户睡眠记录
 * @param {number} id - 用户ID
 */
export const getUserSleepRecords = (id) => {
  return request.get(`/admin/users/${id}/sleep-records`)
}

// ==================== 统计数据 ====================

/**
 * 获取系统概览统计
 */
export const getStatsOverview = () => {
  return request.get('/admin/stats/overview')
}

/**
 * 获取用户增长趋势
 * @param {Object} params - 查询参数
 * @param {number} params.days - 天数
 */
export const getUserTrend = (params) => {
  return request.get('/admin/stats/users/trend', { params })
}

/**
 * 获取记录统计趋势
 * @param {Object} params - 查询参数
 * @param {number} params.days - 天数
 */
export const getRecordTrend = (params) => {
  return request.get('/admin/stats/records/trend', { params })
}

/**
 * 手动更新统计数据
 */
export const updateStats = () => {
  return request.post('/admin/stats/update')
}

// ==================== 操作日志 ====================

/**
 * 获取操作日志列表
 * @param {Object} params - 查询参数
 * @param {string} params.adminName - 管理员名称
 * @param {string} params.action - 操作类型
 * @param {string} params.startDate - 开始日期
 * @param {string} params.endDate - 结束日期
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页数量
 */
export const getLogList = (params) => {
  return request.get('/admin/logs', { params })
}
