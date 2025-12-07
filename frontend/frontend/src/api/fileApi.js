import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30000, // 上传文件需要更长的超时时间
  withCredentials: true
})

// 请求拦截器 - 确保携带认证信息
api.interceptors.request.use(
  config => {
    // 确保携带cookies
    config.withCredentials = true
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器 - 统一处理后端返回的ApiResponse格式
api.interceptors.response.use(
  response => {
    // 后端返回格式: { success: boolean, message: string, data: T }
    const data = response.data
    // 检查数据结构是否符合预期
    if (data && typeof data === 'object' && 'success' in data) {
      if (data.success) {
        // 返回处理后的数据，保持与之前相同的结构
        return { success: true, message: data.message, data: data.data }
      } else {
        return Promise.reject(new Error(data.message || '请求失败'))
      }
    }
    // 如果不是预期格式，直接返回原始数据
    return data
  },
  error => {
    const message = error.response?.data?.message || error.message || '网络错误'
    return Promise.reject(new Error(message))
  }
)

// 文件上传相关API
export const fileApi = {
  /**
   * 上传文件
   * @param {File} file - 文件对象
   * @param {Function} onProgress - 上传进度回调
   * @returns {Promise} 返回文件URL
   */
  async uploadFile(file, onProgress) {
    const formData = new FormData()
    formData.append('file', file)

    const response = await api.post('/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      },
      onUploadProgress: (progressEvent) => {
        if (onProgress && progressEvent.total) {
          const progress = Math.round((progressEvent.loaded * 100) / progressEvent.total)
          onProgress(progress)
        }
      },
      withCredentials: true  // 确保携带认证信息
    })

    return response.data
  },

  /**
   * 上传图片
   * @param {File} image - 图片文件
   * @param {Function} onProgress - 上传进度回调
   * @returns {Promise} 返回图片URL
   */
  async uploadImage(image, onProgress) {
    const formData = new FormData()
    formData.append('image', image)

    const response = await api.post('/files/upload/image', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      },
      onUploadProgress: (progressEvent) => {
        if (onProgress && progressEvent.total) {
          const progress = Math.round((progressEvent.loaded * 100) / progressEvent.total)
          onProgress(progress)
        }
      },
      withCredentials: true  // 确保携带认证信息
    })

    return response.data
  },

  /**
   * 删除文件
   * @param {string} fileUrl - 文件URL
   */
  async deleteFile(fileUrl) {
    const response = await api.delete('/files/delete', {
      params: { url: fileUrl },
      withCredentials: true  // 确保携带认证信息
    })
    return response.data
  }
}