package com.example.lostfound.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    // 访问 /user/login 自动跳转到 /user/login.html
    @GetMapping("/user/login")
    public String login() {
        return "forward:/user/login.html";
    }

    // 访问 /user/register 自动跳转到 /user/register.html
    @GetMapping("/user/register")
    public String register() {
        return "forward:/user/register.html";
    }

    @GetMapping("/admin/login")
    public String adminLogin() {
        return "forward:/admin/login.html";
    }

    @GetMapping("/admin")
    public String adminIndex() {
        return "forward:/admin/index.html";
    }
}