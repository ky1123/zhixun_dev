# 校园失物招领系统 (智寻校园)

## 项目简介

校园失物招领系统是一个基于 Spring Boot 和 Vue.js 开发的 Web 应用，旨在帮助校园内的师生快速发布和查找失物信息。

## 技术栈

### 后端
- Spring Boot 3.5.7
- Java 21
- MySQL 8.0
- Maven 3.9+

### 前端
- Vue.js 3.5.22
- Vite 7.1.11
- Axios
- Pinia

## 快速开始

### 开发环境部署

1. 确保已安装 Java 21、Node.js 20+ 和 MySQL 8.0
2. 导入数据库结构
3. 修改后端配置文件 `application.properties`
4. 启动后端服务: `./mvnw spring-boot:run`
5. 安装前端依赖: `cd frontend && npm install`
6. 启动前端服务: `npm run dev`

### Docker 部署（推荐）

项目支持 Docker 容器化部署，包含完整的后端、前端和数据库服务。

#### 部署步骤

##### 使用内置MySQL数据库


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

##### 使用外部MySQL数据库

如果要使用服务器本地的MySQL数据库，请使用以下方式：

```bash
# 使用专门的docker-compose文件
docker-compose -f docker-compose-no-mysql.yml up -d
```

请确保您的MySQL数据库已正确配置，并且可以从Docker容器访问。

更多详细信息请参考 [Docker 部署指南](DOCKER_DEPLOYMENT_GUIDE.md)。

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

## 功能特性

- 用户注册与登录
- 失物信息发布与管理
- 招领信息匹配
- 图片上传
- 管理员后台管理

## 文档

- [前端部署指南](frontend/frontend/FRONTEND_DEPLOYMENT_GUIDE.md)
- [Docker 部署指南](DOCKER_DEPLOYMENT_GUIDE.md)

## 许可证

MIT License