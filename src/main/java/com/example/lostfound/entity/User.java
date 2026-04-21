package com.example.lostfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data // Lombok 自动生成 Getter/Setter
@TableName("t_user") // 对应数据库表名
public class User {
    @TableId(type = IdType.AUTO) // 主键自增
    private Integer userId;

    private String studentId; // 学号
    private String phone;     // 手机号
    private String password;  // 密码
    private String nickname;  // 昵称
    private String avatar;
    private String gender;
    private String bio;

    @TableField(fill = FieldFill.INSERT) // 插入时自动填充
    private LocalDateTime registerTime;

    private Integer status; // 1正常 2禁用

    private LocalDateTime lastLogin;
}