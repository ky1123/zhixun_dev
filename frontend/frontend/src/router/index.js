import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import AuthView from '../views/AuthView.vue'
import AdminAuthView from '../views/AdminAuthView.vue'
import AdminDashboard from '../views/AdminDashboard.vue'
import ItemsView from '../views/ItemsView.vue'
import LostRecordsView from '../views/LostRecordsView.vue'
import MatchesView from '../views/MatchesView.vue'
import ProfileView from '../views/ProfileView.vue'
import AdminLoginView from '../views/AdminLoginView.vue' // 导入新的统一管理员登录页面

const routes = [
  {
    path: '/',
    name: 'home',
    component: HomeView
  },
  {
    path: '/auth',
    name: 'auth',
    component: AuthView
  },
  {
    path: '/admin/login',
    name: 'admin-login',
    component: AdminLoginView, // 使用新的统一登录页面
    meta: { hideInNavigation: true }
  },
  {
    path: '/admin/dashboard',
    name: 'admin-dashboard',
    component: AdminDashboard,
    meta: { requiresAdminAuth: true }
  },
  {
    path: '/items',
    name: 'items',
    component: ItemsView,
    meta: { requiresAuth: true }
  },
  {
    path: '/lost-records',
    name: 'lost-records',
    component: LostRecordsView,
    meta: { requiresAuth: true }
  },
  {
    path: '/matches/:type/:id',
    name: 'matches',
    component: MatchesView,
    meta: { requiresAuth: true }
  },
  {
    path: '/my-matches',
    name: 'my-matches',
    component: MatchesView,
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'profile',
    component: ProfileView,
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const currentUser = localStorage.getItem('currentUser')
  const currentAdmin = localStorage.getItem('admin') // 更新为统一的admin键
  
  if (to.meta.requiresAuth && !currentUser && !currentAdmin) {
    next('/auth')
  } else if (to.meta.requiresAdminAuth && !currentAdmin) {
    next('/admin/login')
  } else {
    next()
  }
})

export default router