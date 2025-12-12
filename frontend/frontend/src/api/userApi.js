import axios from 'axios'

// 创建axios实例
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: parseInt(import.meta.env.VITE_API_TIMEOUT) || 10000,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json'
  }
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
          // 清除本地存储的用户信息
          localStorage.removeItem('currentUser')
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

// 用户相关API
export default {
  // 用户登录
  login(credentials) {
    return api.post('/user/login', credentials)
  },
  
  // 用户注册
  register(userData) {
    return api.post('/user/register', userData)
  },
  
  // 获取用户信息
  getUserInfo(userId) {
    return api.get(`/user/${userId}`)
  },
  
  // 更新用户信息
  updateUserInfo(userId, userData) {
    return api.put(`/user/${userId}`, userData)
  },
  
  // 获取所有用户（分页）
  getUsers(page = 0, size = 10) {
    return api.get('/user/list', {
      params: { page, size }
    })
  },
  
  // 删除用户
  deleteUser(userId) {
    return api.delete(`/user/${userId}`)
  }
}
