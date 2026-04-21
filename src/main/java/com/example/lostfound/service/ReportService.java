package com.example.lostfound.service;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.lostfound.entity.Report;

public interface ReportService extends IService<Report> {
    /**
     * 提交举报
     * @param reporterId 举报人ID
     * @param targetInfoId 目标帖子ID
     * @param title 标题
     * @param content 内容
     * @return 是否成功
     */
    boolean submitReport(Integer reporterId, Integer targetInfoId, String title, String content);
}