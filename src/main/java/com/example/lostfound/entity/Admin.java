package com.example.lostfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_admin")
public class Admin {
    @TableId(type = IdType.AUTO)
    private Integer adminId;

    private String account;
    private String password;
    private String name;
    private String role;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}