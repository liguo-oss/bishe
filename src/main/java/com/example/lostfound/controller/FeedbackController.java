package com.example.lostfound.controller;

import com.example.lostfound.entity.User;
import com.example.lostfound.service.FeedbackService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin(origins = "*")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    /**
     * 提交反馈接口
     * 接收前端传来的 JSON: { content: "...", imageUrl: "...", submitTime: "..." }
     * 注意：submitTime 前端传了但我们不用，以服务器时间为准，更安全
     */
    @PostMapping("/submit")
    public Map<String, Object> submit(@RequestBody Map<String, String> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();

        // 1. 获取当前登录用户
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            result.put("code", 401);
            result.put("msg", "请先登录");
            return result;
        }

        // 2. 获取参数
        String content = params.get("content");
        String imageUrl = params.get("imageUrl"); // 前端传的 Base64 图片

        if (content == null || content.trim().isEmpty()) {
            result.put("code", 400);
            result.put("msg", "反馈内容不能为空");
            return result;
        }

        // 3. 调用 Service 保存
        // 注意：submitTime 和 status 在 Service 层自动设置，不需要前端传
        boolean success = feedbackService.submitFeedback(currentUser.getUserId(), content, imageUrl);

        if (success) {
            result.put("code", 200);
            result.put("msg", "反馈提交成功，感谢您的建议！");
        } else {
            result.put("code", 500);
            result.put("msg", "提交失败，请稍后重试");
        }

        return result;
    }
}