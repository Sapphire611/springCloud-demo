package com.demo.ssm.controller;

import com.demo.ssm.entity.Order;
import com.demo.ssm.service.OrderService;
import com.demo.ssm.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单 Controller
 * SpringMVC 的控制器层，处理 HTTP 请求
 *
 * @RestController = @Controller + @ResponseBody
 *   自动将返回值序列化为 JSON
 *
 * @RequestMapping("/order")
 *   所有方法的 URL 都以 /order 开头
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 查询所有订单（包含用户信息）
     * URL: GET /order/list
     *
     * 返回示例：
     * {
     *   "code": 200,
     *   "message": "success",
     *   "data": [
     *     {
     *       "id": 1,
     *       "orderNo": "ORD20260402001",
     *       "userId": 1,
     *       "amount": 199.99,
     *       "status": "PAID",
     *       "username": "zhangsan",
     *       "email": "zhangsan@example.com",
     *       "phone": "13800138000"
     *     }
     *   ]
     * }
     */
    @GetMapping("/list")
    public Map<String, Object> list() {
        try {
            List<OrderVO> orders = orderService.findAll();
            return buildSuccess(orders);
        } catch (Exception e) {
            return buildError(e.getMessage());
        }
    }

    /**
     * 根据ID查询订单（包含用户信息）
     * URL: GET /order/{id}
     *
     * @PathVariable 注解：从 URL 路径中提取参数
     */
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        try {
            OrderVO order = orderService.findById(id);
            return buildSuccess(order);
        } catch (Exception e) {
            return buildError(e.getMessage());
        }
    }

    /**
     * 根据用户ID查询订单列表
     * URL: GET /order/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public Map<String, Object> getByUserId(@PathVariable Long userId) {
        try {
            List<OrderVO> orders = orderService.findByUserId(userId);
            return buildSuccess(orders);
        } catch (Exception e) {
            return buildError(e.getMessage());
        }
    }

    /**
     * 创建订单
     * URL: POST /order/create
     * Body: {"userId":1,"amount":199.99}
     *
     * @RequestBody 注解：将 JSON 请求体反序列化为 Order 对象
     */
    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody Order order) {
        try {
            Order created = orderService.create(order);
            return buildSuccess(created);
        } catch (Exception e) {
            return buildError(e.getMessage());
        }
    }

    /**
     * 更新订单状态
     * URL: POST /order/updateStatus
     * Body: {"id":1,"status":"PAID"}
     */
    @PostMapping("/updateStatus")
    public Map<String, Object> updateStatus(@RequestBody Map<String, Object> params) {
        try {
            Long id = Long.valueOf(params.get("id").toString());
            String status = (String) params.get("status");
            Order updated = orderService.updateStatus(id, status);
            return buildSuccess(updated);
        } catch (Exception e) {
            return buildError(e.getMessage());
        }
    }

    /**
     * 删除订单
     * URL: DELETE /order/{id}
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        try {
            orderService.delete(id);
            return buildSuccess("删除成功");
        } catch (Exception e) {
            return buildError(e.getMessage());
        }
    }

    /**
     * 构建成功响应
     */
    private Map<String, Object> buildSuccess(Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "success");
        response.put("data", data);
        return response;
    }

    /**
     * 构建失败响应
     */
    private Map<String, Object> buildError(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 500);
        response.put("message", message);
        return response;
    }
}
