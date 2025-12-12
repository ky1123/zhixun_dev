import axios from 'axios'

// 创建axios实例
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: parseInt(import.meta.env.VITE_API_TIMEOUT) || 10000,
  headers: {
    'Content-Type': 'application/json'
  },
  withCredentials: true // 允许携带cookie
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    // 可以在这里添加认证token等
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    // 直接返回数据部分
    return response.data
  },
  error => {
    // 统一错误处理
    if (error.response) {
      // 服务器返回错误状态码
      const { status, data } = error.response
      switch (status) {
        case 400:
          return Promise.reject(new Error(data.message || '请求参数错误'))
        case 401:
          // 清除本地存储的管理员信息
          localStorage.removeItem('currentAdmin')
          return Promise.reject(new Error(data.message || '未授权，请重新登录'))
        case 403:
          return Promise.reject(new Error(data.message || '拒绝访问'))
        case 404:
          return Promise.reject(new Error(data.message || '请求资源不存在'))
        case 500:
          return Promise.reject(new Error(data.message || '服务器内部错误'))
        default:
          return Promise.reject(new Error(data.message || `未知错误(${status})`))
      }
    } else if (error.request) {
      // 网络错误
      return Promise.reject(new Error('网络错误，请检查网络连接'))
    } else {
      // 其他错误
      return Promise.reject(new Error(error.message || '未知错误'))
    }
  }
)

// 管理员相关API
export default {
  // 管理员登录
  login(credentials) {
    return api.post('/admin/login', credentials)
  },
  
  // 管理员登出
  logout() {
    return api.post('/admin/logout')
  },
  
  // 检查登录状态
  checkLogin() {
    return api.get('/admin/check-login')
  },
  
  // 获取系统统计信息
  getStats() {
    return api.get('/admin/stats')
  },
  
  // 获取用户列表（支持搜索）
  getUsers(keyword = '') {
    return api.get('/admin/users', {
      params: { keyword }
    })
  },
  
  // 创建用户
  createUser(userData) {
    return api.post('/admin/users', userData)
  },
  
  // 更新用户
  updateUser(userId, userData) {
    return api.put(`/admin/users/${userId}`, userData)
  },
  
  // 删除用户
  deleteUser(userId) {
    return api.delete(`/admin/users/${userId}`)
  },
  
  // 获取物品列表（支持搜索）
  getItems(keyword = '') {
    return api.get('/admin/items', {
      params: { keyword }
    })
  },
  
  // 创建物品
  createItem(itemData) {
    return api.post('/admin/items', itemData)
  },
  
  // 更新物品
  updateItem(itemId, itemData) {
    return api.put(`/admin/items/${itemId}`, itemData)
  },
  
  // 删除物品
  deleteItem(itemId) {
    return api.delete(`/admin/items/${itemId}`)
  },
  
  // 获取失物记录列表（支持搜索）
  getLostRecords(keyword = '') {
    return api.get('/admin/lost-records', {
      params: { keyword }
    })
  },
  
  // 创建失物记录
  createLostRecord(recordData) {
    return api.post('/admin/lost-records', recordData)
  },
  
  // 更新失物记录
  updateLostRecord(recordId, recordData) {
    return api.put(`/admin/lost-records/${recordId}`, recordData)
  },
  
  // 删除失物记录
  deleteLostRecord(recordId) {
    return api.delete(`/admin/lost-records/${recordId}`)
  },
  
  // 获取匹配记录列表（支持状态筛选）
  getMatches(status = '') {
    return api.get('/admin/matches', {
      params: { status }
    })
  },
  
  // 删除匹配记录
  deleteMatch(matchId) {
    return api.delete(`/admin/matches/${matchId}`)
  },
  
  // 获取管理员列表（终极管理员专用）
  getAdmins() {
    return api.get('/ultimateAdmin/admins')
  },
  
  // 创建管理员（终极管理员专用）
  createAdmin(adminData) {
    return api.post('/ultimateAdmin/admins', adminData)
  },
  
  // 删除管理员（终极管理员专用）
  deleteAdmin(adminId) {
    return api.delete(`/ultimateAdmin/admins/${adminId}`)
  }
}
