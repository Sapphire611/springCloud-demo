package com.demo.ssh;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.transaction.TransactionAutoConfiguration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ImportResource;

import org.apache.struts2.dispatcher.filter.StrutsPrepareAndExecuteFilter;
import javax.servlet.DispatcherType;
import java.util.EnumSet;

/**
 * SSH 用户服务启动类
 *
 * @SpringBootApplication: Spring Boot 自动配置
 * @EnableDiscoveryClient: 启用 Nacos 服务注册与发现
 * @ImportResource: 导入 Spring XML 配置（applicationContext.xml）
 *
 * 注意：SSH 架构中 Struts2 作为前端控制器，
 * 需要手动注册 Struts2 的 Filter 到 Spring Boot 的内嵌 Tomcat
 */
@SpringBootApplication(exclude = {
        TransactionAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class,
        DataSourceTransactionManagerAutoConfiguration.class
})
@EnableDiscoveryClient
@ImportResource("classpath:applicationContext.xml")
public class SshUserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SshUserServiceApplication.class, args);
    }

    /**
     * 注册 Struts2 核心过滤器
     *
     * Struts2 通过 Filter 拦截所有请求（不是 Servlet）
     * 这是 Struts2 与 SpringMVC 的重要区别：
     *   - Struts2: 基于 Filter
     *   - SpringMVC: 基于 DispatcherServlet
     */
    @Bean
    public FilterRegistrationBean<StrutsPrepareAndExecuteFilter> struts2Filter() {
        FilterRegistrationBean<StrutsPrepareAndExecuteFilter> registration =
                new FilterRegistrationBean<>();

        registration.setFilter(new StrutsPrepareAndExecuteFilter());
        registration.addUrlPatterns("/*");  // 拦截所有请求
        registration.setDispatcherTypes(
                EnumSet.of(DispatcherType.REQUEST, DispatcherType.FORWARD)
        );
        registration.setOrder(1);
        registration.setName("struts2");

        return registration;
    }
}
