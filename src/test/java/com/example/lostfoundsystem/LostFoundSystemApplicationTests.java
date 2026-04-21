package com.example.lostfoundsystem;

import com.example.lostfound.LostFoundSystemApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// 加上这个注解，告诉Spring Boot主程序在哪里
@SpringBootTest(classes = LostFoundSystemApplication.class)
class LostFoundSystemApplicationTests {

    @Test
    void contextLoads() {
        // 这是一个空测试，只要不报错就行
    }

}