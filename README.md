# 智寻校园 - 校园失物招领系统

## 项目简介

智寻校园是一个基于 Spring Boot 和 Vue.js 开发的 Web 应用，旨在帮助校园内的师生快速发布和查找失物信息。系统采用前后端分离架构，提供用户友好的界面和强大的后台管理功能。

## 技术栈

### 后端
- Spring Boot 3.5.7
- Java 21
- MySQL 8.0
- Maven 3.9+
- Spring Security
- Spring Data JPA
- Hibernate

### 前端
- Vue.js 3.5.22
- Vite 7.1.11
- Axios
- Pinia
- Vue Router

## 系统功能概述

### 1. 用户系统
- **用户注册与登录**：学生和教职工可以通过手机号注册账号并登录系统
- **个人信息管理**：用户可以维护个人资料和联系方式
- **密码管理**：支持密码修改功能

### 2. 失物管理
- **发布丢失物品**：用户可以发布丢失物品信息，包括物品名称、描述、丢失时间和地点等
- **上传物品图片**：支持图片上传功能，帮助更好地描述丢失物品
- **丢失记录管理**：用户可以查看和管理自己发布的丢失记录

### 3. 拾获物品管理
- **发布拾获物品**：用户可以发布拾获物品信息
- **图片上传**：支持拾获物品图片上传
- **拾获记录管理**：用户可以查看和管理自己的拾获记录

### 4. 智能匹配系统
- **自动匹配**：系统会自动匹配相似的丢失物品和拾获物品
- **匹配推荐**：基于物品特征、时间和地点等因素进行智能匹配
- **匹配确认**：失主和拾获者可以确认匹配结果
- **归还流程**：提供完整的物品归还流程管理

### 5. 管理员系统

#### 普通管理员功能
- **用户管理**：查看、添加、编辑和删除用户信息
- **物品管理**：管理所有丢失和拾获物品记录
- **匹配记录管理**：查看和处理匹配记录
- **系统统计**：查看系统各项统计数据

#### 终极管理员功能
终极管理员拥有比普通管理员更高的权限，可以管理系统中的所有普通管理员。

**终极管理员账号信息：**
- 账号：aadmin
- 密码：123qweasdzxc

**终极管理员特有功能：**
- **管理员管理**：添加、删除普通管理员账号
- **权限控制**：管理系统权限分配
- **系统配置**：修改系统核心配置参数

### 6. 系统特色功能
- **分级地点管理**：支持校区和具体地点的两级地点管理体系
- **物品分类**：提供详细的物品分类体系
- **实时通知**：匹配成功后实时通知相关用户
- **数据统计**：提供丰富的数据统计和分析功能
- **响应式设计**：支持PC端和移动端访问

## 数据库设计

### 主要实体
1. **用户(User)**：系统用户，包括学生和教职工
2. **管理员(Admin)**：系统管理员，分为普通管理员和终极管理员
3. **丢失记录(LostRecord)**：用户发布的丢失物品信息
4. **拾获物品(Item)**：用户发布的拾获物品信息
5. **匹配记录(Match)**：系统自动生成或人工创建的匹配关系

### 关系设计
- 一个用户可以发布多个丢失记录和拾获物品
- 一个丢失记录可以与多个拾获物品匹配
- 管理员可以管理用户、物品和匹配记录

## API 接口设计

### 用户相关接口
- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `GET /api/user/me` - 获取当前用户信息
- `PUT /api/user/{id}` - 更新用户信息

### 物品相关接口
- `POST /api/item` - 创建拾获物品
- `GET /api/item/recent` - 获取最近的拾获物品
- `GET /api/item/{id}` - 获取物品详情
- `PUT /api/item/{id}` - 更新物品信息
- `DELETE /api/item/{id}` - 删除物品

### 丢失记录相关接口
- `POST /api/lost-record` - 创建丢失记录
- `GET /api/lost-record/recent` - 获取最近的丢失记录
- `GET /api/lost-record/{id}` - 获取丢失记录详情
- `PUT /api/lost-record/{id}` - 更新丢失记录
- `DELETE /api/lost-record/{id}` - 删除丢失记录

### 匹配相关接口
- `POST /api/match/auto-match/{lostRecordId}` - 为丢失记录自动匹配
- `POST /api/match/create` - 创建人工匹配
- `POST /api/match/{id}/confirm` - 确认匹配
- `GET /api/match/my` - 获取当前用户的匹配记录
- `GET /api/match/{id}` - 获取匹配详情

### 管理员相关接口
- `POST /api/admin/login` - 管理员登录
- `GET /api/admin/stats` - 获取系统统计数据
- `GET /api/admin/users` - 获取用户列表
- `POST /api/admin/users` - 创建用户
- `PUT /api/admin/users/{id}` - 更新用户
- `DELETE /api/admin/users/{id}` - 删除用户

### 终极管理员专属接口
- `POST /api/ultimateAdmin/login` - 终极管理员登录
- `GET /api/ultimateAdmin/admins` - 获取管理员列表
- `POST /api/ultimateAdmin/admins` - 创建管理员
- `DELETE /api/ultimateAdmin/admins/{id}` - 删除管理员

## 部署说明

### 开发环境部署
1. 确保已安装 Java 21、Node.js 20+ 和 MySQL 8.0
2. 导入数据库结构
3. 修改后端配置文件 `application.properties`
4. 启动后端服务: `./mvnw spring-boot:run`
5. 安装前端依赖: `cd frontend && npm install`
6. 启动前端服务: `npm run dev`

### Docker 部署（推荐）
项目支持 Docker 容器化部署，包含完整的后端、前端和数据库服务。

#### 使用内置MySQL数据库
```bash
# 克隆项目
git clone <repository-url>
cd zhixun

# 使用自动化部署脚本（Linux/macOS）
chmod +x deploy.sh
./deploy.sh

# 或者使用 Windows 批处理脚本
deploy.bat

# 或者手动部署
docker-compose up -d
```

#### 使用外部MySQL数据库
如果要使用服务器本地的MySQL数据库，请使用以下方式：
```bash
# 使用专门的docker-compose文件
docker-compose -f docker-compose-no-mysql.yml up -d
```

## 项目结构

```
zhixun/
├── backend/          # 后端代码
│   └── demo/
├── frontend/         # 前端代码
│   └── frontend/
├── docker-compose.yml # Docker 编排文件（包含MySQL）
├── docker-compose-no-mysql.yml # Docker 编排文件（不包含MySQL，使用外部数据库）
├── deploy.sh          # Linux/macOS 部署脚本
├── deploy.bat         # Windows 部署脚本
└── DOCKER_DEPLOYMENT_GUIDE.md # Docker 部署指南
```

## 安全特性
- **密码加密**：用户密码采用安全加密存储
- **会话管理**：完善的会话管理和超时机制
- **权限控制**：基于角色的访问控制(RBAC)
- **输入验证**：严格的输入数据验证和过滤
- **SQL注入防护**：使用ORM框架防止SQL注入攻击
- **跨站脚本防护**：前端和后端双重XSS防护

## 性能优化
- **数据库索引**：合理设计数据库索引提高查询性能
- **缓存机制**：使用缓存减少数据库访问压力
- **连接池**：数据库连接池优化
- **异步处理**：耗时操作异步处理
- **图片压缩**：上传图片自动压缩优化

## 维护和监控
- **日志记录**：完整的操作日志和错误日志记录
- **健康检查**：系统健康状态监控
- **性能监控**：关键接口性能监控
- **异常告警**：系统异常自动告警机制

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