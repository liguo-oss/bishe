package com.example.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.lostfound.entity.LostFoundInfo;
import com.example.lostfound.entity.Report;
import com.example.lostfound.entity.User;
import com.example.lostfound.mapper.LostFoundInfoMapper;
import com.example.lostfound.mapper.ReportMapper;
import com.example.lostfound.mapper.UserMapper;
import com.example.lostfound.service.ReportService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements ReportService {

    @Autowired
    private LostFoundInfoMapper infoMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitReport(Integer reporterId, Integer targetInfoId, String title, String content) {
        // 1. 防止重复举报 (同一个用户对同一个帖子只能举报一次)
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Report::getReporterId, reporterId)
                .eq(Report::getTargetInfoId, targetInfoId);
        if (this.count(wrapper) > 0) {
            throw new RuntimeException("您已经举报过该信息了，请勿重复提交。");
        }

        // 2. 获取帖子信息，拿到发布者ID
        LostFoundInfo info = infoMapper.selectById(targetInfoId);
        if (info == null) {
            throw new RuntimeException("该信息不存在");
        }

        // 3. 获取举报者学号
        User reporter = userMapper.selectById(reporterId);
        String reporterSid = (reporter != null) ? reporter.getStudentId() : "未知";

        // 4. 构建举报记录
        Report report = new Report();
        report.setReportTime(java.time.LocalDateTime.now());
        report.setReporterId(reporterId);
        report.setReporterStudentId(reporterSid);
        report.setTargetInfoId(targetInfoId);
        report.setTargetPublisherId(info.getPublisherId());
        report.setReasonTitle(title);
        report.setReasonContent(content);
        report.setStatus(0); // 待处理

        // 5. 保存举报记录
        boolean saveSuccess = this.save(report);

        // 6. 更新原帖子的举报计数 (+1)
        if (saveSuccess) {
            info.setReportCount((info.getReportCount() == null ? 0 : info.getReportCount()) + 1);
            infoMapper.updateById(info);
        }

        return saveSuccess;
    }
}