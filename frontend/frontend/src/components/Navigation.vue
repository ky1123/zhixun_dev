<template>
  <nav class="navbar">
    <div class="nav-container">
      <router-link to="/" class="nav-brand">
        <h1 class="nav-title">智寻校园</h1>
      </router-link>
      
      <div class="nav-menu">
        <div class="nav-links">
          <router-link 
            v-for="item in navItems" 
            :key="item.name"
            :to="item.path"
            class="nav-link"
            active-class="active"
            exact-active-class="active"
          >
            {{ item.name }}
          </router-link>
        </div>
        
        <div class="nav-user">
          <template v-if="currentUser">
            <span class="user-name">{{ currentUser.name }}</span>
            <button @click="logout" class="logout-btn">退出</button>
          </template>
          <template v-else-if="currentAdmin">
            <span class="user-name">{{ currentAdmin.isUltimate ? '终极管理员' : '管理员' }}</span>
            <router-link to="/admin/dashboard" class="login-link">控制台</router-link>
            <button @click="adminLogout" class="logout-btn">退出</button>
          </template>
          <template v-else>
            <router-link to="/auth" class="login-link">登录/注册</router-link>
          </template>
        </div>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const currentUser = ref(null)
const currentAdmin = ref(null)

// 导航项
const navItems = [
  { name: '首页', path: '/' },
  { name: '拾获物品', path: '/items' },
  { name: '丢失物品', path: '/lost-records' },
  { name: '我的匹配', path: '/my-matches' }
]

// 更新用户状态
const updateUserStatus = () => {
  const userStr = localStorage.getItem('currentUser')
  const adminStr = localStorage.getItem('admin') // 使用统一的admin键
  currentUser.value = userStr ? JSON.parse(userStr) : null
  currentAdmin.value = adminStr ? JSON.parse(adminStr) : null
}

const logout = () => {
  localStorage.removeItem('currentUser')
  currentUser.value = null
  router.push('/auth')
}

const adminLogout = () => {
  localStorage.removeItem('admin') // 使用统一的admin键
  currentAdmin.value = null
  router.push('/admin/login')
}

// 初始化用户状态
updateUserStatus()

// 监听存储变化
const handleStorageChange = (e) => {
  if (e.key === 'currentUser' || e.key === 'admin') { // 更新为统一的admin键
    updateUserStatus()
  }
}

onMounted(() => {
  window.addEventListener('storage', handleStorageChange)
})

onUnmounted(() => {
  window.removeEventListener('storage', handleStorageChange)
})
</script>

<style scoped>
.navbar {
  background: white;
  color: #333;
  box-shadow: 0 2px 10px rgba(0,0,0,0.05);
  position: sticky;
  top: 0;
  z-index: 100;
  width: 100%;
  border-bottom: 1px solid #eaeaea;
}

.nav-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.5rem;
  flex-wrap: nowrap;
  gap: 1rem;
}

.nav-brand {
  text-decoration: none;
  color: #2c3e50;
}

.nav-title {
  font-size: 1.4rem;
  font-weight: 600;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.nav-menu {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  flex-wrap: nowrap;
}

.nav-links {
  display: flex;
  gap: 0.2rem;
  flex-wrap: nowrap;
  justify-content: center;
}

.nav-link {
  color: #666;
  text-decoration: none;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  transition: all 0.2s ease;
  font-weight: 500;
  font-size: 0.9rem;
  background: transparent;
}

.nav-link:hover {
  background-color: #f1f3f4;
  color: #2c3e50;
}

.nav-link.active {
  background-color: #e3f2fd;
  color: #1976d2;
  font-weight: 500;
}

.nav-user {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.user-name {
  font-weight: 500;
  font-size: 0.9rem;
  color: #2c3e50;
}

.logout-btn {
  background: #f1f3f4;
  color: #5f6368;
  border: 1px solid #dadce0;
  padding: 0.4rem 0.8rem;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
  font-size: 0.9rem;
}

.logout-btn:hover {
  background: #e8eaed;
  box-shadow: 0 1px 2px rgba(0,0,0,0.1);
}

.login-link {
  color: #1976d2;
  text-decoration: none;
  padding: 0.4rem 0.8rem;
  border-radius: 6px;
  border: 1px solid #dadce0;
  transition: all 0.2s ease;
  font-size: 0.9rem;
  background: #f8f9fa;
}

.login-link:hover {
  background: #e8f0fe;
  box-shadow: 0 1px 2px rgba(0,0,0,0.1);
}

@media (max-width: 768px) {
  .nav-container {
    flex-direction: column;
    gap: 1rem;
    padding: 1rem;
  }
  
  .nav-menu {
    width: 100%;
    justify-content: center;
    flex-wrap: wrap;
  }
}
</style>