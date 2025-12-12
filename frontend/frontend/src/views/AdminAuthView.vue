<template>
  <div class="auth-container">
    <div class="auth-card">
      <div class="auth-header">
        <h2>管理员登录</h2>
      </div>
      
      <form @submit.prevent="handleLogin" class="auth-form">
        <div class="form-group">
          <label>管理员姓名</label>
          <input 
            v-model="formData.name" 
            type="text" 
            placeholder="请输入管理员姓名"
            required
          />
        </div>
        
        <div class="form-group">
          <label>密码</label>
          <input 
            v-model="formData.password" 
            type="password" 
            placeholder="请输入密码"
            minlength="6"
            required
          />
        </div>
        
        <div v-if="error" class="error-message">{{ error }}</div>
        <div v-if="success" class="success-message">{{ success }}</div>
        
        <button type="submit" :disabled="loading" class="submit-btn">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>
      
      <div class="admin-info" v-if="adminEmail">
        <p>如需初始化默认管理员账户，请联系系统管理员:</p>
        <p><strong>{{ adminEmail }}</strong></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const loading = ref(false)
const initializing = ref(false)
const error = ref('')
const success = ref('')
const adminEmail = ref('')

const formData = reactive({
  name: '',
  password: ''
})

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: parseInt(import.meta.env.VITE_API_TIMEOUT) || 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    const message = error.response?.data?.message || error.message || '网络错误'
    return Promise.reject(new Error(message))
  }
)

// 页面加载时获取管理员信息
onMounted(async () => {
  try {
    const response = await api.get('/admin/list')
    if (response.data && response.data.length > 0 && response.data[0].email) {
      adminEmail.value = response.data[0].email
    }
  } catch (err) {
    console.log('获取管理员信息失败:', err.message)
  }
})

const handleLogin = async () => {
  error.value = ''
  success.value = ''
  
  if (!formData.name || !formData.password) {
    error.value = '管理员姓名和密码不能为空'
    return
  }
  
  if (formData.password.length < 6) {
    error.value = '密码长度不能少于6位'
    return
  }
  
  loading.value = true
  
  try {
    const response = await api.post('/admin/login', {
      name: formData.name,
      password: formData.password
    })
    
    if (response.success) {
      // 登录成功，保存管理员信息到localStorage
      localStorage.setItem('admin', JSON.stringify(response.data))  // 修复：使用统一的admin键
      success.value = '登录成功，正在跳转...'
      setTimeout(() => {
        router.push('/admin/dashboard')
      }, 1000)
    } else {
      error.value = response.message || '登录失败'
    }
  } catch (err) {
    console.error('登录失败:', err)
    error.value = err.message || '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.auth-card {
  background: white;
  border-radius: 15px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.2);
  width: 100%;
  max-width: 400px;
  padding: 40px 30px;
}

.auth-header {
  text-align: center;
  margin-bottom: 30px;
}

.auth-header h2 {
  color: #2c3e50;
  margin: 0;
  font-size: 2rem;
}

.auth-form {
  margin-bottom: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #2c3e50;
}

.form-group input {
  width: 100%;
  padding: 12px 15px;
  border: 2px solid #e1e8ed;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.form-group input:focus {
  outline: none;
  border-color: #667eea;
}

.submit-btn {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.2s;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
}

.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.error-message {
  color: #e74c3c;
  background-color: #fdf2f2;
  padding: 12px;
  border-radius: 6px;
  margin-bottom: 15px;
  border-left: 4px solid #e74c3c;
}

.success-message {
  color: #27ae60;
  background-color: #f2fdf2;
  padding: 12px;
  border-radius: 6px;
  margin-bottom: 15px;
  border-left: 4px solid #27ae60;
}

.admin-info {
  text-align: center;
  color: #7f8c8d;
  font-size: 14px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.admin-info p {
  margin: 5px 0;
}
</style>