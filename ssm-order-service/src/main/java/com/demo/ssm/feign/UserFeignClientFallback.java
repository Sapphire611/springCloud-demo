package com.demo.ssm.feign;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务 Feign 降级处理
 *
 * 当 ssh-user-service 不可用时（网络故障、服务宕机、超时等），
 * Feign 会调用这个类的方法返回默认值，而不是抛出异常。
 *
 * 这是微服务容错的重要机制，防止服务雪崩。
 */
@Component
public class UserFeignClientFallback implements UserFeignClient {

    @Override
    public Map<String, Object> getAllUsers() {
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("code", 500);
        fallback.put("message", "用户服务暂时不可用");
        fallback.put("data", null);
        return fallback;
    }

    @Override
    public Map<String, Object> getUserById(Long id) {
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("code", 500);
        fallback.put("message", "用户服务暂时不可用");

        // 返回默认用户信息
        Map<String, Object> defaultUser = new HashMap<>();
        defaultUser.put("id", id);
        defaultUser.put("username", "未知用户");
        defaultUser.put("email", "unknown@example.com");
        defaultUser.put("phone", "N/A");

        fallback.put("data", defaultUser);
        return fallback;
    }
}
