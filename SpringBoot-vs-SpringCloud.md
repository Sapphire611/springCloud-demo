# Spring Boot vs Spring Cloud 详解

> 基于本项目（ssh-user-service + ssm-order-service）的实际代码说明

---

## 一、核心概念区别

| 维度 | Spring Boot | Spring Cloud |
|------|-------------|--------------|
| 定位 | **单体应用框架** | **微服务治理框架** |
| 解决的问题 | 简化 Spring 配置和部署 | 解决分布式系统的通信、治理问题 |
| 依赖关系 | 独立存在 | **必须基于 Spring Boot** |
| 运行粒度 | 单个应用 | 多个服务协同 |
| 典型功能 | 自动配置、内嵌Tomcat、Starter | 服务发现、负载均衡、服务调用、配置中心 |

**一句话总结：**
- Spring Boot 负责让**单个服务**能独立运行
- Spring Cloud 负责让**多个服务**能协同工作

---

## 二、在本项目中的体现

### 项目结构

```
springCloud-demo/
├── ssh-user-service    # 用户服务（端口 8081）
└── ssm-order-service   # 订单服务（端口 8082）
```

两个服务**都使用 Spring Boot**作为基础，再通过 **Spring Cloud** 实现相互通信。

### Spring Boot 提供的能力（每个服务独立享有）

1. **内嵌 Tomcat**：直接 `java -jar` 启动，无需外部服务器
2. **自动配置**：`@SpringBootApplication` 一个注解搞定
3. **application.yml**：统一管理端口、数据库等配置

```java
// ssm-order-service: SsmOrderServiceApplication.java
@SpringBootApplication   // ← Spring Boot：自动配置
@EnableDiscoveryClient   // ← Spring Cloud：服务注册
@EnableFeignClients      // ← Spring Cloud：启用远程调用
public class SsmOrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(SsmOrderServiceApplication.class, args);
    }
}
```

### Spring Cloud 提供的能力（服务间协作）

1. **Nacos 服务注册**：两个服务启动后自动注册到 Nacos
2. **Nacos 服务发现**：订单服务通过服务名找到用户服务的地址
3. **OpenFeign**：订单服务像调用本地方法一样调用用户服务
4. **LoadBalancer**：多实例时自动负载均衡

---

## 三、服务调用方式详解

### 3.1 调用链路图

```
HTTP 请求
    │
    ▼
ssm-order-service（OrderController）
    │
    │  orderService.findAll()
    ▼
OrderServiceImpl
    │
    │  userFeignClient.getUserById(userId)  ← Feign 调用
    ▼
[Spring Cloud 处理层]
    │  1. 从 Nacos 查询 ssh-user-service 的实例列表
    │  2. LoadBalancer 选择一个实例（如 localhost:8081）
    │  3. 发起 HTTP GET /user/getById?id=xxx
    ▼
ssh-user-service（UserAction.getById()）
    │
    ▼
返回 JSON 响应 → 反序列化 → 组装 OrderVO → 返回给调用方
```

### 3.2 OpenFeign 声明式调用

OpenFeign 是 Spring Cloud 提供的**声明式 HTTP 客户端**，核心思想：
> 定义一个接口 + 注解 = 自动生成 HTTP 调用代码

```java
// ssm-order-service: UserFeignClient.java
@FeignClient(
    name = "ssh-user-service",           // ← Nacos 中注册的服务名
    fallback = UserFeignClientFallback.class  // ← 降级处理
)
public interface UserFeignClient {

    // 这个方法调用时，实际发出 HTTP GET localhost:8081/user/list
    @GetMapping("/user/list")
    Map<String, Object> getAllUsers();

    // 这个方法调用时，实际发出 HTTP GET localhost:8081/user/getById?id=1
    @GetMapping("/user/getById")
    Map<String, Object> getUserById(@RequestParam("id") Long id);
}
```

**使用时完全像调本地方法：**

```java
// ssm-order-service: OrderServiceImpl.java
@Autowired
private UserFeignClient userFeignClient;  // 注入接口，Spring 自动生成代理

// 调用时看不到任何 HTTP 细节
Map<String, Object> userResponse = userFeignClient.getUserById(order.getUserId());
```

### 3.3 Feign vs 传统 RestTemplate 对比

**RestTemplate（命令式，旧方式）：**
```java
// 需要手动拼 URL、手动处理响应
String url = "http://ssh-user-service/user/getById?id=" + userId;
ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
Map<String, Object> result = response.getBody();
```

**OpenFeign（声明式，本项目使用）：**
```java
// 只需调用接口方法，URL 拼接、HTTP 发送全部自动完成
Map<String, Object> result = userFeignClient.getUserById(userId);
```

| 对比项 | RestTemplate | OpenFeign |
|--------|-------------|-----------|
| 代码风格 | 命令式（手写 URL） | 声明式（接口注解） |
| 可读性 | 低 | 高 |
| 负载均衡 | 需手动配合 @LoadBalanced | 自动集成 |
| 降级处理 | 需手动 try-catch | fallback 接口 |
| 适用场景 | 简单临时调用 | 服务间固定调用 |

---

## 四、服务注册与发现（Nacos）

### 4.1 流程

```
服务启动
   │
   │  @EnableDiscoveryClient
   ▼
向 Nacos 注册（发送心跳）
   注册信息：服务名、IP、端口、健康状态

服务调用时
   │
   │  Feign 拦截到调用
   ▼
向 Nacos 查询 "ssh-user-service" 的实例列表
   ▼
LoadBalancer 选一个健康实例
   ▼
发起真实 HTTP 请求
```

### 4.2 配置示例

```yaml
# ssh-user-service: application.yml
spring:
  application:
    name: ssh-user-service      # ← 注册到 Nacos 的服务名
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848  # ← Nacos 地址
```

```yaml
# ssm-order-service: application.yml
spring:
  application:
    name: ssm-order-service
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
```

Feign 中的 `name = "ssh-user-service"` 与上面的 `spring.application.name` 必须一致。

---

## 五、服务降级（Fallback）

当 `ssh-user-service` 宕机或超时，不能让整个系统崩溃，这就是**服务降级**。

```java
// ssm-order-service: UserFeignClientFallback.java
@Component
public class UserFeignClientFallback implements UserFeignClient {

    @Override
    public Map<String, Object> getUserById(Long id) {
        // ssh-user-service 不可用时，返回默认值而不是抛异常
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("code", 500);
        fallback.put("message", "用户服务暂时不可用");

        Map<String, Object> defaultUser = new HashMap<>();
        defaultUser.put("username", "未知用户");
        defaultUser.put("email", "unknown@example.com");
        fallback.put("data", defaultUser);
        return fallback;
    }
}
```

**效果：** 用户服务挂掉时，查订单仍然能返回数据，只是用户信息显示"未知用户"，而不是报 500 错误。

---

## 六、SSH 服务与 SSM 服务的控制层区别

### SSH（Struts2）的请求处理方式

```java
// ssh-user-service: UserAction.java
// Struts2 基于 Filter，通过 struts.xml 配置路由
@Controller("userAction")
@Scope("prototype")  // 每次请求新建实例（Struts2 要求）
public class UserAction extends ActionSupport {

    private Object result;  // JSON 插件自动序列化 getResult() 的返回值

    public String list() {       // 方法名对应路由，返回 "success" 字符串
        List<User> users = userService.findAll();
        result = buildSuccess(users);
        return SUCCESS;          // 返回的是视图名，不是 HTTP 响应
    }

    public Object getResult() { return result; }  // JSON 插件通过 getter 取数据
}
```

### SSM（SpringMVC）的请求处理方式

```java
// ssm-order-service: OrderController.java
// SpringMVC 基于 DispatcherServlet，通过注解配置路由
@RestController
@RequestMapping("/order")
public class OrderController {

    @GetMapping("/list")
    public Map<String, Object> list() {   // 直接返回数据，自动序列化为 JSON
        List<OrderVO> orders = orderService.findAll();
        return buildSuccess(orders);
    }
}
```

| 对比项 | Struts2（SSH） | SpringMVC（SSM） |
|--------|--------------|----------------|
| 拦截机制 | Filter（过滤器） | DispatcherServlet（前端控制器） |
| 路由配置 | struts.xml | `@RequestMapping` 注解 |
| 实例创建 | 每次请求新建（prototype） | 单例（singleton） |
| 返回值 | 返回视图名字符串 | 直接返回数据对象 |
| JSON 输出 | 需要 JSON 插件 + getter | `@RestController` 自动处理 |
| 现状 | 逐渐被淘汰 | 主流选择 |

---

## 七、总结：层次关系

```
┌─────────────────────────────────────────────┐
│              Spring Cloud                    │
│   Nacos | OpenFeign | LoadBalancer | ...     │
│   负责：服务间如何发现、调用、容错           │
│                                              │
│   ┌────────────────┐  ┌────────────────────┐ │
│   │  Spring Boot   │  │    Spring Boot     │ │
│   │ ssh-user-svc  │  │  ssm-order-svc    │ │
│   │ 端口:8081      │  │  端口:8082         │ │
│   │ Struts2+HIB   │  │  MVC+MyBatis      │ │
│   └────────────────┘  └────────────────────┘ │
│   负责：单个服务独立启动、配置、运行          │
└─────────────────────────────────────────────┘
```

- **Spring Boot** = 让每个服务能独立运行的"地基"
- **Spring Cloud** = 让多个服务能协同工作的"网络层"
- 两者不是替代关系，而是**叠加关系**：先有 Boot，再有 Cloud
