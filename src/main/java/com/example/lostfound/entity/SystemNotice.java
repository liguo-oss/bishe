package com.example.lostfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("system_notice")
public class SystemNotice {
    @TableId(type = IdType.AUTO)
    private Integer noticeId;

    private Integer publisherId;

    private String title;

    private String content;

    private String imageUrl; // 新增封面图

    private LocalDateTime publishTime;

    private Integer isPinned; // 0 or 1

    private Integer viewCount; // 浏览量

    private LocalDateTime expireTime;
}