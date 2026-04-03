package com.demo.ssh.dao.impl;

import com.demo.ssh.dao.UserDao;
import com.demo.ssh.entity.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户 DAO 实现类
 * 使用 Hibernate 进行数据库操作
 *
 * @Repository 注解：标记为 Spring 的 DAO 组件
 */
@Repository
public class UserDaoImpl implements UserDao {

    /**
     * Hibernate SessionFactory
     * 由 Spring 自动注入（配置在 applicationContext.xml）
     */
    @Autowired
    private SessionFactory sessionFactory;

    /**
     * 获取当前 Session
     * Spring 会自动管理 Session 的生命周期
     */
    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    /**
     * 查询所有用户
     * 使用 HQL (Hibernate Query Language)
     */
    @Override
    public List<User> findAll() {
        String hql = "FROM User ORDER BY createTime DESC";
        Query<User> query = getCurrentSession().createQuery(hql, User.class);
        return query.list();
    }

    /**
     * 根据ID查询用户
     */
    @Override
    public User findById(Long id) {
        return getCurrentSession().get(User.class, id);
    }

    /**
     * 根据用户名查询用户
     */
    @Override
    public User findByUsername(String username) {
        String hql = "FROM User WHERE username = :username";
        Query<User> query = getCurrentSession().createQuery(hql, User.class);
        query.setParameter("username", username);
        return query.uniqueResult();
    }

    /**
     * 保存用户
     * Hibernate 会自动生成 INSERT 语句
     */
    @Override
    public void save(User user) {
        getCurrentSession().save(user);
    }

    /**
     * 更新用户
     * Hibernate 会自动生成 UPDATE 语句
     */
    @Override
    public void update(User user) {
        getCurrentSession().update(user);
    }

    /**
     * 删除用户
     */
    @Override
    public void delete(Long id) {
        User user = findById(id);
        if (user != null) {
            getCurrentSession().delete(user);
        }
    }
}
