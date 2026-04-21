package com.example.lostfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lostfound.entity.SystemNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface SystemNoticeMapper extends BaseMapper<SystemNotice> {

    // 增加浏览量
    @Update("UPDATE system_notice SET view_count = view_count + 1 WHERE notice_id = #{noticeId}")
    void incrementViewCount(Integer noticeId);
}