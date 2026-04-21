package com.example.lostfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_feedback")
public class Feedback {
    @TableId(type = IdType.AUTO)
    private Integer feedbackId;

    private Integer userId;       // 反馈人ID
    private String content;       // 反馈内容
    private String imageUrl;      // 图片URL (Base64)
    private LocalDateTime submitTime; // 提交时间
    private Integer status;       // 状态 (1:未处理, 2:已处理)
}