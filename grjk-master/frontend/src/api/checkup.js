import axios from 'axios';

const API_URL = 'http://localhost:8080/api';

// 获取认证token
const getAuthHeader = () => {
  const token = localStorage.getItem('token');
  return token ? { Authorization: `Bearer ${token}` } : {};
};

export default {
  // 添加体检记录
  addCheckup(checkup) {
    return axios.post(`${API_URL}/checkups`, checkup, {
      headers: getAuthHeader()
    });
  },

  // 获取所有体检记录
  getCheckups() {
    return axios.get(`${API_URL}/checkups`, {
      headers: getAuthHeader()
    });
  },

  // 获取指定日期范围的体检记录
  getCheckupsByDateRange(startDate, endDate) {
    return axios.get(`${API_URL}/checkups/range`, {
      params: { startDate, endDate },
      headers: getAuthHeader()
    });
  },

  // 获取体检记录详情
  getCheckupById(id) {
    return axios.get(`${API_URL}/checkups/${id}`, {
      headers: getAuthHeader()
    });
  },

  // 更新体检记录
  updateCheckup(id, checkup) {
    return axios.put(`${API_URL}/checkups/${id}`, checkup, {
      headers: getAuthHeader()
    });
  },

  // 删除体检记录
  deleteCheckup(id) {
    return axios.delete(`${API_URL}/checkups/${id}`, {
      headers: getAuthHeader()
    });
  },

  // 获取最新体检记录
  getLatestCheckup() {
    return axios.get(`${API_URL}/checkups/latest`, {
      headers: getAuthHeader()
    });
  },

  // 分析体检指标
  analyzeCheckup(id) {
    return axios.get(`${API_URL}/checkups/${id}/analysis`, {
      headers: getAuthHeader()
    });
  }
};
