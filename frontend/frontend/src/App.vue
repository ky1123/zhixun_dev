<template>
  <div id="app">
    <Navigation />
    
    <main class="main-content">
      <div class="main-content-wrapper">
        <router-view />
      </div>
    </main>
    
    <footer class="announcement-section">
      <div class="sidebar-widget">
        <div class="announcement-header">
          <h3>📢 系统公告</h3>
          <button 
            v-if="currentAdmin" 
            @click="showAdminPanel = !showAdminPanel"
            class="admin-toggle-btn"
          >
            {{ showAdminPanel ? '隐藏管理' : '管理公告' }}
          </button>
        </div>
        
        <div class="announcement-content">
          <p>欢迎使用智寻校园失物招领系统！</p>
          <p>如有任何问题，请联系管理员。</p>
          
          <!-- 管理员控制面板 -->
          <div v-if="showAdminPanel && currentAdmin" class="admin-panel">
            <div class="admin-controls">
              <h4>公告管理</h4>
              <div class="form-group">
                <label>公告内容</label>
                <textarea 
                  v-model="announcementContent" 
                  rows="3" 
                  placeholder="请输入公告内容"
                  class="announcement-textarea"
                ></textarea>
              </div>
              <div class="admin-actions">
                <button @click="updateAnnouncement" class="btn btn-primary">
                  更新公告
                </button>
                <button @click="resetAnnouncement" class="btn btn-secondary">
                  重置公告
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import Navigation from '@/components/Navigation.vue'

const route = useRoute()
const currentAdmin = ref(null)
const showAdminPanel = ref(false)
const announcementContent = ref('')

// 检查是否为管理员
const checkAdminStatus = () => {
  const adminStr = localStorage.getItem('admin') // 使用统一的admin键
  currentAdmin.value = adminStr ? JSON.parse(adminStr) : null
}

// 更新公告
const updateAnnouncement = () => {
  if (announcementContent.value.trim()) {
    // 这里应该调用API更新公告
    alert('公告更新成功')
  } else {
    alert('公告内容不能为空')
  }
}

// 重置公告
const resetAnnouncement = () => {
  announcementContent.value = '欢迎使用智寻校园失物招领系统！\n如有任何问题，请联系管理员。'
  // 这里应该调用API重置公告
  alert('公告已重置')
}

// 监听路由变化
watch(route, () => {
  checkAdminStatus()
})

onMounted(() => {
  checkAdminStatus()
  // 初始化公告内容
  announcementContent.value = '欢迎使用智寻校园失物招领系统！\n如有任何问题，请联系管理员。'
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
  width: 100%;
}

body {
  font-family: 'Segoe UI', -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  background-color: #f8f9fa;
  color: #333;
  line-height: 1.6;
}

/* 确保布局是垂直排列的 */
#app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f8f9fa;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  width: 100%;
  padding: 1.5rem;
}

.main-content-wrapper {
  background: white;
  border-radius: 12px;
  padding: 2rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  flex: 1;
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
  width: 100%;
}

.announcement-section {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
  width: 100%;
  margin-top: 1.5rem;
  border: 1px solid #f1f3f4;
}

.announcement-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.announcement-header h3 {
  color: #2c3e50;
  margin: 0;
  font-size: 1.1rem;
  font-weight: 600;
}

.admin-toggle-btn {
  background: #f1f3f4;
  color: #5f6368;
  border: 1px solid #dadce0;
  padding: 0.4rem 0.8rem;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
  font-size: 0.85rem;
}

.admin-toggle-btn:hover {
  background: #e8eaed;
  box-shadow: 0 1px 2px rgba(0,0,0,0.1);
}

.announcement-content {
  color: #5f6368;
  line-height: 1.6;
  font-size: 0.95rem;
}

.announcement-content p {
  margin-bottom: 0.5rem;
}

.admin-panel {
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid #eee;
}

.admin-controls h4 {
  margin-bottom: 1rem;
  color: #2c3e50;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #5f6368;
}

.announcement-textarea {
  width: 100%;
  padding: 0.8rem;
  border: 1px solid #dadce0;
  border-radius: 6px;
  font-family: inherit;
  resize: vertical;
  min-height: 80px;
}

.admin-actions {
  display: flex;
  gap: 0.5rem;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
}

.btn-primary {
  background: #1976d2;
  color: white;
}

.btn-primary:hover {
  background: #1565c0;
}

.btn-secondary {
  background: #f1f3f4;
  color: #5f6368;
  border: 1px solid #dadce0;
}

.btn-secondary:hover {
  background: #e8eaed;
}
</style>