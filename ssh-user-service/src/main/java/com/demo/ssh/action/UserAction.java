package com.demo.ssh.action;

import com.demo.ssh.entity.User;
import com.demo.ssh.service.UserService;
import com.opensymphony.xwork2.ActionSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户 Action
 * Struts2 的控制器层，处理 HTTP 请求
 *
 * @Controller 注解：标记为 Spring 的 Controller 组件
 * @Scope("prototype")：每次请求创建新实例（Struts2 要求）
 *
 * 动态方法调用：
 *   - /user/list   -> list()
 *   - /user/create -> create()
 *   - /user/update -> update()
 *   - /user/delete -> delete()
 *   - /user/{id}   -> getById()
 */
@Controller("userAction")  // Bean名称必须与 struts.xml 中的 class 属性一致
@Scope("prototype")  // Struts2 要求 Action 是多例的
public class UserAction extends ActionSupport {

    @Autowired
    private UserService userService;

    /**
     * 返回给前端的数据
     * Struts2 JSON 插件会自动序列化这个字段
     */
    private Object result;

    /**
     * 接收前端传递的参数
     */
    private User user;
    private Long id;

    /**
     * 查询所有用户
     * URL: GET /user/list
     */
    public String list() {
        try {
            List<User> users = userService.findAll();
            result = buildSuccess(users);
        } catch (Exception e) {
            result = buildError(e.getMessage());
        }
        return SUCCESS;
    }

    /**
     * 根据ID查询用户
     * URL: GET /user/getById?id=1
     */
    public String getById() {
        try {
            if (id == null) {
                result = buildError("ID不能为空");
                return SUCCESS;
            }
            User user = userService.findById(id);
            if (user == null) {
                result = buildError("用户不存在");
            } else {
                result = buildSuccess(user);
            }
        } catch (Exception e) {
            result = buildError(e.getMessage());
        }
        return SUCCESS;
    }

    /**
     * 创建用户
     * URL: POST /user/create
     * Body: {"username":"test","email":"test@example.com","phone":"13800138000"}
     */
    public String create() {
        try {
            if (user == null || user.getUsername() == null) {
                result = buildError("用户名不能为空");
                return SUCCESS;
            }
            User created = userService.create(user);
            result = buildSuccess(created);
        } catch (Exception e) {
            result = buildError(e.getMessage());
        }
        return SUCCESS;
    }

    /**
     * 更新用户
     * URL: POST /user/update
     * Body: {"id":1,"email":"new@example.com","phone":"13900139000"}
     */
    public String update() {
        try {
            if (user == null || user.getId() == null) {
                result = buildError("用户ID不能为空");
                return SUCCESS;
            }
            User updated = userService.update(user);
            result = buildSuccess(updated);
        } catch (Exception e) {
            result = buildError(e.getMessage());
        }
        return SUCCESS;
    }

    /**
     * 删除用户
     * URL: POST /user/delete?id=1
     */
    public String delete() {
        try {
            if (id == null) {
                result = buildError("ID不能为空");
                return SUCCESS;
            }
            userService.delete(id);
            result = buildSuccess("删除成功");
        } catch (Exception e) {
            result = buildError(e.getMessage());
        }
        return SUCCESS;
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

    // Getter/Setter (Struts2 需要)
    public Object getResult() {
        return result;
    }

    public void setResult(Object result) {
        this.result = result;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
