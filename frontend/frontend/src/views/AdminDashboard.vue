<template>
  <div class="admin-dashboard">
    <div class="dashboard-header">
      <h1>{{ currentAdmin && currentAdmin.isUltimate ? '终极管理员控制台' : '管理员控制台' }}</h1>
      <div class="header-actions">
        <button @click="refreshAllData" class="refresh-btn">刷新数据</button>
        <button @click="logout" class="logout-btn">退出登录</button>
      </div>
    </div>
    
    <div class="dashboard-stats">
      <div class="stat-card">
        <div class="stat-icon">👥</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.users }}</div>
          <div class="stat-label">用户总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">📦</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.items }}</div>
          <div class="stat-label">拾获物品</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">🔍</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.lostRecords }}</div>
          <div class="stat-label">丢失物品</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">🤝</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.matches }}</div>
          <div class="stat-label">匹配记录</div>
        </div>
      </div>
    </div>
    
    <div class="dashboard-content">
      <!-- 管理员管理（仅终极管理员可见） -->
      <div v-if="currentAdmin && currentAdmin.isUltimate" class="content-section">
        <h2>管理员管理</h2>
        <div class="section-actions">
          <button @click="showAdminModal = true" class="btn btn-primary">添加管理员</button>
        </div>
        <div class="table-container">
          <table class="data-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>管理员姓名</th>
                <th>邮箱</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="admin in admins" :key="admin.id">
                <td>{{ admin.id }}</td>
                <td>{{ admin.adminName }}</td>
                <td>{{ admin.email || '无' }}</td>
                <td>
                  <button @click="deleteAdmin(admin.id)" class="btn btn-sm btn-danger" :disabled="admins.length <= 1">
                    删除
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
          <div v-if="admins.length <= 1" class="warning">
            无法删除最后一个管理员
          </div>
        </div>
      </div>
      
      <!-- 用户管理 -->
      <div class="content-section">
        <h2>用户管理</h2>
        <div class="section-actions">
          <button @click="showUserModal = true" class="btn btn-primary">添加用户</button>
        </div>
        <div class="table-container">
          <table class="data-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>姓名</th>
                <th>用户名</th>
                <th>联系方式</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="user in users" :key="user.id">
                <td>{{ user.id }}</td>
                <td>{{ user.name }}</td>
                <td>{{ user.username }}</td>
                <td>{{ user.otherContact || '无' }}</td>
                <td>
                  <button @click="editUser(user)" class="btn btn-sm btn-edit">编辑</button>
                  <button @click="deleteUser(user.id)" class="btn btn-sm btn-danger">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
      
      <!-- 物品管理 -->
      <div class="content-section">
        <h2>拾获物品管理</h2>
        <div class="section-actions">
          <button @click="showItemModal = true" class="btn btn-primary">添加物品</button>
        </div>
        <div class="table-container">
          <table class="data-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>名称</th>
                <th>描述</th>
                <th>分类</th>
                <th>地点</th>
                <th>发布时间</th>
                <th>发布者</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in items" :key="item.id">
                <td>{{ item.id }}</td>
                <td>{{ item.itemName }}</td>
                <td>{{ item.description }}</td>
                <td>{{ item.category || '未分类' }}</td>
                <td>{{ item.foundCampusArea }}-{{ item.foundSpecificLocation }}</td>
                <td>{{ formatDate(item.foundTime) }}</td>
                <td>{{ item.finderUserName }}</td>
                <td>
                  <button @click="editItem(item)" class="btn btn-sm btn-edit">编辑</button>
                  <button @click="deleteItem(item.id)" class="btn btn-sm btn-danger">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
    
    <!-- 管理员模态框（仅终极管理员可见） -->
    <div v-if="showAdminModal && currentAdmin && currentAdmin.isUltimate" class="modal-overlay" @click="showAdminModal = false">
      <div class="modal-content" @click.stop>
        <h2>添加管理员</h2>
        <form @submit.prevent="saveAdmin">
          <div class="form-group">
            <label>管理员姓名 *</label>
            <input v-model="adminForm.adminName" type="text" required />
          </div>
          
          <div class="form-group">
            <label>密码 *</label>
            <input v-model="adminForm.password" type="password" required />
          </div>
          
          <div class="form-group">
            <label>邮箱</label>
            <input v-model="adminForm.email" type="email" />
          </div>
          
          <div class="modal-actions">
            <button type="button" @click="showAdminModal = false" class="cancel-btn">取消</button>
            <button type="submit" :disabled="savingAdmin" class="submit-btn">
              {{ savingAdmin ? '保存中...' : '保存' }}
            </button>
          </div>
        </form>
      </div>
    </div>
    
    <!-- 用户模态框 -->
    <div v-if="showUserModal" class="modal-overlay" @click="showUserModal = false">
      <div class="modal-content" @click.stop>
        <h2>{{ editingUser ? '编辑用户' : '添加用户' }}</h2>
        <form @submit.prevent="saveUser">
          <div class="form-group">
            <label>姓名 *</label>
            <input v-model="userForm.name" type="text" required />
          </div>
          
          <div class="form-group">
            <label>用户名 *</label>
            <input 
              v-model="userForm.username" 
              type="text" 
              required 
              :readonly="!!editingUser"
            />
            <div class="form-help" v-if="editingUser">
              用户名不可修改
            </div>
          </div>
          
          <div class="form-group">
            <label>密码{{ editingUser ? '' : ' *' }}</label>
            <input 
              v-model="userForm.password" 
              type="password" 
              :required="!editingUser"
            />
            <div class="form-help" v-if="editingUser">
              留空则不修改密码
            </div>
          </div>
          
          <div class="form-group">
            <label>其他联系方式</label>
            <input v-model="userForm.otherContact" type="text" />
          </div>
          
          <div class="modal-actions">
            <button type="button" @click="showUserModal = false" class="cancel-btn">取消</button>
            <button type="submit" :disabled="savingUser" class="submit-btn">
              {{ savingUser ? '保存中...' : '保存' }}
            </button>
          </div>
        </form>
      </div>
    </div>
    
    <!-- 物品模态框 -->
    <div v-if="showItemModal" class="modal-overlay" @click="showItemModal = false">
      <div class="modal-content" @click.stop>
        <h2>{{ editingItem ? '编辑物品' : '添加物品' }}</h2>
        <form @submit.prevent="saveItem">
          <div class="form-group">
            <label>物品名称 *</label>
            <input v-model="itemForm.itemName" type="text" required />
          </div>
          
          <div class="form-group">
            <label>物品描述 *</label>
            <textarea v-model="itemForm.description" rows="3" required></textarea>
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
              <select v-model="itemForm.category" class="category-select">
                <option value="">请选择具体分类</option>
                <option v-for="category in filteredCategories" :key="category.value" :value="category.value">
                  {{ category.label }}
                </option>
              </select>
            </div>
          </div>
          
          <!-- 拾获地点选择 -->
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
              <select v-model="itemForm.location" required class="location-select">
                <option value="">请选择具体地点</option>
                <option v-for="location in filteredLocations" :key="location.value" :value="location.value">
                  {{ location.label }}
                </option>
              </select>
            </div>
          </div>
          
          <div class="form-group">
            <label>拾获时间 *</label>
            <input v-model="itemForm.foundTime" type="datetime-local" required />
          </div>
          
          <div class="form-group">
            <label>物品图片</label>
            <input type="file" @change="handleImageUpload" accept="image/*" />
          </div>
          
          <div class="modal-actions">
            <button type="button" @click="showItemModal = false" class="cancel-btn">取消</button>
            <button type="submit" :disabled="savingItem" class="submit-btn">
              {{ savingItem ? '保存中...' : '保存' }}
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
import { LOCATION_CATEGORIES as locationCategories, CATEGORY_CATEGORIES as categoryCategories } from '@/constants/locations'
import adminApi from '@/api/adminApi'
import userApi from '@/api/userApi'
import itemApi from '@/api/itemApi'
import lostRecordApi from '@/api/lostRecordApi'
import matchApi from '@/api/matchApi'
import { fileApi } from '@/api/fileApi'

const router = useRouter()
const currentAdmin = ref(null)
const stats = ref({
  users: 0,
  items: 0,
  lostRecords: 0,
  matches: 0
})

// 管理员管理相关
const admins = ref([])
const showAdminModal = ref(false)
const adminForm = ref({
  adminName: '',
  password: '',
  email: ''
})
const savingAdmin = ref(false)

// 用户管理相关
const users = ref([])
const showUserModal = ref(false)
const editingUser = ref(null)
const userForm = ref({
  name: '',
  username: '',
  password: '',
  otherContact: ''
})
const savingUser = ref(false)

// 物品管理相关
const items = ref([])
const showItemModal = ref(false)
const editingItem = ref(null)
const itemForm = ref({
  itemName: '',
  description: '',
  category: '',
  location: '',
  foundTime: '',
  imageUrl: ''
})
const savingItem = ref(false)
const selectedLocationCategory = ref('')
const selectedCategory = ref('')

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
  itemForm.value.location = ''
}

// 更新物品分类选择
const updateCategories = () => {
  // 清空已选的具体分类
  itemForm.value.category = ''
}

const formatDate = (dateString) => {
  return new Date(dateString).toLocaleString('zh-CN')
}

// 页面加载时检查登录状态
onMounted(() => {
  checkLoginStatus()
  refreshAllData()
})

const checkLoginStatus = () => {
  try {
    const storedAdmin = localStorage.getItem('admin')
    if (storedAdmin) {
      currentAdmin.value = JSON.parse(storedAdmin)
    } else {
      router.push('/admin/login')
    }
  } catch (err) {
    console.error('检查登录状态失败:', err)
    router.push('/admin/login')
  }
}

// 刷新所有数据
const refreshAllData = async () => {
  try {
    // 显示加载状态
    const originalStats = { ...stats.value }
    stats.value = { users: 0, items: 0, lostRecords: 0, matches: 0 }
    
    // 并行加载所有数据
    await Promise.all([
      loadStats(),
      loadUsers(),
      loadItems(),
      loadAdmins()
    ])
    
    alert('数据刷新成功')
  } catch (err) {
    console.error('刷新数据失败:', err)
    alert('刷新数据失败: ' + err.message)
  }
}

const loadStats = async () => {
  try {
    // 使用管理员专用的统计接口获取系统统计数据
    const response = await adminApi.getStats()
    
    if (response.success) {
      stats.value = {
        users: response.data.totalUsers || 0,
        items: response.data.totalItems || 0,
        lostRecords: response.data.totalLostRecords || 0,
        matches: response.data.totalMatches || 0
      }
    } else {
      console.error('获取统计信息失败:', response.message)
    }
  } catch (err) {
    console.error('加载统计数据失败:', err)
  }
}

const loadAdmins = async () => {
  if (!currentAdmin.value || !currentAdmin.value.isUltimate) return
  
  try {
    const response = await adminApi.getAdmins()
    if (response.success) {
      admins.value = response.data
    }
  } catch (err) {
    console.error('加载管理员列表失败:', err)
    alert('加载管理员列表失败: ' + err.message)
  }
}

const loadUsers = async () => {
  try {
    const response = await userApi.getUsers()
    if (response.success) {
      users.value = response.data
    }
  } catch (err) {
    console.error('加载用户列表失败:', err)
    alert('加载用户列表失败: ' + err.message)
  }
}

const loadItems = async () => {
  try {
    const response = await itemApi.getItems()
    if (response.success) {
      items.value = response.data
    }
  } catch (err) {
    console.error('加载物品列表失败:', err)
    alert('加载物品列表失败: ' + err.message)
  }
}

const saveAdmin = async () => {
  if (!adminForm.value.adminName || !adminForm.value.password) {
    alert('请填写管理员姓名和密码')
    return
  }

  savingAdmin.value = true
  try {
    const response = await adminApi.createAdmin({
      adminName: adminForm.value.adminName,
      password: adminForm.value.password,
      email: adminForm.value.email || undefined
    })

    if (response.success) {
      alert('管理员创建成功')
      showAdminModal.value = false
      // 重置表单
      adminForm.value = { adminName: '', password: '', email: '' }
      loadAdmins() // 重新加载管理员列表
    } else {
      alert('创建失败: ' + response.message)
    }
  } catch (err) {
    console.error('创建管理员失败:', err)
    alert('创建管理员失败: ' + err.message)
  } finally {
    savingAdmin.value = false
  }
}

const deleteAdmin = async (adminId) => {
  if (admins.value.length <= 1) {
    alert('无法删除最后一个管理员')
    return
  }

  if (!confirm('确定要删除这个管理员吗？')) {
    return
  }

  try {
    const response = await adminApi.deleteAdmin(adminId)
    if (response.success) {
      alert('管理员删除成功')
      loadAdmins() // 重新加载管理员列表
    } else {
      alert('删除失败: ' + response.message)
    }
  } catch (err) {
    console.error('删除管理员失败:', err)
    alert('删除管理员失败: ' + err.message)
  }
}

const saveUser = async () => {
  if (!userForm.value.name || !userForm.value.username) {
    alert('请填写姓名和用户名')
    return
  }

  if (!editingUser.value && !userForm.value.password) {
    alert('请填写密码')
    return
  }

  savingUser.value = true
  try {
    let response
    if (editingUser.value) {
      // 更新用户
      response = await userApi.updateUser(editingUser.value.id, {
        name: userForm.value.name,
        username: userForm.value.username,
        password: userForm.value.password || undefined,
        otherContact: userForm.value.otherContact || undefined
      })
    } else {
      // 创建用户
      response = await userApi.createUser({
        name: userForm.value.name,
        username: userForm.value.username,
        password: userForm.value.password,
        otherContact: userForm.value.otherContact || undefined
      })
    }

    if (response.success) {
      alert(editingUser.value ? '用户更新成功' : '用户创建成功')
      showUserModal.value = false
      // 重置表单
      userForm.value = { name: '', username: '', password: '', otherContact: '' }
      editingUser.value = null
      loadUsers() // 重新加载用户列表
    } else {
      alert('操作失败: ' + response.message)
    }
  } catch (err) {
    console.error('保存用户失败:', err)
    alert('保存用户失败: ' + err.message)
  } finally {
    savingUser.value = false
  }
}

const editUser = (user) => {
  editingUser.value = user
  userForm.value = {
    name: user.name,
    username: user.username,
    password: '',
    otherContact: user.otherContact || ''
  }
  showUserModal.value = true
}

const deleteUser = async (userId) => {
  if (!confirm('确定要删除这个用户吗？')) {
    return
  }

  try {
    const response = await userApi.deleteUser(userId)
    if (response.success) {
      alert('用户删除成功')
      loadUsers() // 重新加载用户列表
    } else {
      alert('删除失败: ' + response.message)
    }
  } catch (err) {
    console.error('删除用户失败:', err)
    alert('删除用户失败: ' + err.message)
  }
}

const saveItem = async () => {
  if (!itemForm.value.itemName || !itemForm.value.description || 
      !itemForm.value.location || !itemForm.value.foundTime) {
    alert('请填写所有必填项')
    return
  }

  // 分离校区和具体地点
  let foundCampusArea = '';
  let foundSpecificLocation = '';
  if (itemForm.value.location && itemForm.value.location.includes('-')) {
    const parts = itemForm.value.location.split('-');
    foundCampusArea = parts[0];
    foundSpecificLocation = parts[1];
  } else {
    foundSpecificLocation = itemForm.value.location;
  }

  savingItem.value = true
  try {
    const itemData = {
      itemName: itemForm.value.itemName,
      description: itemForm.value.description,
      foundCampusArea: foundCampusArea,
      foundSpecificLocation: foundSpecificLocation,
      foundTime: itemForm.value.foundTime,
      imageUrl: itemForm.value.imageUrl || '',
      category: itemForm.value.category
    }

    let response
    if (editingItem.value) {
      // 更新物品
      response = await itemApi.updateItem(editingItem.value.id, itemData)
    } else {
      // 创建物品
      response = await itemApi.createItem(itemData)
    }

    if (response.success) {
      alert(editingItem.value ? '物品更新成功' : '物品创建成功')
      showItemModal.value = false
      // 重置表单
      itemForm.value = {
        itemName: '',
        description: '',
        category: '',
        location: '',
        foundTime: '',
        imageUrl: ''
      }
      selectedLocationCategory.value = ''
      selectedCategory.value = ''
      editingItem.value = null
      loadItems() // 重新加载物品列表
    } else {
      alert('操作失败: ' + response.message)
    }
  } catch (err) {
    console.error('保存物品失败:', err)
    alert('保存物品失败: ' + err.message)
  } finally {
    savingItem.value = false
  }
}

const editItem = (item) => {
  editingItem.value = item
  // 构造地点信息
  const location = item.foundCampusArea && item.foundSpecificLocation ? 
    `${item.foundCampusArea}-${item.foundSpecificLocation}` : 
    (item.foundCampusArea || item.foundSpecificLocation || '')
  
  itemForm.value = {
    itemName: item.itemName,
    description: item.description,
    category: item.category || '',
    location: location,
    foundTime: item.foundTime,
    imageUrl: item.imageUrl || ''
  }
  
  // 设置选中的分类
  if (item.category) {
    // 查找对应的分类
    for (const category of categoryCategories) {
      const child = category.children.find(c => c.value === item.category)
      if (child) {
        selectedCategory.value = category.value
        break
      }
    }
  }
  
  // 设置选中的地点分类
  if (item.foundCampusArea) {
    const category = locationCategories.find(cat => cat.value === item.foundCampusArea)
    if (category) {
      selectedLocationCategory.value = category.value
    }
  }
  
  showItemModal.value = true
}

const deleteItem = async (itemId) => {
  if (!confirm('确定要删除这个物品吗？')) {
    return
  }

  try {
    const response = await itemApi.deleteItem(itemId)
    if (response.success) {
      alert('物品删除成功')
      loadItems() // 重新加载物品列表
    } else {
      alert('删除失败: ' + response.message)
    }
  } catch (err) {
    console.error('删除物品失败:', err)
    alert('删除物品失败: ' + err.message)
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
      // 处理响应
      if (response && typeof response === 'object' && response.success) {
        // 设置图片URL
        itemForm.value.imageUrl = response.data?.url || ''
        console.log('图片上传成功:', response.data?.url)
      } else {
        // 如果响应格式不符合预期
        if (response && response.url) {
          itemForm.value.imageUrl = response.url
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

const logout = async () => {
  try {
    // 清除本地存储的管理员信息
    localStorage.removeItem('admin')
    router.push('/admin/login')
  } catch (err) {
    console.error('登出失败:', err)
    localStorage.removeItem('admin')
    router.push('/admin/login')
  }
}
</script>

<style scoped>
.admin-dashboard {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.refresh-btn {
  background: #4CAF50;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
}

.refresh-btn:hover {
  background: #45a049;
}

.refresh-btn:active {
  transform: translateY(1px);
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eaeaea;
}

.dashboard-header h1 {
  color: #2c3e50;
  margin: 0;
  font-size: 1.8rem;
  font-weight: 600;
}

.logout-btn {
  background: #f1f3f4;
  color: #5f6368;
  border: 1px solid #dadce0;
  padding: 8px 16px;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
}

.logout-btn:hover {
  background: #e8eaed;
  box-shadow: 0 1px 2px rgba(0,0,0,0.1);
}

.dashboard-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: white;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  display: flex;
  align-items: center;
  gap: 15px;
  border: 1px solid #f1f3f4;
}

.stat-icon {
  font-size: 2rem;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.stat-label {
  color: #7f8c8d;
  font-size: 0.9rem;
}

.dashboard-content {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.content-section {
  background: white;
  border-radius: 10px;
  padding: 25px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  border: 1px solid #f1f3f4;
}

.content-section h2 {
  color: #2c3e50;
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 1.3rem;
  font-weight: 600;
}

.section-actions {
  margin-bottom: 20px;
  text-align: right;
}

.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
  font-size: 0.9rem;
}

.btn-primary {
  background: #1976d2;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: #1565c0;
  box-shadow: 0 2px 6px rgba(25, 118, 210, 0.3);
}

.btn-primary:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-sm {
  padding: 4px 8px;
  font-size: 0.8rem;
}

.btn-edit {
  background: #f1f3f4;
  color: #5f6368;
  margin-right: 5px;
}

.btn-edit:hover {
  background: #e8eaed;
}

.btn-danger {
  background: #ff4757;
  color: white;
}

.btn-danger:hover:not(:disabled) {
  background: #ff3742;
}

.table-container {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.data-table th {
  background-color: #f8f9fa;
  font-weight: 600;
  color: #5f6368;
}

.warning {
  color: #ff9f43;
  font-size: 0.9rem;
  margin-top: 10px;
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

.form-group input,
.form-group textarea,
.form-group select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #dadce0;
  border-radius: 6px;
  font-size: 1rem;
  transition: all 0.2s;
}

.form-group input:focus,
.form-group textarea:focus,
.form-group select:focus {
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

.location-select-group,
.category-select-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.location-select,
.category-select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #dadce0;
  border-radius: 6px;
  font-size: 1rem;
  transition: all 0.2s;
  background: white;
}

.location-select:focus,
.category-select:focus {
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

.cancel-btn,
.submit-btn {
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
  .admin-dashboard {
    padding: 15px;
  }
  
  .dashboard-header {
    flex-direction: column;
    gap: 15px;
    text-align: center;
  }
  
  .dashboard-stats {
    grid-template-columns: 1fr;
  }
  
  .modal-content {
    padding: 20px;
    margin: 20px;
  }
  
  .modal-actions {
    flex-direction: column;
  }
  
  .cancel-btn,
  .submit-btn {
    width: 100%;
  }
}
</style>