package com.example.lostfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
// 【新增导入】
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
@TableName("t_lost_found_info")
public class LostFoundInfo {
    @TableId(type = IdType.AUTO)
    private Integer infoId;

    private Integer publisherId;
    private Integer type; // 1失物 2招领
    private String itemName;
    private String features;
    private Date foundTime;
    private Date publishTime;
    private Integer status;
    private String locationAddress;
    private String locationCoordinates;

    private Integer reportCount; // 被举报次数

    //  @TableField(exist = false)
    // 告诉 MyBatis-Plus：这个字段是虚拟的，是用来存图片列表的，数据库表里没有这一列，千万别去查！
    @TableField(exist = false)
    private List<String> imageUrls;
}