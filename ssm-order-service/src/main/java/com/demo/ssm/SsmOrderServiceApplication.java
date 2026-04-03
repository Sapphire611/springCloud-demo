package com.demo.ssm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * SSM 订单服务启动类
 *
 * @SpringBootApplication: Spring Boot 自动配置
 * @EnableDiscoveryClient: 启用 Nacos 服务注册与发现
 * @EnableFeignClients: 启用 OpenFeign 客户端
 *
 * SSM 架构说明：
 *   - Spring: IoC 容器、事务管理
 *   - SpringMVC: 表现层框架（@RestController）
 *   - MyBatis: 持久层框架（Mapper + XML）
 *
 * 与 SSH 的区别：
 *   - 表现层：SpringMVC（基于 Servlet）vs Struts2（基于 Filter）
 *   - 持久层：MyBatis（半自动 ORM，需要写 SQL）vs Hibernate（全自动 ORM）
 */
@SpringBootApplication
@EnableDiscoveryClient  // 启用服务注册与发现
@EnableFeignClients     // 启用 Feign 客户端（必须加这个注解）
public class SsmOrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SsmOrderServiceApplication.class, args);
    }
}
