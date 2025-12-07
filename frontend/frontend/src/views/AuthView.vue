<template>
  <div class="auth-container">
    <div class="auth-card">
      <div class="auth-header">
        <h2>{{ isLogin ? '用户登录' : '用户注册' }}</h2>
      </div>
      
      <form @submit.prevent="handleSubmit" class="auth-form">
        <div class="form-group">
          <label>用户名 *</label>
          <input 
            v-model="formData.name" 
            type="text" 
            placeholder="请输入用户名"
            required
          />
        </div>
        
        <div v-if="!isLogin" class="form-group">
          <label>手机号 *</label>
          <input 
            v-model="formData.phoneNumber" 
            type="tel" 
            placeholder="请输入手机号"
            required
            pattern="[0-9]{11}"
            maxlength="11"
          />
        </div>
        
        <div class="form-group">
          <label>密码 *</label>
          <input 
            v-model="formData.password" 
            type="password" 
            placeholder="请输入密码"
            minlength="6"
            required
          />
        </div>
        
        <div v-if="!isLogin" class="form-group">
          <label>其他联系方式(可选)</label>
          <input 
            v-model="formData.otherContact" 
            type="text" 
            placeholder="请输入其他联系方式"
          />
        </div>
        
        <div v-if="error" class="error-message">{{ error }}</div>
        <div v-if="success" class="success-message">{{ success }}</div>
        
        <button type="submit" :disabled="loading" class="submit-btn">
          {{ loading ? '处理中...' : (isLogin ? '登录' : '注册') }}
        </button>
      </form>
      
      <div class="toggle-mode">
        <span>{{ isLogin ? '还没有账号?' : '已有账号?' }}</span>
        <a @click="toggleMode" href="#">{{ isLogin ? '立即注册' : '去登录' }}</a>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/utils/api'

const router = useRouter()
const isLogin = ref(true)
const loading = ref(false)
const error = ref('')
const success = ref('')

const formData = reactive({
  name: '',
  phoneNumber: '',
  password: '',
  otherContact: ''
})

const toggleMode = () => {
  isLogin.value = !isLogin.value
  error.value = ''
  success.value = ''
  // 清空表单数据
  formData.name = ''
  formData.phoneNumber = ''
  formData.password = ''
  formData.otherContact = ''
}

const validatePhone = (phone) => {
  if (!phone) return false;
  const phoneRegex = /^1[3-9]\d{9}$/
  return phoneRegex.test(phone)
}

const handleSubmit = async () => {
  error.value = ''
  success.value = ''
  
  // 验证手机号格式（仅在注册时需要）
  if (!isLogin.value && !validatePhone(formData.phoneNumber)) {
    error.value = '请输入正确的手机号格式'
    return
  }
  
  if (isLogin.value) {
    // 登录逻辑
    await handleLogin()
  } else {
    // 注册逻辑
    await handleRegister()
  }
}

const handleLogin = async () => {
  loading.value = true
  error.value = ''  // 清除之前的错误
  success.value = ''  // 清除之前的成功消息
  
  try {
    const response = await api.post('/user/login', {
      name: formData.name,
      password: formData.password
    })
    
    console.log('登录响应:', response);  // 调试信息
    
    // 修复：根据后端 ApiResponse 结构检查成功状态
    if (response.data.success) {
      // 保存用户信息到本地存储
      localStorage.setItem('currentUser', JSON.stringify(response.data.data))
      success.value = response.data.message || '登录成功'
      
      // 主动派发存储事件以更新其他组件的状态
      window.dispatchEvent(new StorageEvent('storage', {
        key: 'currentUser',
        newValue: JSON.stringify(response.data.data)
      }))
      
      // 立即跳转到首页
      console.log('跳转到首页');  // 调试信息
      router.push('/')
    } else {
      error.value = response.data.message || '登录失败'
    }
  } catch (err) {
    console.error('登录错误:', err)
    error.value = err.response?.data?.message || '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  loading.value = true
  error.value = ''  // 清除之前的错误
  success.value = ''  // 清除之前的成功消息
  
  try {
    const response = await api.post('/user/register', {
      name: formData.name,
      phoneNumber: formData.phoneNumber,
      password: formData.password,
      otherContact: formData.otherContact
    })
    
    console.log('注册响应:', response);  // 调试信息
    
    // 修复：根据后端 ApiResponse 结构检查成功状态
    if (response.data.success) {
      success.value = response.data.message || '注册成功'
      // 自动切换到登录模式
      setTimeout(() => {
        isLogin.value = true
        // 清空注册表单，保留用户名用于登录
        formData.name = ''
        formData.password = ''
        formData.otherContact = ''
      }, 1000)
    } else {
      error.value = response.data.message || '注册失败'
    }
  } catch (err) {
    console.error('注册错误:', err)
    error.value = err.response?.data?.message || '注册失败，请稍后重试'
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
  background: #f8f9fa;
}

.auth-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  width: 100%;
  max-width: 380px;
  padding: 2.5rem 2rem;
  border: 1px solid #f1f3f4;
}

.auth-header {
  text-align: center;
  margin-bottom: 1.8rem;
}

.auth-header h2 {
  color: #2c3e50;
  margin: 0;
  font-size: 1.5rem;
  font-weight: 600;
}

.auth-form {
  margin-bottom: 1.5rem;
}

.form-group {
  margin-bottom: 1.2rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #2c3e50;
  font-size: 0.95rem;
}

.form-group input {
  width: 100%;
  padding: 0.8rem 1rem;
  border: 1px solid #dadce0;
  border-radius: 8px;
  font-size: 1rem;
  transition: all 0.2s;
  background: #f8f9fa;
}

.form-group input:focus {
  outline: none;
  border-color: #1976d2;
  background: white;
  box-shadow: 0 0 0 2px rgba(25, 118, 210, 0.2);
}

.form-group input:invalid {
  border-color: #f44336;
}

.submit-btn {
  width: 100%;
  padding: 0.9rem;
  background: #1976d2;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  margin-top: 0.5rem;
}

.submit-btn:hover:not(:disabled) {
  background: #1565c0;
  box-shadow: 0 2px 6px rgba(25, 118, 210, 0.3);
}

.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.error-message {
  color: #d32f2f;
  background-color: #ffebee;
  padding: 0.8rem;
  border-radius: 8px;
  margin-bottom: 1rem;
  font-size: 0.9rem;
  border: 1px solid #ffcdd2;
}

.success-message {
  color: #2e7d32;
  background-color: #e8f5e9;
  padding: 0.8rem;
  border-radius: 8px;
  margin-bottom: 1rem;
  font-size: 0.9rem;
  border: 1px solid #c8e6c9;
}

.toggle-mode {
  text-align: center;
  color: #5f6368;
  font-size: 0.95rem;
}

.toggle-mode a {
  color: #1976d2;
  text-decoration: none;
  font-weight: 500;
  margin-left: 0.3rem;
}

.toggle-mode a:hover {
  text-decoration: underline;
}

@media (max-width: 480px) {
  .auth-card {
    padding: 2rem 1.5rem;
    margin: 1rem;
  }
  
  .auth-header h2 {
    font-size: 1.3rem;
  }
}
</style>