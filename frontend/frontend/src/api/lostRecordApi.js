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

// 丢失记录相关API
export default {
  // 获取丢失记录列表
  getLostRecords() {
    return api.get('/lost-record/recent')
  },
  
  // 创建丢失记录
  createLostRecord(recordData) {
    return api.post('/lost-record', recordData)
  },
  
  // 获取丢失记录详情
  getLostRecordById(id) {
    return api.get(`/lost-record/${id}`)
  },
  
  // 更新丢失记录
  updateLostRecord(id, recordData) {
    return api.put(`/lost-record/${id}`, recordData)
  },
  
  // 删除丢失记录
  deleteLostRecord(id) {
    return api.delete(`/lost-record/${id}`)
  }
}
