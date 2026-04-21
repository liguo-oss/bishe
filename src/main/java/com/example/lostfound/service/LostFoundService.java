package com.example.lostfound.service;

import com.example.lostfound.entity.LostFoundInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;
import java.util.Map;

public interface LostFoundService {
    // 发布通用接口
    boolean publishInfo(LostFoundInfo info, List<String> imageUrls);

    // 列表接口
    List<LostFoundInfo> getFoundList();
    List<LostFoundInfo> getLostList();
    List<LostFoundInfo> getMyPosts(Integer userId);

    // 根据 ID 获取详情 (通用，自动判断是招领还是失物)
    LostFoundInfo getDetailById(Integer infoId);

    boolean updateInfo(LostFoundInfo info, List<String> newImageUrls);

    boolean deleteInfo(Integer id);

    // 在接口中增加这个方法
    List<LostFoundInfo> searchLostList(String keyword);
    // 增加获取被举报帖子的方法 (返回带有举报信息的包装对象，或者简单点，直接返回帖子列表，前端再查举报？
// 为了简单，我们让 Service 返回一个 Map 列表，包含帖子信息和最新的举报信息)
    List<Map<String, Object>> getReportedLostList();

    List<Map<String, Object>> getReportedFoundList();
    List<LostFoundInfo> searchFoundList(String keyword);

    List<LostFoundInfo> getUserPosts(Integer userId);

}