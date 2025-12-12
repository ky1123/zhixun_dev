# 校园失物招领系统部署说明

## 部署环境
- 公网IP：8.148.85.214
- 私有IP：172.18.33.160
- Java版本：OpenJDK 21
- 数据库：MySQL 8.0 (已配置好)
- Web服务器：Nginx

## 部署步骤

### 1. 上传部署文件
将以下文件上传到服务器的 `/usr/local/zhixun_pro` 目录：
- `backend/zhixun-backend.jar` - 后端应用JAR包
- `frontend/` - 前端静态文件目录
- `docker-compose.yml` - Docker编排文件
- `nginx.conf` - Nginx配置文件

### 2. 启动服务
在 `/usr/local/zhixun_pro` 目录下执行：
```bash
docker-compose up -d
```

### 3. 初始化管理员账户
首次部署需要初始化管理员账户：
```bash
# 进入后端容器
docker exec -it zhixun-backend sh

# 执行初始化命令
curl -X POST http://localhost:8088/api/admin/init-default

# 退出容器
exit
```

## 服务访问
- 前端界面：http://8.148.85.214
- 后端API：http://8.148.85.214:8088

## 管理命令
```bash
# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs backend
docker-compose logs frontend

# 停止服务
docker-compose down

# 重启服务
docker-compose restart
```