package com.example.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.lostfound.entity.LostFoundInfo;
import com.example.lostfound.entity.ItemImage;
import com.example.lostfound.entity.Report;
import com.example.lostfound.mapper.LostFoundInfoMapper;
import com.example.lostfound.mapper.ItemImageMapper;
import com.example.lostfound.mapper.ReportMapper;
import com.example.lostfound.service.LostFoundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class LostFoundServiceImpl implements LostFoundService {

    @Autowired
    private LostFoundInfoMapper infoMapper;

    @Autowired
    private ReportMapper reportMapper;
    @Autowired
    private ItemImageMapper imageMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean publishInfo(LostFoundInfo info, List<String> imageUrls) {
        if (info.getType() == null) {
            info.setType(2); // 默认招领
        }
        info.setStatus(1);
        info.setPublishTime(new Date());

        infoMapper.insert(info);
        Integer infoId = info.getInfoId();

        if (imageUrls != null && !imageUrls.isEmpty()) {
            for (String url : imageUrls) {
                ItemImage img = new ItemImage();
                img.setInfoId(infoId);
                img.setImageUrl(url);
                img.setUploadTime(new Date());
                imageMapper.insert(img);
            }
        }
        return true;
    }

    @Override
    public List<LostFoundInfo> getFoundList() {
        // 子查询：选出所有 status = 1 (正常) 的用户 ID
        String normalUserSql = "SELECT user_id FROM t_user WHERE status = 1";

        List<LostFoundInfo> list = infoMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<LostFoundInfo>()
                        .eq("type", 2)             // 类型为招领
                        .eq("status", 1)           // 物品状态为未认领
                        .inSql("publisher_id", normalUserSql) // 只查正常用户的帖子
                        .orderByDesc("publish_time")
        );
        return fillImages(list);
    }
    @Override
    public List<LostFoundInfo> getLostList() {
        String normalUserSql = "SELECT user_id FROM t_user WHERE status = 1";

        List<LostFoundInfo> list = infoMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<LostFoundInfo>()
                        .eq("type", 1)             // 类型为失物
                        .eq("status", 1)           // 物品状态为急寻中
                        .inSql("publisher_id", normalUserSql) // 只查正常用户的帖子
                        .orderByDesc("publish_time")
        );
        return fillImages(list);
    }

    @Override
    public List<LostFoundInfo> getMyPosts(Integer userId) {
        if (userId == null) return new ArrayList<>();
        List<LostFoundInfo> list = infoMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<LostFoundInfo>()
                        .eq("publisher_id", userId)
                        .orderByDesc("publish_time")
        );
        return fillImages(list);
    }

    // 实现详情查询逻辑
    @Override
    public LostFoundInfo getDetailById(Integer infoId) {
        if (infoId == null) return null;

        // 1. 查询主表信息
        LostFoundInfo info = infoMapper.selectById(infoId);

        if (info == null) {
            return null;
        }

        // 2. 填充图片列表 (复用原有逻辑)
        List<LostFoundInfo> singleList = new ArrayList<>();
        singleList.add(info);
        List<LostFoundInfo> resultList = fillImages(singleList);

        return resultList.get(0);
    }

    // 填充图片私有方法 (保持不变)
    private List<LostFoundInfo> fillImages(List<LostFoundInfo> list) {
        if (list.isEmpty()) return list;
        List<Integer> infoIds = list.stream().map(LostFoundInfo::getInfoId).collect(Collectors.toList());

        List<ItemImage> images = imageMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ItemImage>()
                        .in("info_id", infoIds)
                        .orderByAsc("image_id")
        );

        Map<Integer, List<String>> imageMap = new HashMap<>();
        for (ItemImage img : images) {
            imageMap.computeIfAbsent(img.getInfoId(), k -> new ArrayList<>()).add(img.getImageUrl());
        }

        for (LostFoundInfo info : list) {
            List<String> urls = imageMap.get(info.getInfoId());
            info.setImageUrls(urls != null ? urls : new ArrayList<>());
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateInfo(LostFoundInfo info, List<String> newImageUrls) {
        // 1. 更新主表信息 (标题、描述、状态等)
        infoMapper.updateById(info);

        // 2. 只有当 newImageUrls 不为 null 时，才处理图片更新
        // 如果传的是 null (比如只改状态)，则跳过图片操作，保留原有图片
        if (newImageUrls != null) {
            // 2.1 删除旧图片记录
            imageMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ItemImage>()
                    .eq("info_id", info.getInfoId()));

            // 2.2 插入新图片 (如果列表不为空)
            if (!newImageUrls.isEmpty()) {
                for (String url : newImageUrls) {
                    ItemImage img = new ItemImage();
                    img.setInfoId(info.getInfoId());
                    img.setImageUrl(url);
                    img.setUploadTime(new Date());
                    imageMapper.insert(img);
                }
            }
            // 如果 newImageUrls 是空列表 []，则只删不插，实现“清空图片”的效果
        }

        return true;
    }

    @Override
    @Transactional
    public boolean deleteInfo(Integer id) {
        // 先删图片
        imageMapper.delete(new QueryWrapper<ItemImage>().eq("info_id", id));
        // 再删主表
        return infoMapper.deleteById(id) > 0;
    }


    @Override
    public List<LostFoundInfo> searchLostList(String keyword) {
        String normalUserSql = "SELECT user_id FROM t_user WHERE status = 1";

        QueryWrapper<LostFoundInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("type", 1);
        wrapper.inSql("publisher_id", normalUserSql); //

        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like("item_name", keyword);
        }
        wrapper.orderByDesc("publish_time");
        return fillImages(infoMapper.selectList(wrapper));
    }

    @Override
    public List<Map<String, Object>> getReportedLostList() {
        // 1. 查询所有状态为 0 (待处理) 的举报记录
        QueryWrapper<Report> reportWrapper = new QueryWrapper<>();
        reportWrapper.eq("status", 0);
        // 暂时不排序，我们在内存中按次数排序
        List<Report> allReports = reportMapper.selectList(reportWrapper);

        // 2. 【核心逻辑】统计每个 infoId 被举报的次数
        // Map<infoId, 次数>
        Map<Integer, Integer> countMap = new HashMap<>();
        // Map<infoId, 该帖子的所有举报记录列表> (为了展示最新的举报原因)
        Map<Integer, List<Report>> reportsGroupMap = new HashMap<>();

        for (Report report : allReports) {
            int infoId = report.getTargetInfoId();

            // 过滤：只统计失物 (type=1)
            // 注意：这里需要查一下类型，或者稍后在组装时过滤。
            // 为了效率，我们先暂存，稍后组装时过滤 type。

            countMap.put(infoId, countMap.getOrDefault(infoId, 0) + 1);

            if (!reportsGroupMap.containsKey(infoId)) {
                reportsGroupMap.put(infoId, new ArrayList<>());
            }
            reportsGroupMap.get(infoId).add(report);
        }

        // 3. 获取所有涉及的 infoId
        List<Integer> infoIds = new ArrayList<>(countMap.keySet());
        if (infoIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 4. 批量查询失物详情 (只查 type=1 的)
        QueryWrapper<LostFoundInfo> infoWrapper = new QueryWrapper<>();
        infoWrapper.in("info_id", infoIds);
        infoWrapper.eq("type", 1); // 只查失物
        List<LostFoundInfo> infos = infoMapper.selectList(infoWrapper);

        // 填充图片
        infos = fillImages(infos);

        // 5. 组装结果并排序
        List<Map<String, Object>> result = new ArrayList<>();

        for (LostFoundInfo info : infos) {
            int id = info.getInfoId();
            if (countMap.containsKey(id)) {
                int count = countMap.get(id);
                List<Report> repList = reportsGroupMap.get(id);

                // 找出最新的一条举报记录用于展示原因 (按 reportTime 倒序)
                repList.sort((a, b) -> b.getReportTime().compareTo(a.getReportTime()));
                Report latestReport = repList.get(0);

                Map<String, Object> map = new HashMap<>();
                map.put("info", info);
                map.put("report", latestReport); // 展示最新的那个举报原因
                map.put("reportCount", count);  // 放入举报次数
                result.add(map);
            }
        }

        // 6. 【核心排序】按举报次数从高到低排序
        result.sort((a, b) -> {
            int countA = (int) a.get("reportCount");
            int countB = (int) b.get("reportCount");
            return Integer.compare(countB, countA); // 降序
        });

        return result;
    }

    // 增加处理举报的方法 (标记举报为已忽略或已处理)
    public boolean handleReport(Integer reportId, int newStatus) {
        Report report = reportMapper.selectById(reportId);
        if (report == null) return false;
        report.setStatus(newStatus);
        return reportMapper.updateById(report) > 0;
    }


    /**
     * 获取被举报的招领列表 (待处理)
     * 逻辑与 getReportedLostList 几乎一样，只是查询主表时限制 type=2
     */
    @Override
    public List<Map<String, Object>> getReportedFoundList() {
        // 1. 查询所有状态为 0 (待处理) 的举报记录
        QueryWrapper<Report> reportWrapper = new QueryWrapper<>();
        reportWrapper.eq("status", 0);
        List<Report> allReports = reportMapper.selectList(reportWrapper);

        // 2. 统计次数
        Map<Integer, Integer> countMap = new HashMap<>();
        Map<Integer, List<Report>> reportsGroupMap = new HashMap<>();

        for (Report report : allReports) {
            int infoId = report.getTargetInfoId();
            countMap.put(infoId, countMap.getOrDefault(infoId, 0) + 1);
            if (!reportsGroupMap.containsKey(infoId)) {
                reportsGroupMap.put(infoId, new ArrayList<>());
            }
            reportsGroupMap.get(infoId).add(report);
        }

        List<Integer> infoIds = new ArrayList<>(countMap.keySet());
        if (infoIds.isEmpty()) return new ArrayList<>();

        // 3. 批量查询招领详情 (只查 type=2)
        QueryWrapper<LostFoundInfo> infoWrapper = new QueryWrapper<>();
        infoWrapper.in("info_id", infoIds);
        infoWrapper.eq("type", 2); // ⚠️ 关键：只查招领
        List<LostFoundInfo> infos = infoMapper.selectList(infoWrapper);
        infos = fillImages(infos);

        // 4. 组装结果
        List<Map<String, Object>> result = new ArrayList<>();
        for (LostFoundInfo info : infos) {
            int id = info.getInfoId();
            if (countMap.containsKey(id)) {
                int count = countMap.get(id);
                List<Report> repList = reportsGroupMap.get(id);
                repList.sort((a, b) -> b.getReportTime().compareTo(a.getReportTime()));
                Report latestReport = repList.get(0);

                Map<String, Object> map = new HashMap<>();
                map.put("info", info);
                map.put("report", latestReport);
                map.put("reportCount", count); //
                result.add(map);
            }
        }

        // 5. 按次数降序排序
        result.sort((a, b) -> Integer.compare((int)b.get("reportCount"), (int)a.get("reportCount")));

        return result;
    }

    /**
     * 搜索招领列表
     */
    @Override
    public List<LostFoundInfo> searchFoundList(String keyword) {
        String normalUserSql = "SELECT user_id FROM t_user WHERE status = 1";

        QueryWrapper<LostFoundInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("type", 2);
        wrapper.inSql("publisher_id", normalUserSql); //

        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like("item_name", keyword);
        }
        wrapper.orderByDesc("publish_time");

        return fillImages(infoMapper.selectList(wrapper));
    }

    @Override
    public List<LostFoundInfo> getUserPosts(Integer userId) {
        if (userId == null) return new ArrayList<>();
        QueryWrapper<LostFoundInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("publisher_id", userId).orderByDesc("publish_time");
        List<LostFoundInfo> list = infoMapper.selectList(wrapper);
        return fillImages(list);
    }


}