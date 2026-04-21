package com.example.lostfound.service;

import com.example.lostfound.entity.Admin;
import com.baomidou.mybatisplus.extension.service.IService;

public interface AdminService extends IService<Admin> {
    // 管理员登录
    Admin login(String account, String password);
}