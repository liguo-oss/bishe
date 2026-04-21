package com.example.lostfound.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.lostfound.common.Result;
import com.example.lostfound.entity.LostFoundInfo;
import com.example.lostfound.entity.Report;
import com.example.lostfound.entity.User;
import com.example.lostfound.mapper.ReportMapper;
import com.example.lostfound.service.LostFoundService;
import com.example.lostfound.util.BaiduAiUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartFile;
import java.util.Base64;


import java.sql.Timestamp;
import java.util.*;

@RestController
@RequestMapping("/api/lostfound")
@CrossOrigin
public class LostFoundController {

    @Autowired
    private LostFoundService lostFoundService;
    @Autowired
    private ReportMapper reportMapper;

    @Autowired
    private BaiduAiUtil baiduAiUtil; // 注入AI工具类

    // 发布接口 (支持图片上传和AI识别)
    @PostMapping("/publish")
    public Map<String, Object> publish(
            @RequestParam("type") Integer type,
            @RequestParam("itemName") String itemName,
            @RequestParam("features") String features,
            @RequestParam("address") String address,
            @RequestParam(value = "coordinates", required = false) String coordinates,
            @RequestParam(value = "foundTime", required = false) String foundTimeStr,
            @RequestParam(value = "images", required = false) MultipartFile[] images, // 接收文件数组
            @RequestParam(value = "useAi", defaultValue = "false") Boolean useAi, // 是否使用AI
            HttpSession session) {

        Map<String, Object> result = new HashMap<>();
        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            result.put("code", 401);
            result.put("msg", "请先登录");
            return result;
        }

        try {
            // 1. 【核心逻辑】如果用户勾选了AI，且有上传图片，先进行识别
            if (Boolean.TRUE.equals(useAi) && images != null && images.length > 0) {
                // 只识别第一张图片
                byte[] imageBytes = images[0].getBytes();
                String aiResult = baiduAiUtil.recognizeObject(imageBytes);

                // 如果AI识别到了东西，就覆盖用户填写的物品名称
                if (aiResult != null && !aiResult.isEmpty()) {
                    itemName = aiResult;
                }
            }

            // 2. 处理图片 (转成Base64存入数据库)
            List<String> imageBase64List = new ArrayList<>();
            if (images != null) {
                for (MultipartFile image : images) {
                    if (!image.isEmpty()) {
                        // 将图片转为Base64字符串
                        String base64 = Base64.getEncoder().encodeToString(image.getBytes());
                        // 加上图片前缀，方便前端显示
                        imageBase64List.add("data:image/jpeg;base64," + base64);
                    }
                }
            }

            // 3. 封装数据
            LostFoundInfo info = new LostFoundInfo();
            info.setPublisherId(user.getUserId());
            info.setType(type);
            info.setItemName(itemName);
            info.setFeatures(features);
            info.setLocationAddress(address);
            info.setLocationCoordinates(coordinates);

            // 处理时间
            if (foundTimeStr != null && !foundTimeStr.isEmpty()) {
                try {
                    String safeTimeStr = foundTimeStr.replace("T", " ");
                    if (safeTimeStr.length() == 16) safeTimeStr += ":00";
                    info.setFoundTime(Timestamp.valueOf(safeTimeStr));
                } catch (Exception e) {
                    info.setFoundTime(new Timestamp(System.currentTimeMillis()));
                }
            } else {
                info.setFoundTime(new Timestamp(System.currentTimeMillis()));
            }

            // 4. 调用服务层保存 (传入Base64列表)
            boolean success = lostFoundService.publishInfo(info, imageBase64List);

            if (success) {
                result.put("code", 200);
                result.put("msg", "发布成功");
            } else {
                result.put("code", 500);
                result.put("msg", "发布失败");
            }

        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "系统错误：" + e.getMessage());
        }
        return result;
    }

    // AI 识别预览接口
    @PostMapping("/ai-preview")
    public Map<String, Object> aiPreview(@RequestParam("images") MultipartFile[] images) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (images == null || images.length == 0) {
                result.put("code", 400);
                result.put("msg", "没有上传图片");
                return result;
            }

            // 1. 调用 AI 识别 (假设返回 "手表,挂钟,时针")
            byte[] imageBytes = images[0].getBytes();
            String aiResult = baiduAiUtil.recognizeObject(imageBytes);

            if (aiResult != null && !aiResult.isEmpty()) {
                result.put("code", 200);
                result.put("msg", "识别成功");

                // --- 核心逻辑开始 ---

                // 1. 处理描述：直接使用 AI 返回的所有内容
                String allTags = aiResult;

                // 2. 处理标题：取第一个词
                String firstWord = aiResult;
                if (aiResult.contains(",")) {
                    // 按逗号分割，取第一个，并去除空格
                    firstWord = aiResult.split(",")[0].trim();
                }

                // 3. 封装到一个 data 对象中返回 (这样前端取值就是 data.title 和 data.tags)
                Map<String, String> data = new HashMap<>();
                data.put("title", firstWord); // 例如：手表
                data.put("tags", allTags);    // 例如：手表,挂钟,时针

                result.put("data", data);

                // --- 核心逻辑结束 ---

            } else {
                result.put("code", 500);
                result.put("msg", "AI 识别失败，未检测到有效物体");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "系统错误：" + e.getMessage());
        }
        return result;
    }

    // 原有的招领列表接口
    @GetMapping("/list")
    public Map<String, Object> getFoundList() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<LostFoundInfo> list = lostFoundService.getFoundList();
            result.put("code", 200);
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取失败");
        }
        return result;
    }

    // 失物列表接口
    @GetMapping("/lost-list")
    public Map<String, Object> getLostList() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<LostFoundInfo> list = lostFoundService.getLostList();
            result.put("code", 200);
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取失败");
        }
        return result;
    }

    // 获取我的帖子
    @GetMapping("/my")
    public Map<String, Object> getMyPosts(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            result.put("code", 401);
            result.put("msg", "未登录");
            return result;
        }
        try {
            List<LostFoundInfo> list = lostFoundService.getMyPosts(user.getUserId());
            result.put("code", 200);
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取失败");
        }
        return result;
    }

    // 帖子细节
    @GetMapping("/detail")
    public Map<String, Object> getDetail(@RequestParam Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (id == null) {
                result.put("code", 400);
                result.put("msg", "缺少 ID 参数");
                return result;
            }

            LostFoundInfo info = lostFoundService.getDetailById(id);

            if (info == null) {
                result.put("code", 404);
                result.put("msg", "未找到该信息");
                return result;
            }

            // 成功返回
            result.put("code", 200);
            result.put("data", info);

        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "服务器错误: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Map<String, Object> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            result.put("code", 401);
            result.put("msg", "请先登录");
            return result;
        }

        try {
            Integer itemId = (Integer) params.get("itemId");
            if (itemId == null) {
                result.put("code", 400);
                result.put("msg", "缺少物品 ID");
                return result;
            }

            // 1. 先查询原记录，验证是否属于当前用户
            LostFoundInfo oldInfo = lostFoundService.getDetailById(itemId);
            if (oldInfo == null) {
                result.put("code", 404);
                result.put("msg", "信息不存在");
                return result;
            }
            if (!oldInfo.getPublisherId().equals(user.getUserId())) {
                result.put("code", 403);
                result.put("msg", "无权修改他人的信息");
                return result;
            }

            // 2. 更新主表信息
            oldInfo.setItemName((String) params.get("itemName"));
            oldInfo.setFeatures((String) params.get("features"));
            oldInfo.setLocationAddress((String) params.get("address"));
            oldInfo.setLocationCoordinates((String) params.get("coordinates"));

            // 处理时间
            String timeStr = (String) params.get("foundTime");
            if (timeStr != null && !timeStr.isEmpty()) {
                try {
                    String safeTimeStr = timeStr.replace("T", " ");
                    if (safeTimeStr.length() == 16) safeTimeStr += ":00";
                    oldInfo.setFoundTime(Timestamp.valueOf(safeTimeStr));
                } catch (Exception e) {}
            }

            boolean success = lostFoundService.updateInfo(oldInfo, (List<String>) params.get("imageUrls"));

            if (success) {
                result.put("code", 200);
                result.put("msg", "修改成功");
            } else {
                result.put("code", 500);
                result.put("msg", "修改失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "系统错误：" + e.getMessage());
        }
        return result;
    }

    // 删除接口
    @DeleteMapping("/delete")
    public Map<String, Object> delete(@RequestParam Integer id, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            result.put("code", 401); result.put("msg", "请先登录"); return result;
        }

        LostFoundInfo info = lostFoundService.getDetailById(id);
        if (info == null) {
            result.put("code", 404); result.put("msg", "信息不存在"); return result;
        }
        if (!info.getPublisherId().equals(user.getUserId())) {
            result.put("code", 403); result.put("msg", "无权删除他人信息"); return result;
        }

        boolean success = lostFoundService.deleteInfo(id);
        if (success) {
            result.put("code", 200); result.put("msg", "删除成功");
            // 可选：同时删除关联的图片记录
        } else {
            result.put("code", 500); result.put("msg", "删除失败");
        }
        return result;
    }

    // 仅更新状态接口 (不可逆逻辑可在前端控制，后端也可加校验)
    @PostMapping("/update-status")
    public Map<String, Object> updateStatus(@RequestBody Map<String, Object> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            result.put("code", 401); result.put("msg", "请先登录"); return result;
        }

        Integer itemId = (Integer) params.get("itemId");
        Integer newStatus = (Integer) params.get("status");

        if (itemId == null || newStatus == null) {
            result.put("code", 400); result.put("msg", "参数错误"); return result;
        }

        LostFoundInfo info = lostFoundService.getDetailById(itemId);
        if (info == null) {
            result.put("code", 404); result.put("msg", "信息不存在"); return result;
        }
        if (!info.getPublisherId().equals(user.getUserId())) {
            result.put("code", 403); result.put("msg", "无权操作"); return result;
        }

        // 业务规则：只能从 1 (进行中) 改为 2 (已完成)，不可反向
        if (info.getStatus() != 1) {
            result.put("code", 400); result.put("msg", "该信息已结束，无法修改状态"); return result;
        }

        info.setStatus(newStatus);
        // 如果是标记为完成，可以自动记录完成时间
        //if (newStatus == 2) {
        //    info.setUpdateTime(new Date());
        //}

        boolean success = lostFoundService.updateInfo(info, null); // null 表示不更新图片
        if (success) {
            result.put("code", 200); result.put("msg", "状态更新成功");
        } else {
            result.put("code", 500); result.put("msg", "更新失败");
        }
        return result;
    }

    /**
     * 查询指定用户发布的所有信息 (失物 + 招领)
     * 用于他人主页展示
     */
    @GetMapping("/by-user/{userId}")
    public Result<?> getByUserId(@PathVariable Integer userId) {
        try {
            // 调用新加的专门方法，既解决了类型问题，又解决了图片填充问题
            List<LostFoundInfo> list = lostFoundService.getUserPosts(userId);
            return Result.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询失败");
        }
    }

    // ================= 管理员专用接口 =================

    /**
     * 获取被举报的失物列表 (待处理)
     */
    @GetMapping("/admin/reported-lost")
    public Map<String, Object> getReportedLost() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 这里需要调用 Service 的新方法，您需要在 Service 接口和实现类中添加 getReportedLostList
            // 为了演示，假设您已经在 Service 中添加了该方法
            List<Map<String, Object>> list = lostFoundService.getReportedLostList();
            result.put("code", 200);
            result.put("data", list);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "查询失败");
        }
        return result;
    }

    /**
     * 获取所有失物列表 (支持搜索)
     */
    @GetMapping("/admin/all-lost")
    public Map<String, Object> getAllLost(@RequestParam(required = false) String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<LostFoundInfo> list = lostFoundService.searchLostList(keyword);
            result.put("code", 200);
            result.put("data", list);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "查询失败");
        }
        return result;
    }


    @PostMapping("/admin/handle-report/{reportId}")
    public Map<String, Object> handleReport(@PathVariable Integer reportId, @RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        String action = params.get("action");

        try {
            Report report = reportMapper.selectById(reportId);
            if (report == null) {
                result.put("code", 404); result.put("msg", "举报记录不存在"); return result;
            }

            if ("ignore".equals(action)) {
                // 标记为已忽略 (状态 2)
                report.setStatus(2);
                reportMapper.updateById(report);
                result.put("msg", "已忽略该举报");
            } else if ("delete".equals(action)) {
                // 删除帖子
                lostFoundService.deleteInfo(report.getTargetInfoId());
                // 标记举报为已处理 (状态 3)
                report.setStatus(3);
                reportMapper.updateById(report);
                result.put("msg", "帖子已删除，举报已处理");
            } else {
                result.put("code", 400); result.put("msg", "无效的操作"); return result;
            }

            result.put("code", 200);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500); result.put("msg", "操作失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 管理员强制删除帖子 (从所有列表中)
     */
    @DeleteMapping("/admin/delete-lost/{id}")
    public Map<String, Object> adminDeleteLost(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            lostFoundService.deleteInfo(id);
            result.put("code", 200);
            result.put("msg", "删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "删除失败");
        }
        return result;
    }

    /**
     * 【招领管理】获取被举报的招领列表 (待处理)
     */
    @GetMapping("/admin/reported-found")
    public Map<String, Object> getReportedFound() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, Object>> list = lostFoundService.getReportedFoundList();
            result.put("code", 200);
            result.put("data", list);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "查询失败");
        }
        return result;
    }

    /**
     * 【招领管理】获取所有招领列表 (支持搜索)
     */
    @GetMapping("/admin/all-found")
    public Map<String, Object> getAllFound(@RequestParam(required = false) String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<LostFoundInfo> list = lostFoundService.searchFoundList(keyword);
            result.put("code", 200);
            result.put("data", list);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "查询失败");
        }
        return result;
    }

    /**
     * 【招领管理】管理员强制删除帖子 (复用 deleteInfo，通用)
     * 路径不同而已，逻辑一样
     */
    @DeleteMapping("/admin/delete-found/{id}")
    public Map<String, Object> adminDeleteFound(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            lostFoundService.deleteInfo(id);
            result.put("code", 200);
            result.put("msg", "删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "删除失败");
        }
        return result;
    }

    // 注意：handle-report 接口是通用的，因为举报表里只存 infoId，不区分类型，
    // 所以之前的 /admin/handle-report/{reportId} 可以直接复用，不需要重写。
}