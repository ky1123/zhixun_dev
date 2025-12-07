<template>
  <div class="items-page">
    <div class="page-header">
      <h1>拾获物品</h1>
      <button @click="checkLoginAndShowModal" class="add-btn">发布拾获物品</button>
    </div>
    
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="items.length === 0" class="no-data">暂无拾获物品记录</div>
    <div v-else class="items-grid">
      <div v-for="item in items" :key="item.id" class="item-card">
        <div class="item-image" v-if="item.imageUrl && item.imageUrl !== ''">
          <img :src="item.imageUrl" alt="物品图片" />
        </div>
        <div class="item-content">
          <h3>{{ item.itemName }}</h3>
          <p class="item-description">{{ item.description }}</p>
          <div class="item-details">
            <p><strong>拾获地点:</strong> {{ item.foundCampusArea }}-{{ item.foundSpecificLocation }}</p>
            <p><strong>拾获时间:</strong> {{ formatDate(item.foundTime) }}</p>
            <p><strong>发布者:</strong> {{ item.finderUserName }}</p>
            <p v-if="item.category"><strong>物品分类:</strong> {{ item.category }}</p>
          </div>
          <!-- 详情已直接显示在卡片中，无需查看详情按钮 -->
        </div>
      </div>
    </div>
    
    <!-- 添加物品模态框 -->
    <div v-if="showAddModal" class="modal-overlay" @click="showAddModal = false">
      <div class="modal-content" @click.stop>
        <h2>发布拾获物品</h2>
        <form @submit.prevent="addItem">
          <div class="form-group">
            <label>物品名称 *</label>
            <input v-model="newItem.name" type="text" required />
          </div>
          
          <div class="form-group">
            <label>物品描述 *</label>
            <textarea v-model="newItem.description" rows="3" required></textarea>
          </div>
          
          <!-- 物品分类选择 -->
          <div class="form-group">
            <label>物品分类</label>
            <div class="category-select-group">
              <!-- 第一级选择：大类 -->
              <select v-model="selectedCategory" @change="updateCategories" class="category-select">
                <option value="">请选择物品大类</option>
                <option v-for="category in categoryCategories" :key="category.value" :value="category.value">
                  {{ category.label }}
                </option>
              </select>
              
              <!-- 第二级选择：具体分类 -->
              <select v-model="newItem.category" class="category-select">
                <option value="">请选择具体分类</option>
                <option v-for="category in filteredCategories" :key="category.value" :value="category.value">
                  {{ category.label }}
                </option>
              </select>
            </div>
          </div>
          
          <div class="form-group">
            <label>拾获地点 *</label>
            <div class="location-select-group">
              <!-- 第一级选择：学部 -->
              <select v-model="selectedLocationCategory" @change="updateLocations" class="location-select">
                <option value="">请选择学部</option>
                <option v-for="category in locationCategories" :key="category.value" :value="category.value">
                  {{ category.label }}
                </option>
              </select>
              
              <!-- 第二级选择：具体地点 -->
              <select v-model="newItem.location" required class="location-select">
                <option value="">请选择具体地点</option>
                <option v-for="location in filteredLocations" :key="location.value" :value="location.value">
                  {{ location.label }}
                </option>
              </select>
            </div>
          </div>
          
          <div class="form-group">
            <label>拾获时间 *</label>
            <input v-model="newItem.foundTime" type="datetime-local" required />
          </div>
          
          <div class="form-group">
            <label>物品图片</label>
            <input type="file" @change="handleImageUpload" accept="image/*" />
          </div>
          
          <div class="modal-actions">
            <button type="button" @click="showAddModal = false" class="cancel-btn">取消</button>
            <button type="submit" :disabled="addingItem" class="submit-btn">
              {{ addingItem ? '发布中...' : '发布' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import itemApi from '@/api/itemApi'
import { fileApi } from '@/api/fileApi'  // 添加文件API导入
import { LOCATION_CATEGORIES as locationCategories, CATEGORY_CATEGORIES as categoryCategories } from '@/constants/locations'

const router = useRouter()
const items = ref([])
const loading = ref(false)
const showAddModal = ref(false)
const addingItem = ref(false)
const selectedLocationCategory = ref('') // 新增：用于存储选中的学部
const selectedCategory = ref('') // 新增：用于存储选中的物品大类
const newItem = ref({
  name: '',
  description: '',
  category: '',
  location: '', // 这里存储完整地点信息
  foundTime: ''
})

// 计算属性：根据选中的学部过滤具体地点
const filteredLocations = computed(() => {
  if (!selectedLocationCategory.value) return []
  const category = locationCategories.find(cat => cat.value === selectedLocationCategory.value)
  return category ? category.children.map(child => ({
    value: `${category.label}-${child.label}`,
    label: child.label
  })) : []
})

// 计算属性：根据选中的物品大类过滤具体分类
const filteredCategories = computed(() => {
  if (!selectedCategory.value) return []
  const category = categoryCategories.find(cat => cat.value === selectedCategory.value)
  return category ? category.children : []
})

// 更新地点选择
const updateLocations = () => {
  // 清空已选的具体地点
  newItem.value.location = ''
}

// 更新物品分类选择
const updateCategories = () => {
  // 清空已选的具体分类
  newItem.value.category = ''
}

const formatDate = (dateString) => {
  return new Date(dateString).toLocaleString('zh-CN')
}

// 检查登录状态并显示模态框
const checkLoginAndShowModal = () => {
  const currentUser = localStorage.getItem('currentUser')
  if (!currentUser) {
    // 未登录，跳转到登录页面
    router.push('/auth')
    return
  }
  showAddModal.value = true
}

onMounted(() => {
  loadItems()
})

const loadItems = async () => {
  loading.value = true
  try {
    const response = await itemApi.getItems()
    if (response.success) {
      items.value = response.data
    } else {
      throw new Error(response.message || '获取物品列表失败')
    }
  } catch (err) {
    console.error('获取物品列表失败:', err.message)
    items.value = []
  } finally {
    loading.value = false
  }
}

const handleImageUpload = async (event) => {
  const file = event.target.files[0]
  if (file) {
    // 验证文件类型
    if (!file.type.startsWith('image/')) {
      alert('请选择图片文件')
      return
    }
    
    // 验证文件大小 (最大5MB)
    if (file.size > 5 * 1024 * 1024) {
      alert('图片大小不能超过5MB')
      return
    }
    
    try {
      // 上传图片到服务器
      const response = await fileApi.uploadImage(file)
      // 处理响应 - 现在响应已经是处理后的格式
      if (response && typeof response === 'object' && response.success) {
        // 设置图片URL
        newItem.value.imageUrl = response.data?.url || ''
        console.log('图片上传成功:', response.data?.url)
      } else {
        // 如果响应格式不符合预期
        if (response && response.url) {
          newItem.value.imageUrl = response.url
          console.log('图片上传成功:', response.url)
        } else {
          throw new Error('上传失败')
        }
      }
    } catch (err) {
      console.error('图片上传失败:', err)
      alert(err.message || '图片上传失败，请稍后重试')
    }
  }
}

const addItem = async () => {
  // 数据验证
  if (!newItem.value.name || !newItem.value.category || 
      !newItem.value.location || !newItem.value.foundTime) {
    alert('请填写所有必填项')
    return
  }
  
  // 分离校区和具体地点
  let foundCampusArea = '';
  let foundSpecificLocation = '';
  if (newItem.value.location && newItem.value.location.includes('-')) {
    const parts = newItem.value.location.split('-');
    foundCampusArea = parts[0];
    foundSpecificLocation = parts[1];
  } else {
    foundSpecificLocation = newItem.value.location;
  }
  
  addingItem.value = true
  try {
    const itemData = {
      itemName: newItem.value.name,
      description: newItem.value.description,
      foundCampusArea: foundCampusArea,
      foundSpecificLocation: foundSpecificLocation,
      foundTime: newItem.value.foundTime,
      imageUrl: newItem.value.imageUrl || '',  // 确保传递imageUrl字段
      category: newItem.value.category
    }
    
    // 添加调试日志
    console.log('发送到后端的物品数据:', itemData);
    console.log('图片URL值:', newItem.value.imageUrl);
    
    const response = await itemApi.createItem(itemData)
    // 更安全地处理响应
    let success = false;
    let message = '';
    
    if (response && typeof response === 'object') {
      if ('success' in response) {
        success = response.success;
        message = response.message || (success ? '' : '发布失败');
      } else {
        // 如果没有success字段，假设请求成功
        success = true;
      }
    }
    
    if (success) {
      showAddModal.value = false
      // 重置表单
      newItem.value = {
        name: '',
        description: '',
        category: '',
        location: '',
        foundTime: '',
        imageUrl: ''
      }
      selectedLocationCategory.value = ''
      selectedCategory.value = ''
      // 重新加载物品列表
      await loadItems()
    } else {
      throw new Error(message || '发布失败')
    }
  } catch (err) {
    console.error('发布物品失败:', err)
    alert(err.message || '发布失败，请稍后重试')
  } finally {
    addingItem.value = false
  }
}

// 物品发布后系统会自动匹配，无需用户手动请求匹配

// 物品详情已直接显示在卡片中，无需查看详情功能
</script>

<style scoped>
.items-page {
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
  color: #2c3e50;
  font-size: 1.8rem;
  font-weight: 600;
  margin: 0;
}

.add-btn {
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

.add-btn:hover {
  background: #1565c0;
  box-shadow: 0 2px 6px rgba(25, 118, 210, 0.3);
}

.loading, .no-data {
  text-align: center;
  padding: 40px;
  color: #666;
  font-size: 1.1rem;
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 25px;
}

.item-card {
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  transition: all 0.2s ease;
  border: 1px solid #f1f3f4;
}

.item-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.12);
}

.item-image {
  height: 180px;
  overflow: hidden;
  background-color: #f5f5f5;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-content {
  padding: 20px;
}

.item-content h3 {
  color: #2c3e50;
  margin: 0 0 12px 0;
  font-size: 1.2rem;
  font-weight: 600;
}

.item-description {
  color: #5f6368;
  margin-bottom: 15px;
  line-height: 1.5;
  font-size: 0.95rem;
}

.item-details p {
  color: #5f6368;
  margin-bottom: 8px;
  font-size: 0.9rem;
}

.item-details strong {
  color: #2c3e50;
}

.item-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.match-btn, .details-btn {
  flex: 1;
  padding: 8px 0;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  font-size: 0.9rem;
  transition: all 0.2s ease;
}

.match-btn {
  background: #4caf50;
  color: white;
}

.match-btn:hover {
  background: #43a047;
}

.details-btn {
  background: #f1f3f4;
  color: #5f6368;
}

.details-btn:hover {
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
  border-radius: 10px;
  padding: 30px;
  width: 90%;
  max-width: 500px;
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

.form-group input, .form-group textarea, .form-group select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #dadce0;
  border-radius: 6px;
  font-size: 1rem;
  transition: all 0.2s;
}

.form-group input:focus, .form-group textarea:focus, .form-group select:focus {
  outline: none;
  border-color: #1976d2;
  box-shadow: 0 0 0 2px rgba(25, 118, 210, 0.2);
}

.location-select-group, .category-select-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.location-select, .category-select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #dadce0;
  border-radius: 6px;
  font-size: 1rem;
  transition: all 0.2s;
  background: white;
}

.location-select:focus, .category-select:focus {
  outline: none;
  border-color: #1976d2;
  box-shadow: 0 0 0 2px rgba(25, 118, 210, 0.2);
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
  .items-page {
    padding: 15px;
  }
  
  .page-header {
    flex-direction: column;
    gap: 15px;
    text-align: center;
  }
  
  .items-grid {
    grid-template-columns: 1fr;
    gap: 20px;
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