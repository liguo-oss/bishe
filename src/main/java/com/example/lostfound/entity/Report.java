package com.example.lostfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.Date; // 如果数据库是 datetime，用 Date 或 LocalDateTime 都可以，MP 能自动转换

@Data
@TableName("t_report")
public class Report {

    @TableId(type = IdType.AUTO)
    private Integer reportId;           // 对应 report_id

    private Integer reporterId;         // 对应 reporter_id
    private String reporterStudentId;   // 对应 reporter_student_id
    private Integer targetInfoId;       // 对应 target_info_id (之前错写成了 infoId)
    private Integer targetPublisherId;  // 对应 target_publisher_id
    private String reasonTitle;         // 对应 reason_title
    private String reasonContent;       // 对应 reason_content

    private LocalDateTime reportTime;   // 对应 report_time (MP 会自动处理类型转换)

    private Integer status;             // 对应 status (0:待处理, 1:已处理)
}