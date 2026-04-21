package com.example.lostfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lostfound.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    /**
     * 查询收件箱列表（带头像、昵称、【状态】）
     */
    @Select("SELECT m.*, " +
            "       u.nickname as senderNickname, " +
            "       u.avatar as senderAvatar, " +
            "       u.student_id as senderStudentId, " +
            "       u.status as senderStatus " + // 选出状态
            "FROM t_message m " +
            "LEFT JOIN t_user u ON m.sender_id = u.user_id " +
            "WHERE m.receiver_id = #{userId} " +
            "ORDER BY m.status ASC, m.send_time DESC")
    List<Message> selectReceivedWithUserInfo(Integer userId);

    /**
     * 查询发件箱列表（带接收者信息、【状态】）
     */
    @Select("SELECT m.*, " +
            "       u.nickname as receiverNickname, " +
            "       u.avatar as receiverAvatar, " +
            "       u.student_id as receiverStudentId, " +
            "       u.status as receiverStatus " + // 选出状态
            "FROM t_message m " +
            "LEFT JOIN t_user u ON m.receiver_id = u.user_id " +
            "WHERE m.sender_id = #{userId} " +
            "ORDER BY m.send_time DESC")
    List<Message> selectSentWithUserInfo(Integer userId);

    /**
     * 搜索收件箱（带【状态】）
     */
    @Select("<script>" +
            "SELECT m.*, " +
            "       u.nickname as senderNickname, " +
            "       u.avatar as senderAvatar, " +
            "       u.student_id as senderStudentId, " +
            "       u.status as senderStatus " + // 选出状态
            "FROM t_message m " +
            "LEFT JOIN t_user u ON m.sender_id = u.user_id " +
            "WHERE m.receiver_id = #{userId} " +
            "<if test=\"keyword != null and keyword != ''\">" +
            " AND (u.nickname LIKE CONCAT('%', #{keyword}, '%') " +
            " OR m.title LIKE CONCAT('%', #{keyword}, '%') " +
            " OR m.content LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            " ORDER BY m.status ASC, m.send_time DESC" +
            "</script>")
    List<Message> searchReceived(@Param("userId") Integer userId, @Param("keyword") String keyword);


    @Select("SELECT * FROM t_message WHERE receiver_id = #{userId} ORDER BY send_time DESC")
    List<Message> selectReceived(Integer userId);

    @Select("SELECT * FROM t_message WHERE sender_id = #{userId} ORDER BY send_time DESC")
    List<Message> selectSent(Integer userId);

    @Update("UPDATE t_message SET status = 2 WHERE message_id = #{messageId}")
    int markAsRead(Integer messageId);
}