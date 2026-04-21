package com.example.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.lostfound.entity.User;
import com.example.lostfound.mapper.UserMapper;
import com.example.lostfound.service.UserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUserInfo(User user) {

        User oldUser = this.getById(user.getUserId());
        if (oldUser == null) throw new RuntimeException("用户不存在");

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(User::getStudentId, user.getStudentId())
                        .or()
                        .eq(User::getPhone, user.getPhone()))
                .ne(User::getUserId, user.getUserId());

        if (this.count(wrapper) > 0) {
            throw new RuntimeException("修改失败：该学号或手机号已被其他用户注册");
        }

        User updateEntity = new User();
        updateEntity.setUserId(user.getUserId());
        updateEntity.setStudentId(user.getStudentId());
        updateEntity.setPhone(user.getPhone());
        updateEntity.setNickname(user.getNickname());
        updateEntity.setAvatar(user.getAvatar());
        updateEntity.setGender(user.getGender());
        updateEntity.setBio(user.getBio());

        return this.updateById(updateEntity);
    }

    @Override
    public boolean register(User user) {
        //
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStudentId, user.getStudentId())
                .or()
                .eq(User::getPhone, user.getPhone());

        if (this.count(wrapper) > 0) return false;

        user.setPassword(encoder.encode(user.getPassword()));
        user.setStatus(1);
        user.setRegisterTime(LocalDateTime.now());

        return this.save(user);
    }

    @Override
    public User login(String account, String password) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStudentId, account)
                .or()
                .eq(User::getPhone, account);

        User user = this.getOne(wrapper);

        if (user == null) {
            // 用户不存在，统一返回 null，让 Controller 处理为“账号或密码错误”
            System.out.println("❌ 登录失败：用户不存在");
            return null;
        }

        // 检查用户状态
        if (user.getStatus() != 1) {
            System.out.println("❌ 登录失败：用户被禁用 (Status=" + user.getStatus() + ")");
            // 抛出一个特定消息的异常，告诉 Controller 是因为被封禁了
            throw new RuntimeException("ACCOUNT_BANNED");
        }

        boolean matches = encoder.matches(password, user.getPassword());
        if (!matches) {
            System.out.println("❌ 登录失败：密码错误");
            return null;
        }

        // 更新最后登录时间
        user.setLastLogin(LocalDateTime.now());
        this.updateById(user);

        System.out.println("✅ 登录成功！用户: " + user.getNickname());
        return user;
    }
}