package com.example.lostfound.controller;

import com.example.lostfound.entity.SystemNotice;
import com.example.lostfound.service.SystemNoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/notices")
public class SystemNoticeController {

    @Autowired
    private SystemNoticeService noticeService;

    // 获取列表
    @GetMapping("/list")
    public Map<String, Object> getList() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<SystemNotice> list = noticeService.getAllNotices();
            result.put("code", 200);
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    // 获取详情 (增加浏览)
    @GetMapping("/{id}")
    public Map<String, Object> getDetail(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            SystemNotice notice = noticeService.getNoticeDetail(id);
            if (notice == null) {
                result.put("code", 404);
                result.put("msg", "公告不存在");
            } else {
                result.put("code", 200);
                result.put("data", notice);
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    // 发布
    @PostMapping("/publish")
    public Map<String, Object> publish(@RequestBody SystemNotice notice, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 从 Session 获取当前管理员 ID (假设登录时存了 adminId)
            Integer adminId = (Integer) session.getAttribute("adminId");
            if (adminId == null) {
                // 测试用：如果没有session，暂时允许发布，实际项目需拦截
                adminId = 1;
            }
            noticeService.publishNotice(notice, adminId);
            result.put("code", 200);
            result.put("msg", "发布成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "发布失败：" + e.getMessage());
        }
        return result;
    }

    // 修改
    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody SystemNotice notice) {
        Map<String, Object> result = new HashMap<>();
        try {
            noticeService.updateNotice(notice);
            result.put("code", 200);
            result.put("msg", "修改成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "修改失败");
        }
        return result;
    }

    // 删除
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            noticeService.deleteNotice(id);
            result.put("code", 200);
            result.put("msg", "删除成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "删除失败");
        }
        return result;
    }

    // 切换置顶
    @PostMapping("/toggle-pin/{id}")
    public Map<String, Object> togglePin(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            noticeService.togglePin(id);
            result.put("code", 200);
            result.put("msg", "操作成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "操作失败");
        }
        return result;
    }
}