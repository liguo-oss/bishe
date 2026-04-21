package com.example.lostfound.service;

import com.example.lostfound.entity.SystemNotice;
import java.util.List;
import java.util.Map;

public interface SystemNoticeService {
    List<SystemNotice> getAllNotices(); // 获取列表 (已排序)
    SystemNotice getNoticeDetail(Integer id); // 获取详情 (增加浏览)
    void publishNotice(SystemNotice notice, Integer adminId); // 发布
    void updateNotice(SystemNotice notice); // 修改
    void deleteNotice(Integer id); // 删除
    void togglePin(Integer id); // 切换置顶状态
}