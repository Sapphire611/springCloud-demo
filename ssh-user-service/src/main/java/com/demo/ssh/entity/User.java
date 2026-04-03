package com.demo.ssh.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库表：t_user
 *
 * 使用 Hibernate JPA 注解进行 ORM 映射
 */
@Data  // Lombok 自动生成 getter/setter/toString/equals/hashCode
@Entity  // JPA 实体类注解
@Table(name = "t_user")  // 映射到 t_user 表
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     * 使用数据库自增策略（PostgreSQL SERIAL）
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户名（唯一）
     */
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    /**
     * 邮箱
     */
    @Column(name = "email", length = 100)
    private String email;

    /**
     * 手机号
     */
    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * 创建时间
     * 插入时自动设置当前时间
     */
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    /**
     * 持久化之前自动设置创建时间
     */
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}
