package com.demo.ssh.service;

import com.demo.ssh.entity.User;
import java.util.List;

/**
 * 用户 Service 接口
 */
public interface UserService {
    List<User> findAll();
    User findById(Long id);
    User create(User user);
    User update(User user);
    void delete(Long id);
}
