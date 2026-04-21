package com.example.lostfound.controller;

import com.example.lostfound.entity.Feedback;
import com.example.lostfound.entity.User;
import com.example.lostfound.service.FeedbackService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/feedback")
@CrossOrigin(origins = "*")
public class AdminFeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    /**
     * 获取所有反馈列表 (按时间倒序)
     * 参数: status (可选) - 1:未处理, 2:已处理。不传则返回全部。
     */
    @GetMapping("/list")
    public Map<String, Object> getFeedbackList(@RequestParam(required = false) Integer status) {
        Map<String, Object> result = new HashMap<>();

        try {
            QueryWrapper<Feedback> wrapper = new QueryWrapper<>();
            if (status != null) {
                wrapper.eq("status", status);
            }
            // 按提交时间倒序排列
            wrapper.orderByDesc("submit_time");

            List<Feedback> list = feedbackService.list(wrapper);

            // 如果需要显示反馈人的名字，可以在这里关联查询 User 表
            // 为了简单，我们先只返回反馈表里的 userId，前端如果有需要再改

            result.put("code", 200);
            result.put("data", list);
            result.put("msg", "success");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "查询失败：" + e.getMessage());
        }

        return result;
    }

    /**
     * 标记为处理完毕 (将状态从 1 改为 2)
     */
    @PostMapping("/resolve/{id}")
    public Map<String, Object> resolveFeedback(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Feedback feedback = feedbackService.getById(id);
            if (feedback == null) {
                result.put("code", 404);
                result.put("msg", "反馈不存在");
                return result;
            }

            feedback.setStatus(2); // 2 = 已处理
            feedbackService.updateById(feedback);

            result.put("code", 200);
            result.put("msg", "已标记为处理完毕");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "操作失败");
        }
        return result;
    }

    /**
     * 删除反馈记录
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteFeedback(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            feedbackService.removeById(id);
            result.put("code", 200);
            result.put("msg", "删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "删除失败");
        }
        return result;
    }
}