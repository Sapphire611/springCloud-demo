# SSH 架构详解

## 什么是 SSH？

SSH = **Struts2** + **Spring** + **Hibernate**

这是 2010 年左右非常流行的 Java Web 开发架构，虽然现在已经不是主流，但在面试中仍然会被问到。

## 三层架构

```
┌─────────────────────────────────────────┐
│          表现层 (Struts2)                │  ← 处理HTTP请求
│          Action / Interceptor            │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│          业务层 (Spring)                 │  ← 业务逻辑
│          Service / Transaction           │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│          持久层 (Hibernate)              │  ← 数据库操作
│          DAO / SessionFactory            │
└──────────────┬──────────────────────────┘
               │
               ▼
          PostgreSQL 数据库
```

## 各层职责

### 1. Struts2（表现层）

**核心概念：**
- **Action**：处理请求的控制器类
- **Interceptor**：拦截器，类似 Spring MVC 的拦截器
- **Result**：视图结果（JSON、JSP 等）

**配置文件：** `struts.xml`

```xml
<struts>
    <package name="user" extends="struts-default">
        <action name="user/*" class="userAction" method="{1}">
            <result type="json">
                <param name="root">result</param>
            </result>
        </action>
    </package>
</struts>
```

**Action 示例：**
```java
public class UserAction extends ActionSupport {
    @Autowired
    private UserService userService;
    
    private Object result;  // 返回给前端的数据
    
    // 动态方法：/user/list 会调用这个方法
    public String list() {
        result = userService.findAll();
        return SUCCESS;
    }
}
```

### 2. Spring（业务层）

**核心功能：**
- **IoC 容器**：管理 Bean 的生命周期
- **AOP**：事务管理、日志等切面
- **依赖注入**：通过 @Autowired 注入依赖

**配置文件：** `applicationContext.xml`

```xml
<!-- 扫描组件 -->
<context:component-scan base-package="com.demo.ssh"/>

<!-- 事务管理器 -->
<bean id="transactionManager" 
      class="org.springframework.orm.hibernate5.HibernateTransactionManager">
    <property name="sessionFactory" ref="sessionFactory"/>
</bean>

<!-- 启用注解事务 -->
<tx:annotation-driven transaction-manager="transactionManager"/>
```

**Service 示例：**
```java
@Service
@Transactional  // 声明式事务
public class UserServiceImpl implements UserService {
    @Autowired
    private UserDao userDao;
    
    public List<User> findAll() {
        return userDao.findAll();
    }
}
```

### 3. Hibernate（持久层）

**核心概念：**
- **ORM**：对象关系映射，自动生成 SQL
- **SessionFactory**：Hibernate 的核心，管理数据库连接
- **HQL**：Hibernate 查询语言（类似 SQL）

**配置文件：** `hibernate.cfg.xml`

```xml
<hibernate-configuration>
    <session-factory>
        <property name="hibernate.dialect">
            org.hibernate.dialect.PostgreSQLDialect
        </property>
        <property name="hibernate.show_sql">true</property>
        <property name="hibernate.format_sql">true</property>
        
        <!-- 实体类映射 -->
        <mapping class="com.demo.ssh.entity.User"/>
    </session-factory>
</hibernate-configuration>
```

**DAO 示例：**
```java
@Repository
public class UserDaoImpl implements UserDao {
    @Autowired
    private SessionFactory sessionFactory;
    
    public List<User> findAll() {
        Session session = sessionFactory.getCurrentSession();
        return session.createQuery("from User", User.class).list();
    }
}
```

## SSH 的优缺点

### 优点
- **分层清晰**：表现层、业务层、持久层职责明确
- **Hibernate 强大**：全自动 ORM，不用写 SQL
- **Spring 解耦**：依赖注入降低耦合度

### 缺点
- **Struts2 安全漏洞多**：历史上出现过多次严重漏洞
- **Hibernate 性能问题**：复杂查询时生成的 SQL 可能不优化
- **配置繁琐**：XML 配置文件多，维护成本高
- **已过时**：现在主流是 Spring Boot + Spring MVC

## 面试常见问题

**Q1: SSH 和 SSM 的区别？**
- 表现层：Struts2 vs SpringMVC
- 持久层：Hibernate（全自动 ORM）vs MyBatis（半自动 ORM）

**Q2: Struts2 的工作流程？**
1. 请求到达 FilterDispatcher（核心过滤器）
2. 经过拦截器栈（Interceptor Stack）
3. 调用 Action 的方法
4. 返回 Result（JSON/JSP）

**Q3: Hibernate 的一级缓存和二级缓存？**
- 一级缓存：Session 级别，默认开启
- 二级缓存：SessionFactory 级别，需要配置（如 EhCache）

**Q4: 为什么 Struts2 被淘汰了？**
- 安全漏洞频发（OGNL 表达式注入）
- 性能不如 SpringMVC
- 社区活跃度下降
