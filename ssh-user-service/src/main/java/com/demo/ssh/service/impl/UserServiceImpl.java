package com.demo.ssh.service.impl;

import com.demo.ssh.dao.UserDao;
import com.demo.ssh.entity.User;
import com.demo.ssh.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户 Service 实现类
 *
 * @Service 注解：标记为 Spring 的 Service 组件
 * @Transactional 注解：声明式事务管理
 *   - readOnly=true：只读事务，提升查询性能
 *   - rollbackFor：指定回滚异常类型
 */
@Service
@Transactional(readOnly = true)  // 默认只读事务
public class UserServiceImpl implements UserService {

    @Autowired
    private UserDao userDao;

    @Override
    public List<User> findAll() {
        return userDao.findAll();
    }

    @Override
    public User findById(Long id) {
        return userDao.findById(id);
    }

    /**
     * 创建用户
     * 需要写事务，覆盖类级别的 readOnly=true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public User create(User user) {
        // 检查用户名是否已存在
        User existing = userDao.findByUsername(user.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在: " + user.getUsername());
        }
        userDao.save(user);
        return user;
    }

    /**
     * 更新用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public User update(User user) {
        User existing = userDao.findById(user.getId());
        if (existing == null) {
            throw new RuntimeException("用户不存在: " + user.getId());
        }
        // 只更新非空字段
        if (user.getEmail() != null) existing.setEmail(user.getEmail());
        if (user.getPhone() != null) existing.setPhone(user.getPhone());
        userDao.update(existing);
        return existing;
    }

    /**
     * 删除用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        userDao.delete(id);
    }
}
