package com.example.lostfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import java.time.LocalDateTime;

@TableName("t_message")
public class Message {

    @TableId(type = IdType.AUTO)
    private Integer messageId;
    private Integer senderId;
    private Integer receiverId;
    private Integer itemId;
    private Integer itemType;
    private String title;
    private String content;
    private LocalDateTime sendTime;
    private Integer status; // 1:未读, 2:已读

    //
    private String senderNickname;   // 对应 SQL: u.nickname as senderNickname
    private String senderAvatar;     // 对应 SQL: u.avatar as senderAvatar
    private String senderStudentId;  // 对应 SQL: u.student_id as senderStudentId

    private String receiverNickname;   // 对应 SQL: u.nickname as receiverNickname
    private String receiverAvatar;     // 对应 SQL: u.avatar as receiverAvatar
    private String receiverStudentId;  // 对应 SQL: u.student_id as receiverStudentId

    @TableField(exist = false) //
    private Integer senderStatus;

    @TableField(exist = false) //
    private Integer receiverStatus;

    public Integer getSenderStatus() { return senderStatus; }
    public void setSenderStatus(Integer senderStatus) { this.senderStatus = senderStatus; }

    public Integer getReceiverStatus() { return receiverStatus; }
    public void setReceiverStatus(Integer receiverStatus) { this.receiverStatus = receiverStatus; }

    public String getSenderNickname() { return senderNickname; }
    public void setSenderNickname(String senderNickname) { this.senderNickname = senderNickname; }

    public String getSenderAvatar() { return senderAvatar; }
    public void setSenderAvatar(String senderAvatar) { this.senderAvatar = senderAvatar; }

    public String getSenderStudentId() { return senderStudentId; }
    public void setSenderStudentId(String senderStudentId) { this.senderStudentId = senderStudentId; }

    public Integer getMessageId() { return messageId; }
    public void setMessageId(Integer messageId) { this.messageId = messageId; }
    public Integer getSenderId() { return senderId; }
    public void setSenderId(Integer senderId) { this.senderId = senderId; }
    public Integer getReceiverId() { return receiverId; }
    public void setReceiverId(Integer receiverId) { this.receiverId = receiverId; }
    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }
    public Integer getItemType() { return itemType; }
    public void setItemType(Integer itemType) { this.itemType = itemType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getSendTime() { return sendTime; }
    public void setSendTime(LocalDateTime sendTime) { this.sendTime = sendTime; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public String getReceiverNickname() { return receiverNickname; }
    public void setReceiverNickname(String receiverNickname) { this.receiverNickname = receiverNickname; }

    public String getReceiverAvatar() { return receiverAvatar; }
    public void setReceiverAvatar(String receiverAvatar) { this.receiverAvatar = receiverAvatar; }

    public String getReceiverStudentId() { return receiverStudentId; }
    public void setReceiverStudentId(String receiverStudentId) { this.receiverStudentId = receiverStudentId; }
}