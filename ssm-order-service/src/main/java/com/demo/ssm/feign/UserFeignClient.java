package com.demo.ssm.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 用户服务 Feign 客户端
 *
 * @FeignClient 注解说明：
 *   - name: 对应 Nacos 中注册的服务名（ssh-user-service 的 spring.application.name）
 *   - fallback: 服务不可用时的降级处理类
 *
 * 工作原理：
 *   1. Spring 启动时为这个接口生成动态代理
 *   2. 调用方法时，代理从 Nacos 获取 ssh-user-service 的实例列表
 *   3. 负载均衡选择一个实例
 *   4. 发起 HTTP 请求（方法上的注解决定请求路径和方式）
 *   5. 将响应反序列化为返回类型
 */
@FeignClient(
    name = "ssh-user-service",
    fallback = UserFeignClientFallback.class
)
public interface UserFeignClient {

    /**
     * 查询所有用户
     * 对应 ssh-user-service 的 /user/list 接口
     */
    @GetMapping("/user/list")
    Map<String, Object> getAllUsers();

    /**
     * 根据ID查询用户
     * 对应 ssh-user-service 的 /user/getById?id=xxx 接口
     */
    @GetMapping("/user/getById")
    Map<String, Object> getUserById(@RequestParam("id") Long id);
}
