package com.example.lostfound.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.lostfound.entity.Feedback;

/**
 * 反馈服务接口
 * 继承 IService<Feedback> 后，自动拥有 list, getById, save, updateById, removeById 等方法
 */
public interface FeedbackService extends IService<Feedback> {

    /**
     * 提交反馈 (自定义业务方法)
     */
    boolean submitFeedback(Integer userId, String content, String imageUrl);
}