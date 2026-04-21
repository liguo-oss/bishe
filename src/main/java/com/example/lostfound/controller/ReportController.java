package com.example.lostfound.controller;

import com.example.lostfound.entity.User;
import com.example.lostfound.service.ReportService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
@CrossOrigin
public class ReportController {

    @Autowired
    private ReportService reportService;

    @PostMapping("/submit")
    public Map<String, Object> submitReport(@RequestBody Map<String, String> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();

        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            result.put("code", 401);
            result.put("msg", "请先登录");
            return result;
        }

        try {
            String infoIdStr = params.get("infoId");
            String title = params.get("title");
            String content = params.get("content");

            if (infoIdStr == null || title == null || content == null) {
                result.put("code", 400);
                result.put("msg", "参数不完整");
                return result;
            }

            Integer infoId = Integer.parseInt(infoIdStr);

            boolean success = reportService.submitReport(currentUser.getUserId(), infoId, title, content);

            if (success) {
                result.put("code", 200);
                result.put("msg", "举报成功，管理员将尽快处理！感谢您的反馈。");
            } else {
                result.put("code", 500);
                result.put("msg", "提交失败，请稍后重试");
            }
        } catch (NumberFormatException e) {
            result.put("code", 400);
            result.put("msg", "无效的信息ID");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("msg", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "系统错误");
        }

        return result;
    }
}