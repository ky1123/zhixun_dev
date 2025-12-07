<template>
  <div class="profile-page">
    <div class="page-header">
      <h1>个人中心</h1>
    </div>
    
    <div class="profile-content">
      <div class="profile-card">
        <div class="avatar-placeholder">
          <div class="avatar-icon">👤</div>
        </div>
        <div class="user-info">
          <h2>{{ currentUser.name }}</h2>
          <p class="user-id">用户名: {{ currentUser.name }}</p>
          <p class="user-contact" v-if="currentUser.phoneNumber">
            手机号: {{ currentUser.phoneNumber }}
          </p>
          <p class="user-contact" v-if="currentUser.otherContact">
            其他联系方式: {{ currentUser.otherContact }}
          </p>
        </div>
        <button @click="showEditModal = true" class="edit-btn">
          编辑资料
        </button>
      </div>
      
      <div class="profile-sections">
        <div class="section">
          <h3>我的发布</h3>
          <div class="section-content">
            <div class="stats-grid">
              <div class="stat-card">
                <div class="stat-icon">📦</div>
                <div class="stat-info">
                  <div class="stat-value">{{ userStats.items }}</div>
                  <div class="stat-label">拾获物品</div>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">🔍</div>
                <div class="stat-info">
                  <div class="stat-value">{{ userStats.lostRecords }}</div>
                  <div class="stat-label">丢失物品</div>
                </div>
              </div>
            </div>
            <div class="action-buttons">
              <router-link to="/items" class="btn btn-outline">
                查看拾获物品
              </router-link>
              <router-link to="/lost-records" class="btn btn-outline">
                查看丢失物品
              </router-link>
            </div>
          </div>
        </div>
        
        <div class="section">
          <h3>我的匹配</h3>
          <div class="section-content">
            <div class="stats-grid">
              <div class="stat-card">
                <div class="stat-icon">🤝</div>
                <div class="stat-info">
                  <div class="stat-value">{{ userStats.matches }}</div>
                  <div class="stat-label">匹配记录</div>
                </div>
              </div>
            </div>
            <div class="action-buttons">
              <router-link to="/my-matches" class="btn btn-primary">
                查看匹配记录
              </router-link>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 编辑资料模态框 -->
    <div v-if="showEditModal" class="modal-overlay" @click="showEditModal = false">
      <div class="modal-content" @click.stop>
        <h2>编辑个人资料</h2>
        <form @submit.prevent="updateProfile">
          <div class="form-group">
            <label>用户名</label>
            <input 
              v-model="editForm.name" 
              type="text" 
              required 
              readonly
            />
            <p class="form-help">用户名不可修改</p>
          </div>
          
          <div class="form-group">
            <label>手机号(可选)</label>
            <input 
              v-model="editForm.phoneNumber" 
              type="tel" 
              pattern="[0-9]{11}"
              maxlength="11"
            />
          </div>
          
          <div class="form-group">
            <label>其他联系方式(可选)</label>
            <input 
              v-model="editForm.otherContact" 
              type="text"
            />
          </div>
          
          <div class="modal-actions">
            <button type="button" @click="showEditModal = false" class="cancel-btn">
              取消
            </button>
            <button type="submit" :disabled="updating" class="submit-btn">
              {{ updating ? '保存中...' : '保存' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const currentUser = ref(null)
const userStats = ref({
  items: 0,
  lostRecords: 0,
  matches: 0
})
const showEditModal = ref(false)
const updating = ref(false)

const editForm = ref({
  name: '',
  phoneNumber: '',
  otherContact: ''
})

onMounted(() => {
  const userStr = localStorage.getItem('currentUser')
  if (!userStr) {
    router.push('/auth')
    return
  }
  
  try {
    currentUser.value = JSON.parse(userStr)
    editForm.value.name = currentUser.value.name
    editForm.value.phoneNumber = currentUser.value.phoneNumber || ''
    editForm.value.otherContact = currentUser.value.otherContact || ''
    loadUserStats()
  } catch (e) {
    console.error('解析用户信息失败:', e)
    router.push('/auth')
  }
})

const loadUserStats = async () => {
  // 这里应该调用API获取用户统计数据
  // 暂时使用模拟数据
  userStats.value = {
    items: 3,
    lostRecords: 1,
    matches: 2
  }
}

const updateProfile = async () => {
  updating.value = true
  try {
    // 这里应该调用API更新用户资料
    // 暂时只更新本地存储
    const updatedUser = {
      ...currentUser.value,
      phoneNumber: editForm.value.phoneNumber,
      otherContact: editForm.value.otherContact
    }
    
    localStorage.setItem('currentUser', JSON.stringify(updatedUser))
    currentUser.value = updatedUser
    
    showEditModal.value = false
    alert('资料更新成功')
  } catch (err) {
    console.error('更新资料失败:', err)
    alert('更新失败，请稍后重试')
  } finally {
    updating.value = false
  }
}
</script>

<style scoped>
.profile-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eaeaea;
}

.page-header h1 {
  color: #2c3e50;
  font-size: 1.8rem;
  font-weight: 600;
  margin: 0;
}

.profile-content {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.profile-card {
  background: white;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  border: 1px solid #f1f3f4;
  display: flex;
  align-items: center;
  gap: 25px;
}

.avatar-placeholder {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: #f1f3f4;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-icon {
  font-size: 2.5rem;
}

.user-info {
  flex: 1;
}

.user-info h2 {
  margin: 0 0 10px 0;
  color: #2c3e50;
  font-size: 1.5rem;
  font-weight: 600;
}

.user-id, .user-contact {
  margin: 5px 0;
  color: #5f6368;
  font-size: 0.95rem;
}

.edit-btn {
  background: #f1f3f4;
  color: #5f6368;
  border: 1px solid #dadce0;
  padding: 8px 16px;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
  font-size: 0.9rem;
}

.edit-btn:hover {
  background: #e8eaed;
}

.profile-sections {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 25px;
}

.section {
  background: white;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  border: 1px solid #f1f3f4;
}

.section h3 {
  margin: 0 0 20px 0;
  color: #2c3e50;
  font-size: 1.2rem;
  font-weight: 600;
}

.section-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 15px;
}

.stat-card {
  background: #f8f9fa;
  border-radius: 10px;
  padding: 15px;
  display: flex;
  align-items: center;
  gap: 12px;
  border: 1px solid #f1f3f4;
}

.stat-icon {
  font-size: 1.5rem;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 1.3rem;
  font-weight: 600;
  color: #2c3e50;
}

.stat-label {
  font-size: 0.85rem;
  color: #5f6368;
}

.action-buttons {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  font-size: 0.9rem;
  text-decoration: none;
  display: inline-block;
  transition: all 0.2s ease;
  text-align: center;
}

.btn-primary {
  background: #1976d2;
  color: white;
}

.btn-primary:hover {
  background: #1565c0;
  box-shadow: 0 2px 6px rgba(25, 118, 210, 0.3);
}

.btn-outline {
  background: #f1f3f4;
  color: #5f6368;
  border: 1px solid #dadce0;
}

.btn-outline:hover {
  background: #e8eaed;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 12px;
  padding: 30px;
  width: 90%;
  max-width: 450px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 10px 30px rgba(0,0,0,0.2);
}

.modal-content h2 {
  color: #2c3e50;
  margin: 0 0 20px 0;
  font-size: 1.5rem;
  font-weight: 600;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #2c3e50;
  font-size: 0.95rem;
}

.form-group input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #dadce0;
  border-radius: 6px;
  font-size: 1rem;
  transition: all 0.2s;
}

.form-group input:focus {
  outline: none;
  border-color: #1976d2;
  box-shadow: 0 0 0 2px rgba(25, 118, 210, 0.2);
}

.form-group input:read-only {
  background-color: #f5f5f5;
  cursor: not-allowed;
}

.form-help {
  margin-top: 5px;
  font-size: 0.85rem;
  color: #666;
}

.modal-actions {
  display: flex;
  gap: 15px;
  justify-content: flex-end;
  margin-top: 30px;
}

.cancel-btn, .submit-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  font-size: 0.95rem;
  transition: all 0.2s ease;
}

.cancel-btn {
  background: #f1f3f4;
  color: #5f6368;
}

.cancel-btn:hover {
  background: #e8eaed;
}

.submit-btn {
  background: #1976d2;
  color: white;
}

.submit-btn:hover:not(:disabled) {
  background: #1565c0;
  box-shadow: 0 2px 6px rgba(25, 118, 210, 0.3);
}

.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .profile-page {
    padding: 15px;
  }
  
  .profile-card {
    flex-direction: column;
    text-align: center;
    padding: 25px;
  }
  
  .profile-sections {
    grid-template-columns: 1fr;
  }
  
  .modal-content {
    padding: 20px;
    margin: 20px;
  }
  
  .modal-actions {
    flex-direction: column;
  }
  
  .cancel-btn, .submit-btn {
    width: 100%;
  }
}
</style>