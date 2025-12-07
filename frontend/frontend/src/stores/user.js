import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const currentUser = ref(null)
  const currentAdmin = ref(null)
  
  // 用户是否已登录
  const isLoggedIn = computed(() => !!currentUser.value)
  
  // 管理员是否已登录
  const isAdminLoggedIn = computed(() => !!currentAdmin.value)
  
  // 设置当前用户
  function setCurrentUser(user) {
    currentUser.value = user
    // 同时保存到localStorage
    if (user) {
      localStorage.setItem('currentUser', JSON.stringify(user))
    } else {
      localStorage.removeItem('currentUser')
    }
  }
  
  // 设置当前管理员
  function setCurrentAdmin(admin) {
    currentAdmin.value = admin
    // 同时保存到localStorage
    if (admin) {
      localStorage.setItem('currentAdmin', JSON.stringify(admin))
    } else {
      localStorage.removeItem('currentAdmin')
    }
  }
  
  // 从localStorage恢复用户状态
  function restoreUserState() {
    try {
      const userStr = localStorage.getItem('currentUser')
      if (userStr) {
        currentUser.value = JSON.parse(userStr)
      }
      
      const adminStr = localStorage.getItem('currentAdmin')
      if (adminStr) {
        currentAdmin.value = JSON.parse(adminStr)
      }
    } catch (e) {
      console.error('恢复用户状态失败:', e)
      // 清除无效的存储数据
      localStorage.removeItem('currentUser')
      localStorage.removeItem('currentAdmin')
    }
  }
  
  // 用户登出
  function logout() {
    currentUser.value = null
    localStorage.removeItem('currentUser')
  }
  
  // 管理员登出
  function adminLogout() {
    currentAdmin.value = null
    localStorage.removeItem('currentAdmin')
  }
  
  return {
    currentUser,
    currentAdmin,
    isLoggedIn,
    isAdminLoggedIn,
    setCurrentUser,
    setCurrentAdmin,
    restoreUserState,
    logout,
    adminLogout
  }
})