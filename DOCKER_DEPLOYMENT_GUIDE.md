# Docker 部署指南

## 部署概述

本文档详细说明如何使用 Docker 部署校园失物招领系统，包括后端服务、前端应用和数据库。

项目支持两种部署模式：
1. 完整部署：包含后端、前端和MySQL数据库容器
2. 外部数据库部署：仅包含后端和前端容器，使用外部MySQL数据库

## 环境准备

### 1. 安装 Docker

确保已在目标服务器上安装 Docker 和 Docker Compose：

```bash
# Ubuntu/Debian
sudo apt update
sudo apt install docker.io docker-compose

# CentOS/RHEL
sudo yum install docker docker-compose

# Windows/macOS
下载并安装 Docker Desktop
```

### 2. 启动 Docker 服务

```bash
# Linux
sudo systemctl start docker
sudo systemctl enable docker

# Windows/macOS
启动 Docker Desktop 应用
```

## 部署步骤

### 1. 克隆项目代码

```bash
git clone <repository-url>
cd zhixun
```

### 2. 使用部署脚本（推荐）

项目提供了自动化部署脚本，可以简化部署过程：

```bash
# Linux/macOS
chmod +x deploy.sh
./deploy.sh

# Windows
deploy.bat
```

### 3. 手动部署

#### 完整部署（包含数据库）

```bash
# 在项目根目录执行
docker-compose up -d
```

该命令会自动：
1. 构建后端 Spring Boot 应用镜像
2. 构建前端 Vue 应用镜像
3. 启动 MySQL 数据库容器
4. 启动后端服务容器
5. 启动前端服务容器

#### 外部数据库部署（不包含数据库）

如果您希望使用服务器本地的MySQL数据库，请使用以下方式：

```bash
# 在项目根目录执行
docker-compose -f docker-compose-no-mysql.yml up -d
```

该命令会自动：
1. 构建后端 Spring Boot 应用镜像
2. 构建前端 Vue 应用镜像
3. 启动后端服务容器（连接到外部MySQL数据库）
4. 启动前端服务容器

请确保您的外部MySQL数据库已正确配置：
- 数据库名称：campus_found
- 用户名：campus_user
- 密码：123qweasdzxc
- 确保数据库可以从Docker容器访问

### 4. 初始化数据库

首次部署时，需要初始化管理员账户。如果使用部署脚本，这一步会自动完成。

手动初始化：

```bash
# 进入后端容器
docker exec -it zhixun-backend sh

# 执行初始化命令
curl -X POST http://localhost:8088/api/admin/init-default

# 退出容器
exit
```

注意：当使用外部数据库部署时，请确保您的MySQL数据库已经创建了[campus_found]数据库，并且[campus_user]用户具有相应的权限。

### 5. 访问应用

- 前端界面：http://localhost
- 后端 API：http://localhost:8088
- 数据库：localhost:3306

## 优化升级同步

### 1. 后端服务升级

```bash
# 拉取最新代码
git pull

# 重新构建并启动后端服务
docker-compose build backend
docker-compose up -d backend
```

### 2. 前端应用升级

```bash
# 拉取最新代码
git pull

# 重新构建并启动前端服务
docker-compose build frontend
docker-compose up -d frontend
```

### 3. 数据库迁移

如果数据库结构有变更，需要执行迁移脚本：

```bash
# 进入后端容器
docker exec -it zhixun-backend sh

# 执行数据库迁移命令（如果有）
# java -jar target/demo-0.0.1-SNAPSHOT.jar --spring.jpa.hibernate.ddl-auto=update

# 退出容器
exit
```

### 4. 一键升级所有服务

```bash
# 拉取最新代码
git pull

# 重建所有服务镜像
docker-compose build

# 重启所有服务
docker-compose up -d
```

## 常用管理命令

### 查看服务状态

```bash
# 查看所有服务状态
docker-compose ps

# 查看特定服务日志
docker-compose logs backend
docker-compose logs frontend
docker-compose logs db
```

### 停止和启动服务

```bash
# 停止所有服务
docker-compose down

# 启动所有服务
docker-compose up -d

# 重启特定服务
docker-compose restart backend
```

### 数据备份与恢复

```bash
# 备份数据库
docker exec zhixun-db mysqldump -u campus_user -p123qweasdzxc campus_found > backup.sql

# 恢复数据库
docker exec -i zhixun-db mysql -u campus_user -p123qweasdzxc campus_found < backup.sql
```

## 故障排除

### 1. 服务无法启动

```bash
# 查看详细日志
docker-compose logs

# 检查容器状态
docker-compose ps
```

### 2. 数据库连接失败

检查 docker-compose.yml 中的数据库连接配置是否正确。

### 3. 前端页面空白

检查前端构建是否成功，以及 Nginx 配置是否正确。

## 性能优化建议

1. **资源限制**：为容器设置适当的内存和 CPU 限制
2. **数据库优化**：定期清理无用数据，优化查询语句
3. **缓存策略**：合理使用 Redis 等缓存技术
4. **负载均衡**：在高并发场景下考虑使用负载均衡器

## 安全建议

1. **修改默认密码**：部署前务必修改数据库和管理员账户的默认密码
2. **HTTPS 配置**：在生产环境中启用 HTTPS
3. **防火墙设置**：只开放必要的端口
4. **定期更新**：定期更新基础镜像和依赖包