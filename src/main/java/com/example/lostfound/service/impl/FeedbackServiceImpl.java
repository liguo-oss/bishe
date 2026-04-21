package com.example.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.lostfound.entity.Feedback;
import com.example.lostfound.mapper.FeedbackMapper;
import com.example.lostfound.service.FeedbackService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class FeedbackServiceImpl extends ServiceImpl<FeedbackMapper, Feedback> implements FeedbackService {

    @Override
    public boolean submitFeedback(Integer userId, String content, String imageUrl) {
        try {
            Feedback feedback = new Feedback();
            feedback.setUserId(userId);
            feedback.setContent(content);
            feedback.setImageUrl(imageUrl); // 如果没图片，这里传 null 也没问题
            feedback.setSubmitTime(LocalDateTime.now());
            feedback.setStatus(1); // 1 = 未处理

            // 调用父类 (ServiceImpl) 提供的 save 方法
            return this.save(feedback);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}