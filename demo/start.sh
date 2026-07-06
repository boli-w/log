
if docker ps > /dev/null 2>&1; then
    echo "Docker已启动"
else
    echo "Docker未启动"
    exit 1
fi

# 启动依赖服务
echo "启动依赖服务..."
docker-compose up -d

echo "等待服务启动..."
sleep 10

# 启动应用
echo "启动日志系统..."
mvn spring-boot:run