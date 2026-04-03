# Spring Cloud 微服务学习项目

## 项目简介

本项目是一个用于学习和面试准备的 Spring Cloud 微服务示例项目，包含两种经典 Java Web 架构：

| 服务 | 架构 | 端口 | 职责 |
|------|------|------|------|
| ssh-user-service | SSH（Struts2+Spring+Hibernate） | 8081 | 用户管理 |
| ssm-order-service | SSM（Spring+SpringMVC+MyBatis） | 8082 | 订单管理 |

## 技术栈总览

```
注册中心:  Nacos 3.2.1
服务调用:  OpenFeign
数据库:    PostgreSQL
构建工具:  Maven 3.x
Java版本:  JDK 8+
```

## 架构图

```
┌─────────────────────────────────────────────────────┐
│                    Nacos 注册中心                     │
│                  localhost:8848                       │
└──────────────┬──────────────────┬───────────────────┘
               │ 注册/发现         │ 注册/发现
               ▼                  ▼
┌──────────────────────┐  ┌──────────────────────────┐
│   ssh-user-service   │  │   ssm-order-service      │
│   (SSH架构)          │◄─┤   (SSM架构)              │
│   端口: 8081         │  │   端口: 8082             │
│                      │  │   通过Feign调用用户服务   │
│ Struts2 (Action)     │  │ SpringMVC (Controller)   │
│ Spring  (Service)    │  │ Spring    (Service)      │
│ Hibernate (DAO)      │  │ MyBatis   (Mapper)       │
└──────────┬───────────┘  └────────────┬─────────────┘
           │                           │
           ▼                           ▼
┌─────────────────────────────────────────────────────┐
│              PostgreSQL 数据库                        │
│         jdbc:postgresql://127.0.0.1:5432/postgres    │
│         t_user 表          t_order 表                │
└─────────────────────────────────────────────────────┘
```

## 快速启动

### 1. 准备数据库

确保 PostgreSQL 已启动，执行初始化脚本：

```bash
psql -h 127.0.0.1 -p 5432 -U root -d postgres -f init.sql
```

### 2. 启动 Nacos

下载 Nacos：https://nacos.io/download/nacos-server/

已安装到 `C:\Users\liuliyi\ai-infra\nacos\standalone\nacos-3.2.1-2026.03.30`

```bash
# 启动 Nacos（Standalone 模式）
! C:\Users\liuliyi\ai-infra\nacos\standalone\nacos-3.2.1-2026.03.30\bin\startup.cmd -m standalone
```

访问 Nacos 控制台：http://localhost:8080（默认账号密码：nacos/nacos）
> 注意：服务注册端口仍是 8848，控制台管理界面端口是 8080

### MVN 安装

- Step 1：下载 Maven

  访问：https://maven.apache.org/download.cgi

  下载 apache-maven-3.9.14-bin.zip（Binary zip archive）

- Step 2：解压到固定目录，推荐：

  C:\Program Files\apache-maven-3.9.14

- Step 3：设置环境变量（在终端输入，临时生效）

  ! $env:MAVEN_HOME = "C:\Program Files\apache-maven-3.9.14"
  ! $env:Path = "$env:MAVEN_HOME\bin;$env:Path"

- Step 4：验证

  ! mvn -version

  ---
  永久配置（推荐，避免每次都设置）：

  Win + S 搜索 "编辑系统环境变量" → 系统变量 → 新建：
  - 变量名：MAVEN_HOME
  - 变量值：C:\Program Files\apache-maven-3.9.14

  然后找到 Path 变量 → 编辑 → 新建 → 输入 %MAVEN_HOME%\bin

  重启终端后 mvn 就能直接使用了。


### Tips: 

```bash
netstat -ano | findstr :8081
taskkill /F /PID 12345

docker run --name postgres -e POSTGRES_DB=admin_dashboard -e POSTGRES_USER=root -e POSTGRES_PASSWORD=123456 -p 5432:5432 -d postgres:15

```

### 3. 启动 ssh-user-service

```bash
cd ssh-user-service
mvn spring-boot:run
# 或打包后运行
mvn clean package -DskipTests
java -jar target/ssh-user-service-1.0.0.jar
```

### 4. 启动 ssm-order-service

```bash
cd ssm-order-service
mvn spring-boot:run
```

### 5. 验证服务

```bash
# 查询所有用户
curl http://localhost:8081/user/list

# 创建用户
curl -X POST http://localhost:8081/user/create \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","phone":"13800138001"}'

# 查询所有订单（包含用户信息，通过Feign跨服务获取）
curl http://localhost:8082/order/list

# 创建订单
curl -X POST http://localhost:8082/order/create \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"amount":199.99}'
```

## 目录结构

```
springCloud-demo/
├── init.sql                  # 数据库初始化脚本
├── README.md                 # 本文件
├── docs/
│   ├── SSH架构详解.md         # SSH架构说明
│   ├── SSM架构详解.md         # SSM架构说明
│   └── 微服务调用流程.md      # Feign调用说明
├── ssh-user-service/         # SSH架构用户服务
│   ├── pom.xml
│   └── src/
└── ssm-order-service/        # SSM架构订单服务
    ├── pom.xml
    └── src/
```

## 面试要点

- **SSH vs SSM**：见 `docs/SSH架构详解.md` 和 `docs/SSM架构详解.md`
- **微服务调用**：见 `docs/微服务调用流程.md`
- **Nacos vs Eureka**：Nacos 同时支持注册中心+配置中心，支持 AP/CP 切换；Eureka 仅注册中心，AP 模式
- **Feign vs RestTemplate**：Feign 声明式调用，代码更简洁；RestTemplate 命令式，更灵活
