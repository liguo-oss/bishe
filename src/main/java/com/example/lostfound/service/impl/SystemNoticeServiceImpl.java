package com.example.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.lostfound.entity.SystemNotice;
import com.example.lostfound.mapper.SystemNoticeMapper;
import com.example.lostfound.service.SystemNoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SystemNoticeServiceImpl implements SystemNoticeService {

    @Autowired
    private SystemNoticeMapper noticeMapper;

    @Override
    public List<SystemNotice> getAllNotices() {
        QueryWrapper<SystemNotice> wrapper = new QueryWrapper<>();
        // 排序规则：置顶的在前 (is_pinned DESC)，然后按发布时间倒序
        wrapper.orderByDesc("is_pinned", "publish_time");
        return noticeMapper.selectList(wrapper);
    }

    @Override
    public SystemNotice getNoticeDetail(Integer id) {
        SystemNotice notice = noticeMapper.selectById(id);
        if (notice != null) {
            // 异步或同步增加浏览量
            noticeMapper.incrementViewCount(id);
            notice.setViewCount(notice.getViewCount() + 1); // 返回给前端即时显示
        }
        return notice;
    }

    @Override
    @Transactional
    public void publishNotice(SystemNotice notice, Integer adminId) {
        notice.setPublisherId(adminId);
        notice.setPublishTime(LocalDateTime.now());
        notice.setViewCount(0);
        if (notice.getIsPinned() == null) notice.setIsPinned(0);
        noticeMapper.insert(notice);
    }

    @Override
    public void updateNotice(SystemNotice notice) {
        // 只更新允许修改的字段
        UpdateWrapper<SystemNotice> wrapper = new UpdateWrapper<>();
        wrapper.eq("notice_id", notice.getNoticeId());
        wrapper.set("title", notice.getTitle())
                .set("content", notice.getContent())
                .set("image_url", notice.getImageUrl())
                .set("is_pinned", notice.getIsPinned());
        noticeMapper.update(null, wrapper);
    }

    @Override
    public void deleteNotice(Integer id) {
        noticeMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void togglePin(Integer id) {
        SystemNotice notice = noticeMapper.selectById(id);
        if (notice != null) {
            int newStatus = (notice.getIsPinned() == 1) ? 0 : 1;
            UpdateWrapper<SystemNotice> wrapper = new UpdateWrapper<>();
            wrapper.eq("notice_id", id);
            wrapper.set("is_pinned", newStatus);
            noticeMapper.update(null, wrapper);
        }
    }
}