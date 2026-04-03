package com.demo.ssh.dao;

import com.demo.ssh.entity.User;
import java.util.List;

/**
 * 用户 DAO 接口
 * 定义数据库操作方法
 */
public interface UserDao {
    List<User> findAll();
    User findById(Long id);
    User findByUsername(String username);
    void save(User user);
    void update(User user);
    void delete(Long id);
}
