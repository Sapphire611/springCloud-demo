# SSM 订单服务

## 架构说明

SSM = **Spring** + **SpringMVC** + **MyBatis**

```
HTTP 请求
    ↓
DispatcherServlet (SpringMVC 前端控制器)
    ↓
OrderController (表现层)
    ↓
OrderService (业务层)
    ↓
OrderMapper (持久层)
    ↓
MyBatis + SQL
    ↓
PostgreSQL 数据库

另外：
OrderService ──Feign──► ssh-user-service (获取用户信息)
```

## 技术栈

- **SpringMVC 5.3.x**: MVC 框架（基于 DispatcherServlet）
- **Spring 5.3.x**: IoC 容器、事务管理
- **MyBatis 3.5.x**: 持久层框架（半自动 ORM）
- **Spring Boot 2.7.18**: 简化配置、内嵌 Tomcat
- **OpenFeign**: 声明式 HTTP 客户端（调用用户服务）
- **Nacos**: 服务注册与发现
- **PostgreSQL**: 数据库

## 启动步骤

### 1. 确保 Nacos 和 ssh-user-service 已启动

```bash
# Nacos 控制台
http://localhost:8848/nacos

# ssh-user-service 健康检查
curl http://localhost:8081/user/list
```

### 2. 启动服务

```bash
mvn spring-boot:run
```

服务启动后会自动注册到 Nacos，端口：**8082**

## API 接口

### 查询所有订单（包含用户信息）

```bash
curl http://localhost:8082/order/list
```

### 根据ID查询订单

```bash
curl http://localhost:8082/order/1
```

### 根据用户ID查询订单

```bash
curl http://localhost:8082/order/user/1
```

### 创建订单

```bash
curl -X POST http://localhost:8082/order/create \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "amount": 299.99}'
```

### 更新订单状态

```bash
curl -X POST http://localhost:8082/order/updateStatus \
  -H "Content-Type: application/json" \
  -d '{"id": 1, "status": "PAID"}'
```

### 删除订单

```bash
curl -X DELETE http://localhost:8082/order/1
```

## 关键配置文件

| 文件 | 说明 |
|------|------|
| `pom.xml` | Maven 依赖配置 |
| `application.yml` | Spring Boot 配置（端口、数据源、Nacos、MyBatis） |
| `mapper/OrderMapper.xml` | MyBatis SQL 映射文件 |

## 代码结构

```
src/main/java/com/demo/ssm/
├── SsmOrderServiceApplication.java     # 启动类
├── controller/
│   └── OrderController.java            # SpringMVC Controller（表现层）
├── service/
│   ├── OrderService.java               # Service 接口
│   └── impl/
│       └── OrderServiceImpl.java       # Service 实现（含 Feign 调用）
├── mapper/
│   └── OrderMapper.java                # MyBatis Mapper 接口（持久层）
├── entity/
│   └── Order.java                      # 订单实体类
├── vo/
│   └── OrderVO.java                    # 订单详情 VO（含用户信息）
└── feign/
    ├── UserFeignClient.java            # Feign 客户端接口
    └── UserFeignClientFallback.java    # 降级处理

src/main/resources/
├── application.yml                     # 配置文件
└── mapper/
    └── OrderMapper.xml                 # MyBatis SQL 映射
```

## 微服务调用说明

订单服务通过 OpenFeign 调用用户服务获取用户信息：

```
OrderServiceImpl.enrichWithUserInfo()
    ↓
UserFeignClient.getUserById(userId)
    ↓ (Feign 自动处理)
Nacos 服务发现 → 获取 ssh-user-service 实例
    ↓
HTTP GET http://ssh-user-service/user/getById?id={userId}
    ↓
返回用户信息，填充到 OrderVO
```

## 面试要点

1. **SpringMVC 工作流程**：DispatcherServlet → HandlerMapping → Controller → ViewResolver
2. **MyBatis # vs $**：`#{}` 预编译防注入，`${}` 字符串替换有风险
3. **MyBatis 缓存**：一级缓存（SqlSession 级别）、二级缓存（Mapper 级别）
4. **Feign 工作原理**：动态代理 → Nacos 服务发现 → 负载均衡 → HTTP 调用
5. **@Transactional 传播行为**：REQUIRED、REQUIRES_NEW、NESTED
