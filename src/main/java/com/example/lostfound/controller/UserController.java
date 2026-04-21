package com.example.lostfound.controller;

import com.example.lostfound.entity.User;
import com.example.lostfound.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // 注册接口
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();

        // 简单校验
        if (user.getStudentId() == null || user.getPassword() == null) {
            result.put("code", 400);
            result.put("msg", "学号和密码不能为空");
            return result;
        }

        boolean success = userService.register(user);

        if (success) {
            result.put("code", 200);
            result.put("msg", "注册成功");
        } else {
            result.put("code", 400);
            result.put("msg", "注册失败，学号或手机号可能已被注册");
        }
        return result;
    }

    // 登录接口
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();

        String account = params.get("account");
        String password = params.get("password");

        if (account == null || password == null) {
            result.put("code", 400);
            result.put("msg", "账号和密码不能为空");
            return result;
        }

        try {
            User user = userService.login(account, password);

            if (user != null) {
                result.put("code", 200);
                result.put("msg", "登录成功");
                session.setAttribute("currentUser", user);
                // 隐藏密码
                user.setPassword(null);
                result.put("data", user);
            } else {
                // 用户不存在或密码错误
                result.put("code", 401);
                result.put("msg", "账号或密码错误");
            }
        } catch (RuntimeException e) {
            // 捕获封禁异常
            if ("ACCOUNT_BANNED".equals(e.getMessage())) {
                result.put("code", 403); // 403 Forbidden
                result.put("msg", "❌ 您的账号已被管理员封禁，无法登录。如有疑问请联系客服。");
            } else {
                // 其他未知运行时错误
                result.put("code", 500);
                result.put("msg", "系统内部错误：" + e.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "系统繁忙，请稍后重试");
        }

        return result;
    }


    // 获取当前用户信息 (模拟登录状态，实际项目中需要从 Token 或 Session 获取 userId)
    @GetMapping("/info")
    public Map<String, Object> getUserInfo(HttpSession session) {
        Map<String, Object> result = new HashMap<>();

        // 尝试从 Session 中获取当前登录的用户
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            // 如果没有 Session (比如直接访问)，为了演示，我们可以返回一个错误，或者你手动指定一个 ID 测试
            // 这里为了让你能立刻看到效果，假设你刚用学号 111 登录过，且 Session 没过期
            // 如果报错，请先去登录页面登录一次！
            result.put("code", 401);
            result.put("msg", "未登录，请先登录");
            return result;
        }

        // 出于安全，不要返回密码
        currentUser.setPassword(null);

        result.put("code", 200);
        result.put("data", currentUser);
        return result;
    }

    // 返回用户信息
    @GetMapping("/public-info")
    public Map<String, Object> getPublicInfo(@RequestParam Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userService.getById(id);
            if (user == null) {
                result.put("code", 404);
                result.put("msg", "用户不存在");
                return result;
            }

            // 只返回安全字段
            Map<String, Object> safeUser = new HashMap<>();
            safeUser.put("userId", user.getUserId());
            safeUser.put("nickname", user.getNickname());
            safeUser.put("avatar", user.getAvatar());
            safeUser.put("studentId", user.getStudentId());
            safeUser.put("gender", user.getGender());
            safeUser.put("phone",user.getPhone());
            safeUser.put("bio", user.getBio());
            safeUser.put("status", user.getStatus());

            result.put("code", 200);
            result.put("data", safeUser);
        }  catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "查询失败");
        }
        return result;
    }

    // 更新用户信息
    @PostMapping("/update")
    public Map<String, Object> updateUserInfo(@RequestBody User user, HttpSession session) {
        Map<String, Object> result = new HashMap<>();

        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            result.put("code", 401);
            result.put("msg", "未登录");
            return result;
        }

        try {
            // 不直接调用 updateById，而是把整个 user 对象传给我们的自定义方法
            User updateData = new User();
            updateData.setUserId(currentUser.getUserId()); // 必须带上 ID，否则不知道改谁

            // 复制前端传来的所有可修改字段
            updateData.setStudentId(user.getStudentId());
            updateData.setPhone(user.getPhone());
            updateData.setNickname(user.getNickname());
            updateData.setAvatar(user.getAvatar());
            updateData.setGender(user.getGender());
            updateData.setBio(user.getBio());

            boolean success = userService.updateUserInfo(updateData);

            if (success) {
                // 因为学号可能变了，Session 里的旧数据会不准确
                User newUser = userService.getById(currentUser.getUserId());
                if (newUser != null) {
                    newUser.setPassword(null); // 安全：不返回密码
                    session.setAttribute("currentUser", newUser);
                    result.put("data", newUser);
                }

                result.put("code", 200);
                result.put("msg", "修改成功");
            } else {
                result.put("code", 500);
                result.put("msg", "修改失败");
            }
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("msg", e.getMessage()); // 直接显示异常信息，如“该学号已被注册”
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "系统异常");
            e.printStackTrace();
        }

        return result;
    }

    // 修改密码接口
    @PostMapping("/change-password")
    public Map<String, Object> changePassword(@RequestBody Map<String, String> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();

        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            result.put("code", 401);
            result.put("msg", "未登录");
            return result;
        }

        String oldPwd = params.get("oldPassword");
        String newPwd = params.get("newPassword");

        if (oldPwd == null || newPwd == null) {
            result.put("code", 400);
            result.put("msg", "参数不全");
            return result;
        }

        // 1. 验证旧密码
        if (!encoder.matches(oldPwd, currentUser.getPassword())) {
            result.put("code", 400);
            result.put("msg", "旧密码错误");
            return result;
        }

        // 2. 更新为新密码 (加密)
        currentUser.setPassword(encoder.encode(newPwd));

        boolean success = userService.updateById(currentUser);

        if (success) {
            result.put("code", 200);
            result.put("msg", "修改成功");
            // 注意：这里可以选择清除 Session，强制用户重新登录
            session.invalidate();
        } else {
            result.put("code", 500);
            result.put("msg", "修改失败");
        }
        return result;
    }
}