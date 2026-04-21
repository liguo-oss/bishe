package com.example.lostfound;

import org.mybatis.spring.annotation.MapperScan; // 导入这个
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
// 👇 加上这一行，指向你实际存放 Mapper 的包
@MapperScan("com.example.lostfound.mapper")
public class LostFoundSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(LostFoundSystemApplication.class, args);
        System.out.println("====== 🚀 失物招领系统启动成功！ ======");
        System.out.println("User👉 测试地址: http://localhost:8080/user/login");
        System.out.println("Admin👉 测试地址: http://localhost:8080/admin/login");
    }
}