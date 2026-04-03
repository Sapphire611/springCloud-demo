# CLAUDE.md — Spring Cloud 微服务学习项目

## 项目概览

这是一个 Spring Cloud 微服务学习项目，包含两个服务：

| 服务 | 架构 | 端口 | 数据表 |
|------|------|------|--------|
| `ssh-user-service` | SSH（Struts2 + Spring + Hibernate） | 8081 | `t_user` |
| `ssm-order-service` | SSM（Spring + SpringMVC + MyBatis） | 8082 | `t_order` |

**注册中心：** Nacos 3.x（服务注册端口 8848，控制台端口 8080）  
**数据库：** PostgreSQL 15，默认库 `postgres`，用户 `root`，密码 `123456`  
**Java：** JDK 8，Maven 3.x  
**服务发现：** Nacos Discovery  
**服务调用：** OpenFeign（ssm-order-service 通过 Feign 调用 ssh-user-service）

---

## 启动方式

详细说明见 `docs/项目启动指南.md`，快速参考如下：

### 推荐：Docker Compose 启动基础设施 + 本地跑服务

```bash
# 1. 启动 PostgreSQL + Nacos
docker-compose up -d

# 2. 终端1：启动用户服务
cd ssh-user-service && mvn spring-boot:run

# 3. 终端2：启动订单服务
cd ssm-order-service && mvn spring-boot:run
```

> `init.sql` 通过 Docker volume 挂载，PostgreSQL 首次启动时自动执行，无需手动初始化。

### 备用：手动启动 Nacos

```bash
# 本机 Nacos 路径
C:\Users\liuliyi\ai-infra\nacos\standalone\nacos-3.2.1-2026.03.30\bin\startup.cmd -m standalone
```

### 打包运行

```bash
mvn clean package -DskipTests
java -jar target/ssh-user-service-1.0.0.jar
java -jar target/ssm-order-service-1.0.0.jar
```

---

## 关键配置

两个服务的 `application.yml` 中数据库和 Nacos 地址默认指向 `127.0.0.1`。  
如果在全容器化模式（方式三）下运行，需改为容器服务名（`postgres`、`nacos`）。

---

## 验证接口

```bash
# 用户服务
curl http://localhost:8081/user/list
curl -X POST http://localhost:8081/user/create \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","phone":"13800138001"}'

# 订单服务（跨服务 Feign 调用）
curl http://localhost:8082/order/list
curl -X POST http://localhost:8082/order/create \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"amount":199.99}'

# Nacos 控制台
open http://localhost:8080  # 账号/密码: nacos/nacos
```

---

## 目录结构

```
springCloud-demo/
├── CLAUDE.md                   # 本文件
├── docker-compose.yml          # 基础设施（PostgreSQL + Nacos）
├── init.sql                    # 数据库初始化（t_user + t_order + 测试数据）
├── README.md                   # 项目说明
├── docs/
│   ├── 项目启动指南.md          # 三种启动方式详解
│   ├── SSH架构详解.md           # Struts2+Spring+Hibernate
│   ├── SSM架构详解.md           # Spring+SpringMVC+MyBatis
│   └── 微服务调用流程.md        # Nacos + Feign 调用链路
├── ssh-user-service/           # 用户服务（SSH架构）
│   ├── pom.xml
│   └── src/main/resources/
│       ├── application.yml     # 端口 8081，Nacos/PostgreSQL 配置
│       ├── applicationContext.xml
│       └── struts.xml
└── ssm-order-service/          # 订单服务（SSM架构）
    ├── pom.xml
    └── src/main/resources/
        ├── application.yml     # 端口 8082，Nacos/PostgreSQL 配置
        └── mapper/OrderMapper.xml
```

---

## 常用排查

```bash
# 端口占用
netstat -ano | findstr :8081
netstat -ano | findstr :8848
taskkill /F /PID <PID>

# Docker
docker-compose ps
docker-compose logs -f nacos
docker-compose down
```
