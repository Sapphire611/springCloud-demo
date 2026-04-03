package com.demo.ssm.service.impl;

import com.demo.ssm.entity.Order;
import com.demo.ssm.feign.UserFeignClient;
import com.demo.ssm.mapper.OrderMapper;
import com.demo.ssm.service.OrderService;
import com.demo.ssm.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 订单 Service 实现类
 *
 * 核心功能：
 *   1. 订单 CRUD 操作（通过 MyBatis）
 *   2. 通过 Feign 调用 ssh-user-service 获取用户信息
 *   3. 组装 OrderVO 返回给前端
 */
@Service
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserFeignClient userFeignClient;  // Feign 客户端

    /**
     * 查询所有订单（包含用户信息）
     */
    @Override
    public List<OrderVO> findAll() {
        List<Order> orders = orderMapper.selectAll();
        return enrichWithUserInfo(orders);
    }

    /**
     * 根据ID查询订单（包含用户信息）
     */
    @Override
    public OrderVO findById(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在: " + id);
        }
        return enrichWithUserInfo(order);
    }

    /**
     * 根据用户ID查询订单列表
     */
    @Override
    public List<OrderVO> findByUserId(Long userId) {
        List<Order> orders = orderMapper.selectByUserId(userId);
        return enrichWithUserInfo(orders);
    }

    /**
     * 创建订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order create(Order order) {
        // 生成订单号
        order.setOrderNo("ORD" + System.currentTimeMillis());
        order.setStatus("PENDING");
        order.setCreateTime(LocalDateTime.now());

        // 验证用户是否存在（通过 Feign 调用 ssh-user-service）
        Map<String, Object> userResponse = userFeignClient.getUserById(order.getUserId());
        Integer code = (Integer) userResponse.get("code");
        if (code != 200) {
            throw new RuntimeException("用户不存在: " + order.getUserId());
        }

        // 保存订单
        orderMapper.insert(order);
        return order;
    }

    /**
     * 更新订单状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order updateStatus(Long id, String status) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在: " + id);
        }
        orderMapper.updateStatus(id, status);
        order.setStatus(status);
        return order;
    }

    /**
     * 删除订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        orderMapper.deleteById(id);
    }

    /**
     * 为订单列表填充用户信息（通过 Feign 调用）
     */
    private List<OrderVO> enrichWithUserInfo(List<Order> orders) {
        List<OrderVO> voList = new ArrayList<>();
        for (Order order : orders) {
            voList.add(enrichWithUserInfo(order));
        }
        return voList;
    }

    /**
     * 为单个订单填充用户信息（通过 Feign 调用）
     * 这是微服务调用的核心逻辑
     */
    private OrderVO enrichWithUserInfo(Order order) {
        OrderVO vo = OrderVO.fromOrder(order);

        // 通过 Feign 调用 ssh-user-service 获取用户信息
        try {
            Map<String, Object> userResponse = userFeignClient.getUserById(order.getUserId());
            Integer code = (Integer) userResponse.get("code");

            if (code == 200 && userResponse.get("data") != null) {
                Map<String, Object> userData = (Map<String, Object>) userResponse.get("data");
                vo.setUsername((String) userData.get("username"));
                vo.setEmail((String) userData.get("email"));
                vo.setPhone((String) userData.get("phone"));
            } else {
                // 用户服务返回错误，使用默认值
                vo.setUsername("未知用户");
                vo.setEmail("N/A");
                vo.setPhone("N/A");
            }
        } catch (Exception e) {
            // Feign 调用失败（网络异常、服务不可用等），使用降级数据
            vo.setUsername("未知用户");
            vo.setEmail("N/A");
            vo.setPhone("N/A");
        }

        return vo;
    }
}
