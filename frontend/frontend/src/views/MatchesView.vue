<template>
  <div class="matches-page">
    <div class="page-header">
      <h1>我的匹配记录</h1>
    </div>
    
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="matches.length === 0" class="no-data">
      暂无匹配记录
    </div>
    <div v-else class="matches-list">
      <div v-for="match in matches" :key="match.id" class="match-item">
        <div class="match-header">
          <span class="match-type" :class="match.type.toLowerCase()">
            {{ match.type === 'ITEM' ? '拾获物品' : '丢失物品' }}
          </span>
          <span class="match-status" :class="match.status.toLowerCase()">
            {{ getStatusText(match.status) }}
          </span>
        </div>
        
        <div class="match-content">
          <div class="item-info">
            <div class="item-image" v-if="(match.foundItemImageUrl || match.lostRecordImageUrl) && (match.foundItemImageUrl !== '' || match.lostRecordImageUrl !== '')">
              <img :src="match.foundItemImageUrl || match.lostRecordImageUrl" alt="物品图片" />
            </div>
            <h3>{{ match.foundItemName || match.lostItemName }}</h3>
            <p>{{ match.foundItemDescription || match.lostItemDescription || match.description }}</p>
            <div class="item-details">
              <p><strong>地点:</strong> {{ match.foundLocation || match.lostLocation }}</p>
              <p><strong>时间:</strong> {{ formatDate(match.foundTime || match.lostTime) }}</p>
            </div>
          </div>
          
          <div class="match-actions">
            <button @click="viewDetails(match)" class="details-btn">查看详情</button>
            <button 
              v-if="match.status === 'PENDING'" 
              @click="confirmMatch(match.id)" 
              class="confirm-btn"
            >
              确认匹配
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import matchApi from '@/api/matchApi'

const route = useRoute()
const matches = ref([])
const loading = ref(false)
const requesting = ref(false)

// 判断是查看我的匹配
const isMyMatches = computed(() => route.name === 'my-matches')

const getStatusText = (status) => {
  const statusMap = {
    'PENDING': '待确认',
    'CONFIRMED': '已确认',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

const formatDate = (dateString) => {
  return new Date(dateString).toLocaleString('zh-CN')
}

onMounted(() => {
  loadMyMatches()
})

const loadMyMatches = async () => {
  loading.value = true
  try {
    const currentUserStr = localStorage.getItem('currentUser')
    if (!currentUserStr) {
      throw new Error('用户未登录')
    }
    
    const currentUser = JSON.parse(currentUserStr)
    const response = await matchApi.getMatchesByUser(currentUser.id)
    if (response.success) {
      matches.value = response.data
    } else {
      throw new Error(response.message || '获取匹配记录失败')
    }
  } catch (err) {
    console.error('获取匹配记录失败:', err.message)
    matches.value = []
  } finally {
    loading.value = false
  }
}

// 系统会自动匹配，无需用户手动请求匹配

const confirmMatch = async (matchId) => {
  if (!confirm('确定要确认这个匹配吗？')) {
    return
  }
  
  try {
    const response = await matchApi.confirmMatch(matchId)
    if (response.success) {
      // 更新匹配状态
      const match = matches.value.find(m => m.id === matchId)
      if (match) {
        match.status = 'CONFIRMED'
      }
      alert('匹配确认成功！')
    } else {
      throw new Error(response.message || '确认匹配失败')
    }
  } catch (err) {
    console.error('确认匹配失败:', err.message)
    alert(err.message || '确认匹配失败，请稍后重试')
  }
}

const viewDetails = (match) => {
  let details = `匹配详情:\nID: ${match.id}\n状态: ${getStatusText(match.status)}\n创建时间: ${formatDate(match.createdAt)}`;
  
  // 只有在匹配确认后才显示联系方式
  if (match.status === 'CONFIRMED') {
    details += '\n\n=== 联系方式 ===';
    
    // 显示失主联系方式
    if (match.ownerPhoneNumber || match.ownerOtherContact) {
      details += `\n失主联系方式:\n`;
      if (match.ownerPhoneNumber) {
        details += `  手机号: ${match.ownerPhoneNumber}\n`;
      }
      if (match.ownerOtherContact) {
        details += `  其他联系方式: ${match.ownerOtherContact}\n`;
      }
    }
    
    // 显示拾获者联系方式
    if (match.finderPhoneNumber || match.finderOtherContact) {
      details += `\n拾获者联系方式:\n`;
      if (match.finderPhoneNumber) {
        details += `  手机号: ${match.finderPhoneNumber}\n`;
      }
      if (match.finderOtherContact) {
        details += `  其他联系方式: ${match.finderOtherContact}\n`;
      }
    }
    
    // 显示丢失记录中的联系电话
    if (match.lostRecordContactPhone) {
      details += `\n丢失记录联系电话: ${match.lostRecordContactPhone}`;
    }
  } else {
    details += '\n\n联系方式将在匹配确认后显示';
  }
  
  alert(details);
}
</script>

<style scoped>
.matches-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eaeaea;
}

.page-header h1 {
  margin: 0;
  color: #2c3e50;
  font-size: 1.8rem;
  font-weight: 600;
}

.match-btn {
  background: #1976d2;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
  font-size: 0.95rem;
}

.match-btn:hover:not(:disabled) {
  background: #1565c0;
  box-shadow: 0 2px 6px rgba(25, 118, 210, 0.3);
}

.match-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.loading, .no-data {
  text-align: center;
  padding: 60px 20px;
  color: #666;
  font-size: 1.1rem;
}

.matches-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.match-item {
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  transition: all 0.2s ease;
  border: 1px solid #f1f3f4;
}

.match-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.12);
}

.match-header {
  display: flex;
  justify-content: space-between;
  padding: 15px 20px;
  background: #f8f9fa;
  border-bottom: 1px solid #eee;
}

.match-type {
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 500;
}

.match-type.item {
  background: #e3f2fd;
  color: #1976d2;
}

.match-type.lost_record {
  background: #ffebee;
  color: #d32f2f;
}

.match-status {
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 500;
}

.match-status.pending {
  background: #fff8e1;
  color: #ff8f00;
}

.match-status.confirmed {
  background: #e8f5e9;
  color: #388e3c;
}

.match-status.completed {
  background: #e0f2f1;
  color: #00796b;
}

.match-status.cancelled {
  background: #fafafa;
  color: #9e9e9e;
}

.match-content {
  padding: 20px;
}

.match-content h3 {
  margin: 0 0 10px 0;
  color: #2c3e50;
  font-size: 1.2rem;
  font-weight: 600;
}

.match-content p {
  color: #5f6368;
  margin-bottom: 15px;
  line-height: 1.5;
  font-size: 0.95rem;
}

.item-image {
  height: 180px;
  overflow: hidden;
  background-color: #f5f5f5;
  border-radius: 8px;
  margin-bottom: 15px;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-details p {
  margin: 5px 0;
  font-size: 0.9rem;
}

.item-details strong {
  color: #2c3e50;
}

.match-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.details-btn, .confirm-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  font-size: 0.9rem;
  transition: all 0.2s ease;
}

.details-btn {
  background: #f1f3f4;
  color: #5f6368;
}

.details-btn:hover {
  background: #e8eaed;
}

.confirm-btn {
  background: #4caf50;
  color: white;
}

.confirm-btn:hover {
  background: #43a047;
}

@media (max-width: 768px) {
  .matches-page {
    padding: 15px;
  }
  
  .page-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
    text-align: center;
  }
  
  .page-header h1 {
    font-size: 1.5rem;
  }
  
  .match-header {
    flex-direction: column;
    gap: 10px;
  }
  
  .match-actions {
    flex-direction: column;
  }
  
  .details-btn, .confirm-btn {
    width: 100%;
  }
}
</style>