package com.example.lostfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lostfound.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper // 告诉 Spring 这是一个数据库操作接口
public interface UserMapper extends BaseMapper<User> {
    // 这里不需要写任何代码！BaseMapper 已经帮我们实现了增删改查
    // 如果需要特殊SQL，以后再加
}