package com.example.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.lostfound.entity.Admin;
import com.example.lostfound.mapper.AdminMapper;
import com.example.lostfound.service.AdminService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    @Override
    public Admin login(String account, String password) {
        // 1. 根据账号查找管理员
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getAccount, account);

        Admin admin = this.getOne(wrapper);

        if (admin == null) {
            return null; // 账号不存在
        }

        // 2. 比对密码 (管理员表我们存明文，直接 equals 即可)
        // 如果以后想加密，可以把数据库密码加密，然后用 BCrypt 比对
        if (!password.equals(admin.getPassword())) {
            return null; // 密码错误
        }

        return admin;
    }
}