package com.example.lostfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("t_item_image")
public class ItemImage {
    @TableId(type = IdType.AUTO)
    private Integer imageId;
    private Integer infoId;
    private String imageUrl;
    private Date uploadTime;
}