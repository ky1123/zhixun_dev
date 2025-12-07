<template>
  <div class="home">
    <div class="hero">
      <h1>🔍 智寻校园</h1>
      <p class="tagline">让失物回家,让拾获有归</p>
      
      <div class="admin-contact" v-if="adminEmail">
        <p>📧 管理员邮箱: {{ adminEmail }}</p>
      </div>
      
      <div v-if="currentUser" class="user-info">
        <p>欢迎回来, <strong>{{ currentUser.name }}</strong>!</p>
      </div>
      
      <div v-else class="guest-info">
        <p>帮助失物重回主人手中</p>
      </div>
    </div>

    <div class="features">
      <div class="feature-card">
        <div class="icon">📦</div>
        <h3>发布拾获</h3>
        <p>捡到物品后立即发布,让失主快速找到</p>
      </div>
      
      <div class="feature-card">
        <div class="icon">🔎</div>
        <h3>发布丢失</h3>
        <p>丢失物品后发布信息,系统自动匹配</p>
      </div>
      
      <div class="feature-card">
        <div class="icon">🤝</div>
        <h3>智能匹配</h3>
        <p>AI智能匹配算法,精准找到失物</p>
      </div>
      
      <div class="feature-card">
        <div class="icon">✅</div>
        <h3>确认归还</h3>
        <p>双方确认后完成归还流程</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const currentUser = ref(null)
const adminEmail = ref('')

// 创建API实例
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  headers: {
    'Content-Type': 'application/json'
  }
})

onMounted(() => {
  const userStr = localStorage.getItem('currentUser')
  if (userStr) {
    try {
      currentUser.value = JSON.parse(userStr)
    } catch (e) {
      console.error('解析用户信息失败:', e)
      localStorage.removeItem('currentUser')
    }
  }
  
  // 获取管理员邮箱信息
  loadAdminInfo()
})

const loadAdminInfo = async () => {
  try {
    const response = await api.get('/admin/list')
    if (response.data && response.data.length > 0 && response.data[0].email) {
      adminEmail.value = response.data[0].email
    }
  } catch (err) {
    console.log('获取管理员信息失败:', err.message)
  }
}
</script>

<style scoped>
.home {
  min-height: 100vh;
}

.hero {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 60px 20px;
  text-align: center;
}

.hero h1 {
  font-size: 2.5rem;
  margin: 0 0 15px 0;
  font-weight: 700;
}

.tagline {
  font-size: 1.2rem;
  margin-bottom: 30px;
  opacity: 0.95;
}

.admin-contact {
  background: rgba(255, 255, 255, 0.15);
  padding: 12px 20px;
  border-radius: 8px;
  margin-bottom: 25px;
  backdrop-filter: blur(5px);
  display: inline-block;
}

.admin-contact p {
  margin: 0;
  font-size: 1rem;
  font-weight: 500;
}

.user-info, .guest-info {
  max-width: 600px;
  margin: 0 auto;
}

.user-info p, .guest-info p {
  font-size: 1.1rem;
  margin-bottom: 25px;
}

.features {
  max-width: 1200px;
  margin: -40px auto 0;
  padding: 0 20px 60px;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  position: relative;
  z-index: 1;
}

.feature-card {
  background: white;
  padding: 30px 20px;
  border-radius: 10px;
  box-shadow: 0 3px 10px rgba(0,0,0,0.08);
  text-align: center;
  transition: all 0.2s ease;
  border: 1px solid #f1f3f4;
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 16px rgba(0,0,0,0.12);
}

.icon {
  font-size: 2.5rem;
  margin-bottom: 15px;
}

.feature-card h3 {
  color: #2c3e50;
  margin-bottom: 12px;
  font-size: 1.1rem;
  font-weight: 600;
}

.feature-card p {
  color: #5f6368;
  line-height: 1.5;
  font-size: 0.9rem;
}

@media (max-width: 768px) {
  .hero {
    padding: 40px 15px;
  }
  
  .hero h1 {
    font-size: 2rem;
  }
  
  .tagline {
    font-size: 1rem;
  }
  
  .features {
    margin: -20px auto 0;
    padding: 0 15px 40px;
    gap: 15px;
  }
  
  .feature-card {
    padding: 20px 15px;
  }
  
  .icon {
    font-size: 2rem;
  }
}
</style>