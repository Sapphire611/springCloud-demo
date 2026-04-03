package com.demo.ssm.vo;

import com.demo.ssm.entity.Order;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单详情 VO（View Object）
 * 包含订单信息 + 用户信息（通过 Feign 从 ssh-user-service 获取）
 *
 * VO 与 Entity 的区别：
 *   - Entity：对应数据库表结构
 *   - VO：对应前端展示需要的数据结构，可以跨表/跨服务聚合
 */
@Data
public class OrderVO {

    // 订单基本信息
    private Long id;
    private String orderNo;
    private Long userId;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createTime;

    // 用户信息（从 ssh-user-service 获取）
    private String username;
    private String email;
    private String phone;

    /**
     * 从 Order 实体构建 VO
     */
    public static OrderVO fromOrder(Order order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        vo.setAmount(order.getAmount());
        vo.setStatus(order.getStatus());
        vo.setCreateTime(order.getCreateTime());
        return vo;
    }
}
