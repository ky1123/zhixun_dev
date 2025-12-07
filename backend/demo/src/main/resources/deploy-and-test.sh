#!/bin/bash

# 智寻校园 - 部署和测试脚本
# 用于在服务器上快速部署和测试应用

echo "=========================================="
echo "  智寻校园 - 部署和测试脚本"
echo "=========================================="

# 检查是否在正确的目录
if [ ! -f "pom.xml" ]; then
    echo "错误：请在后端项目根目录运行此脚本"
    exit 1
fi

echo "1. 构建项目..."
./mvnw clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "错误：项目构建失败"
    exit 1
fi

echo "2. 复制JAR文件到部署目录..."
mkdir -p /usr/local/zhixun
cp target/demo-0.0.1-SNAPSHOT.jar /usr/local/zhixun/

echo "3. 创建上传目录..."
mkdir -p /usr/local/zhixun/uploads

echo "4. 启动后端服务..."
cd /usr/local/zhixun

# 启动后端服务
java -jar demo-0.0.1-SNAPSHOT.jar \
  --spring.profiles.active=prod \
  --DB_URL=jdbc:mysql://localhost:3306/campus_found?useSSL=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8 \
  --DB_USERNAME=campus_user \
  --DB_PASSWORD=123qweasdzxc \
  --file.upload.path=/usr/local/zhixun/uploads &

BACKEND_PID=$!

echo "后端服务已启动，PID: $BACKEND_PID"

echo "5. 等待服务启动..."
sleep 30

echo "6. 测试API..."
curl -X POST http://localhost:8088/api/admin/init-default
echo ""
curl -X POST http://localhost:8088/api/admin/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
echo ""

echo "7. 部署完成！"
echo ""
echo "服务信息："
echo "  后端服务: http://localhost:8088"
echo "  API测试: curl -X POST http://localhost:8088/api/admin/login -H \"Content-Type: application/json\" -d '{\"username\":\"admin\",\"password\":\"admin123\"}'"
echo ""
echo "要停止服务，请运行: kill $BACKEND_PID"