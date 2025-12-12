# 智寻校园前端项目

## 项目简介

这是智寻校园失物招领系统的前端部分，基于 Vue 3 和 Vite 构建，提供现代化的用户界面和流畅的交互体验。

## 技术栈

- Vue.js 3.5.22
- Vite 7.1.11
- Axios
- Pinia
- Vue Router

## 功能模块

### 1. 用户界面
- 用户注册与登录
- 个人信息管理
- 失物信息发布与管理
- 拾获物品信息发布与管理
- 匹配记录查看与确认

### 2. 管理员界面
#### 普通管理员
- 系统仪表板（统计数据展示）
- 用户管理（增删改查）
- 物品管理（增删改查）
- 失物记录管理（增删改查）
- 匹配记录管理（查看和删除）

#### 终极管理员
- 所有普通管理员功能
- 管理员账户管理（添加和删除普通管理员）

### 3. 核心功能组件
- 图片上传组件
- 表单验证组件
- 导航菜单组件
- 数据表格组件
- 模态对话框组件

## 项目结构

```
src/
├── api/              # API 接口封装
├── assets/           # 静态资源文件
├── components/       # 可复用组件
├── constants/        # 常量定义
├── router/           # 路由配置
├── stores/           # 状态管理
├── utils/            # 工具函数
├── views/            # 页面视图
├── App.vue          # 根组件
└── main.js          # 入口文件
```

## 开发指南

### 环境准备
- Node.js 20+
- npm 或 yarn

### 安装依赖
```bash
npm install
```

### 开发模式运行
```bash
npm run dev
```

### 生产环境构建
```bash
npm run build
```

### 代码检查
```bash
npm run lint
```

## API 接口

所有API接口通过 `src/api` 目录下的模块进行封装：
- `userApi.js` - 用户相关接口
- `itemApi.js` - 拾获物品相关接口
- `lostRecordApi.js` - 丢失记录相关接口
- `matchApi.js` - 匹配相关接口
- `adminApi.js` - 管理员相关接口
- `fileApi.js` - 文件上传相关接口

## 路由配置

主要页面路由：
- `/` - 首页
- `/auth` - 用户登录/注册
- `/admin/login` - 管理员登录
- `/admin/dashboard` - 管理员仪表板
- `/items` - 拾获物品列表
- `/lost-records` - 丢失记录列表
- `/my-matches` - 我的匹配记录
- `/profile` - 个人资料

## 状态管理

使用 Pinia 进行状态管理：
- 用户状态管理
- 管理员状态管理
- 全局配置状态

## 样式和主题

- 使用 CSS Modules 和 Scoped CSS
- 响应式设计适配移动端
- 统一的设计风格和交互规范

## 部署说明

构建后的静态文件可以部署到任何支持静态文件托管的服务上，如：
- Nginx
- Apache
- CDN
- 云存储服务

## 浏览器兼容性

支持现代主流浏览器：
- Chrome 80+
- Firefox 75+
- Safari 14+
- Edge 80+

## 贡献指南

1. Fork 项目
2. 创建功能分支
3. 提交更改
4. 发起 Pull Request

## 许可证

MIT License

Copyright (c) 2025 智寻校园开发团队

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.