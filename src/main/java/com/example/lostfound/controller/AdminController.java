package com.example.lostfound.controller;

import com.example.lostfound.entity.Admin;
import com.example.lostfound.entity.User;
import com.example.lostfound.service.AdminService;
import com.example.lostfound.service.UserService; // 导入 UserService
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService; // 注入 UserService 来获取用户列表

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        String account = params.get("account");
        String password = params.get("password");

        if (account == null || password == null) {
            result.put("code", 400);
            result.put("msg", "账号和密码不能为空");
            return result;
        }

        Admin admin = adminService.login(account, password);

        if (admin != null) {
            result.put("code", 200);
            result.put("msg", "登录成功");
            result.put("data", admin);
        } else {
            result.put("code", 401);
            result.put("msg", "账号或密码错误");
        }
        return result;
    }

    // 获取所有用户列表
    @GetMapping("/users")
    public Map<String, Object> getAllUsers() {
        Map<String, Object> result = new HashMap<>();
        List<User> userList = userService.list(); // MyBatis-Plus 自带 list() 方法
        result.put("code", 200);
        result.put("data", userList);
        return result;
    }

    // 删除用户接口
    @DeleteMapping("/users/{id}")
    public Map<String, Object> deleteUser(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = userService.removeById(id);
        if (success) {
            result.put("code", 200);
            result.put("msg", "删除成功");
        } else {
            result.put("code", 500);
            result.put("msg", "删除失败");
        }
        return result;
    }

    // 修改用户状态 (禁用/启用)
    @PostMapping("/users/{id}/status")
    public Map<String, Object> toggleUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Map<String, Object> result = new HashMap<>();

        // 1. 获取新状态 (前端传过来 0 或 1)
        Integer newStatus = params.get("status");
        if (newStatus == null || (newStatus != 0 && newStatus != 1)) {
            result.put("code", 400);
            result.put("msg", "状态参数错误");
            return result;
        }

        // 2. 查询用户
        User user = userService.getById(id);
        if (user == null) {
            result.put("code", 404);
            result.put("msg", "用户不存在");
            return result;
        }

        // 3. 更新状态
        user.setStatus(newStatus);
        boolean success = userService.updateById(user);

        if (success) {
            result.put("code", 200);
            String msg = newStatus == 1 ? "已启用该账号" : "已禁用该账号";
            result.put("msg", msg);
        } else {
            result.put("code", 500);
            result.put("msg", "操作失败");
        }
        return result;
    }
}