package com.demo.ssm.service;

import com.demo.ssm.entity.Order;
import com.demo.ssm.vo.OrderVO;

import java.util.List;

/**
 * 订单 Service 接口
 */
public interface OrderService {
    List<OrderVO> findAll();
    OrderVO findById(Long id);
    List<OrderVO> findByUserId(Long userId);
    Order create(Order order);
    Order updateStatus(Long id, String status);
    void delete(Long id);
}
