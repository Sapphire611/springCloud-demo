# SSH 用户服务

## 架构说明

SSH = **Struts2** + **Spring** + **Hibernate**

```
HTTP 请求
    ↓
Struts2 Filter (StrutsPrepareAndExecuteFilter)
    ↓
UserAction (表现层)
    ↓
UserService (业务层)
    ↓
UserDao (持久层)
    ↓
Hibernate SessionFactory
    ↓
PostgreSQL 数据库
```

## 技术栈

- **Struts2 2.5.33**: MVC 框架（基于 Filter）
- **Spring 5.3.x**: IoC 容器、事务管理
- **Hibernate 5.6.15**: ORM 框架（全自动）
- **Spring Boot 2.7.18**: 简化配置、内嵌 Tomcat
- **Nacos**: 服务注册与发现
- **PostgreSQL**: 数据库

## 启动步骤

### 1. 确保 Nacos 已启动

```bash
# 访问 Nacos 控制台
http://localhost:8848/nacos
```

### 2. 初始化数据库

```bash
psql -h 127.0.0.1 -p 5432 -U root -d postgres -f ../init.sql
```

### 3. 启动服务

```bash
mvn spring-boot:run
```

服务启动后会自动注册到 Nacos，端口：**8081**

## API 接口

### 查询所有用户

```bash
curl http://localhost:8081/user/list
```

### 根据ID查询用户

```bash
curl http://localhost:8081/user/getById?id=1
```

### 创建用户

```bash
curl -X POST http://localhost:8081/user/create \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "phone": "13800138000"
  }'
```

### 更新用户

```bash
curl -X POST http://localhost:8081/user/update \
  -H "Content-Type: application/json" \
  -d '{
    "id": 1,
    "email": "newemail@example.com",
    "phone": "13900139000"
  }'
```

### 删除用户

```bash
curl -X POST http://localhost:8081/user/delete?id=1
```

## 关键配置文件

| 文件 | 说明 |
|------|------|
| `pom.xml` | Maven 依赖配置 |
| `application.yml` | Spring Boot 配置（端口、数据源、Nacos） |
| `struts.xml` | Struts2 配置（Action 映射） |
| `applicationContext.xml` | Spring 配置（SessionFactory、事务） |

## 代码结构

```
src/main/java/com/demo/ssh/
├── SshUserServiceApplication.java  # 启动类
├── action/
│   └── UserAction.java             # Struts2 Action（表现层）
├── service/
│   ├── UserService.java            # Service 接口
│   └── impl/
│       └── UserServiceImpl.java    # Service 实现（业务层）
├── dao/
│   ├── UserDao.java                # DAO 接口
│   └── impl/
│       └── UserDaoImpl.java        # DAO 实现（持久层）
└── entity/
    └── User.java                   # 实体类（JPA 注解）
```

## SSH 架构特点

### 优点
- **分层清晰**：表现层、业务层、持久层职责明确
- **Hibernate 强大**：全自动 ORM，不用写 SQL
- **Spring 解耦**：依赖注入降低耦合度

### 缺点
- **Struts2 安全漏洞多**：历史上出现过多次严重漏洞
- **Hibernate 性能问题**：复杂查询时生成的 SQL 可能不优化
- **配置繁琐**：XML 配置文件多

## 面试要点

1. **Struts2 工作流程**：Filter → Interceptor → Action → Result
2. **Hibernate 一级缓存**：Session 级别，默认开启
3. **Spring 事务传播行为**：REQUIRED、REQUIRES_NEW、NESTED 等
4. **SSH vs SSM**：Struts2 vs SpringMVC，Hibernate vs MyBatis
