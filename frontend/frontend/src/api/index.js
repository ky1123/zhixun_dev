// 统一导出所有API
export { userApi } from './userApi'
export { itemApi } from './itemApi'
export { lostRecordApi } from './lostRecordApi'
export { matchApi } from './matchApi'
export { fileApi } from './fileApi'
export { default as adminApi } from './adminApi'

// 导出一个默认的API对象
export default {
  userApi: () => import('./userApi').then(m => m.userApi),
  itemApi: () => import('./itemApi').then(m => m.itemApi),
  lostRecordApi: () => import('./lostRecordApi').then(m => m.lostRecordApi),
  matchApi: () => import('./matchApi').then(m => m.matchApi),
  fileApi: () => import('./fileApi').then(m => m.fileApi),
  adminApi: () => import('./adminApi').then(m => m.default)
}