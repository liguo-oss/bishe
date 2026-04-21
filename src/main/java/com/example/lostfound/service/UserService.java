package com.example.lostfound.service;

import com.example.lostfound.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

public interface UserService extends IService<User> {
    // 注册方法
    boolean register(User user);

    // 登录方法
    User login(String account, String password);

    boolean updateUserInfo(User user);

}