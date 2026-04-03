package com.demo.ssm.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 * 对应数据库表：t_order
 *
 * 使用 MyBatis 进行 ORM 映射（通过 XML 文件）
 * 与 Hibernate 不同，MyBatis 需要手动编写 SQL
 */
@Data
public class Order {

    /**
     * 订单ID（主键，自增）
     */
    private Long id;

    /**
     * 订单编号（唯一）
     */
    private String orderNo;

    /**
     * 用户ID（关联用户服务）
     */
    private Long userId;

    /**
     * 订单金额
     */
    private BigDecimal amount;

    /**
     * 订单状态：PENDING（待支付）、PAID（已支付）、CANCELLED（已取消）
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
