package com.demo.ssm.mapper;

import com.demo.ssm.entity.Order;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 订单 Mapper 接口
 *
 * @Mapper 注解：MyBatis 会为这个接口生成实现类
 *
 * MyBatis 工作原理：
 *   1. 启动时扫描 @Mapper 接口
 *   2. 根据接口方法名在 XML 文件中找对应的 SQL
 *   3. 执行 SQL 并将结果映射为 Java 对象
 */
@Mapper
public interface OrderMapper {

    /**
     * 查询所有订单
     * 对应 OrderMapper.xml 中 id="selectAll" 的 SQL
     */
    List<Order> selectAll();

    /**
     * 根据ID查询订单
     */
    Order selectById(Long id);

    /**
     * 根据用户ID查询订单列表
     */
    List<Order> selectByUserId(Long userId);

    /**
     * 插入订单
     * useGeneratedKeys=true 会将自增ID回填到实体对象
     */
    int insert(Order order);

    /**
     * 更新订单状态
     */
    int updateStatus(Long id, String status);

    /**
     * 删除订单
     */
    int deleteById(Long id);
}
