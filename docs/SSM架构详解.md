# SSM 架构详解

## 什么是 SSM？

SSM = **Spring** + **SpringMVC** + **MyBatis**

这是目前（2026年前）最流行的 Java Web 开发架构之一，也是面试的重点。虽然现在更推荐 Spring Boot，但 SSM 的核心思想仍然适用。

## 三层架构

```
┌─────────────────────────────────────────┐
│        表现层 (SpringMVC)                │  ← 处理HTTP请求
│        Controller / @RestController      │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│          业务层 (Spring)                 │  ← 业务逻辑
│          Service / @Transactional        │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│          持久层 (MyBatis)                │  ← 数据库操作
│          Mapper / XML                    │
└──────────────┬──────────────────────────┘
               │
               ▼
          PostgreSQL 数据库
```

## 各层职责

### 1. SpringMVC（表现层）

**核心概念：**
- **DispatcherServlet**：前端控制器，所有请求的入口
- **Controller**：处理请求的控制器
- **@RequestMapping**：URL 映射注解

**配置方式：** 注解驱动（现代方式）

```java
@RestController
@RequestMapping("/order")
public class OrderController {
    @Autowired
    private OrderService orderService;
    
    // GET /order/list
    @GetMapping("/list")
    public List<Order> list() {
        return orderService.findAll();
    }
    
    // POST /order/create
    @PostMapping("/create")
    public Order create(@RequestBody Order order) {
        return orderService.create(order);
    }
}
```

**SpringMVC 工作流程：**
```
1. 请求到达 DispatcherServlet
2. HandlerMapping 找到对应的 Controller
3. HandlerAdapter 调用 Controller 方法
4. Controller 返回数据
5. HttpMessageConverter 转换为 JSON
6. 返回给客户端
```

### 2. Spring（业务层）

**核心功能：**
- **IoC 容器**：管理 Bean
- **AOP**：事务、日志等切面
- **声明式事务**：@Transactional

**Service 示例：**
```java
@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private UserFeignClient userFeignClient;  // Feign 客户端
    
    @Transactional(rollbackFor = Exception.class)
    public Order create(Order order) {
        // 生成订单号
        order.setOrderNo("ORD" + System.currentTimeMillis());
        order.setStatus("PENDING");
        
        // 保存订单
        orderMapper.insert(order);
        
        return order;
    }
    
    public OrderVO getOrderDetail(Long id) {
        // 查询订单
        Order order = orderMapper.selectById(id);
        
        // 通过 Feign 调用用户服务获取用户信息
        User user = userFeignClient.getUserById(order.getUserId());
        
        // 组装返回对象
        OrderVO vo = new OrderVO();
        vo.setOrder(order);
        vo.setUser(user);
        return vo;
    }
}
```

### 3. MyBatis（持久层）

**核心概念：**
- **Mapper 接口**：定义数据库操作方法
- **XML 映射文件**：编写 SQL 语句
- **SqlSessionFactory**：MyBatis 的核心

**Mapper 接口：**
```java
@Mapper
public interface OrderMapper {
    List<Order> selectAll();
    
    Order selectById(Long id);
    
    int insert(Order order);
    
    int update(Order order);
}
```

**XML 映射文件：** `OrderMapper.xml`
```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.demo.ssm.mapper.OrderMapper">
    
    <!-- 结果映射 -->
    <resultMap id="BaseResultMap" type="com.demo.ssm.entity.Order">
        <id column="id" property="id"/>
        <result column="order_no" property="orderNo"/>
        <result column="user_id" property="userId"/>
        <result column="amount" property="amount"/>
        <result column="status" property="status"/>
        <result column="create_time" property="createTime"/>
    </resultMap>
    
    <!-- 查询所有订单 -->
    <select id="selectAll" resultMap="BaseResultMap">
        SELECT * FROM t_order ORDER BY create_time DESC
    </select>
    
    <!-- 根据ID查询 -->
    <select id="selectById" resultMap="BaseResultMap">
        SELECT * FROM t_order WHERE id = #{id}
    </select>
    
    <!-- 插入订单 -->
    <insert id="insert" useGeneratedKeys="true" keyProperty="id">
        INSERT INTO t_order (order_no, user_id, amount, status)
        VALUES (#{orderNo}, #{userId}, #{amount}, #{status})
    </insert>
</mapper>
```

## SSM vs SSH 对比

| 对比项 | SSM | SSH |
|--------|-----|-----|
| **表现层** | SpringMVC（基于 Servlet） | Struts2（基于拦截器） |
| **持久层** | MyBatis（半自动 ORM，需要写 SQL） | Hibernate（全自动 ORM，自动生成 SQL） |
| **配置方式** | 注解为主，XML 为辅 | XML 配置为主 |
| **性能** | 更好（SQL 可控） | 较差（复杂查询时 SQL 不优化） |
| **灵活性** | 高（SQL 完全可控） | 低（HQL 有限制） |
| **学习曲线** | 平缓 | 陡峭 |
| **安全性** | 好 | Struts2 漏洞多 |
| **流行度** | 主流 | 已过时 |

## SSM 的优缺点

### 优点
- **SpringMVC 轻量**：基于 Servlet，性能好
- **MyBatis 灵活**：SQL 完全可控，适合复杂查询
- **注解驱动**：配置简洁，开发效率高
- **社区活跃**：Spring 生态强大

### 缺点
- **需要写 SQL**：相比 Hibernate 开发量稍大
- **配置繁琐**：传统 SSM 需要配置多个 XML 文件（Spring Boot 解决了这个问题）

## 面试常见问题

**Q1: SpringMVC 的工作流程？**
1. 请求到达 DispatcherServlet
2. HandlerMapping 查找 Handler（Controller）
3. HandlerAdapter 执行 Handler
4. ViewResolver 解析视图（或直接返回 JSON）
5. 返回响应

**Q2: MyBatis 的 # 和 $ 的区别？**
- `#{}`: 预编译，防止 SQL 注入（推荐）
- `${}`: 字符串替换，有 SQL 注入风险

**Q3: MyBatis 一级缓存和二级缓存？**
- 一级缓存：SqlSession 级别，默认开启
- 二级缓存：Mapper 级别，需要配置

**Q4: @Transactional 的传播行为？**
- REQUIRED（默认）：有事务就加入，没有就新建
- REQUIRES_NEW：总是新建事务
- NESTED：嵌套事务
- SUPPORTS：有事务就加入，没有就非事务执行

**Q5: 为什么 SSM 比 SSH 流行？**
- SpringMVC 比 Struts2 更安全、性能更好
- MyBatis 比 Hibernate 更灵活，SQL 可控
- Spring 生态更强大（Spring Boot、Spring Cloud）
