import './assets/main.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'

// 创建Vue应用
const app = createApp(App)

// 使用Pinia状态管理
const pinia = createPinia()

// 使用Vue Router
app.use(pinia)
app.use(router)

// 挂载应用
app.mount('#app')