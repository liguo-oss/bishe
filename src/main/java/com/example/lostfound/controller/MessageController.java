package com.example.lostfound.controller;

import com.example.lostfound.entity.Message;
import com.example.lostfound.entity.User;
import com.example.lostfound.service.MessageService;
import com.example.lostfound.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/message")
@CrossOrigin
public class MessageController {

    @Autowired
    private MessageService messageService;

    /**
     * 发送站内信
     */
    @PostMapping("/send")
    public Result<?> sendMessage(@RequestBody Map<String, Object> payload, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error("请先登录");
        }

        Integer currentUserId = currentUser.getUserId();
        try {
            Message msg = new Message();
            msg.setSenderId(currentUserId);

            Object receiverIdObj = payload.get("receiverId");
            Object itemIdObj = payload.get("itemId");
            Object itemTypeObj = payload.get("itemType");

            Integer receiverId = (receiverIdObj instanceof Number) ? ((Number) receiverIdObj).intValue() : Integer.parseInt(receiverIdObj.toString());
            Integer itemId = (itemIdObj instanceof Number) ? ((Number) itemIdObj).intValue() : Integer.parseInt(itemIdObj.toString());
            Integer itemType = (itemIdObj instanceof Number) ? ((Number) itemTypeObj).intValue() : Integer.parseInt(itemTypeObj.toString());

            msg.setReceiverId(receiverId);
            msg.setItemId(itemId);
            msg.setItemType(itemType);
            msg.setTitle((String) payload.get("title"));
            msg.setContent((String) payload.get("content"));

            if (msg.getSenderId().equals(msg.getReceiverId())) {
                return Result.error("不能给自己发消息哦~");
            }

            boolean success = messageService.sendMessage(msg);
            return success ? Result.success("消息发送成功！") : Result.error("发送失败。");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("系统异常：" + e.getMessage());
        }
    }

    @GetMapping("/inbox")
    public Result<?> getInbox(@RequestParam(required = false) String keyword, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error("请先登录");
        }

        List<Message> messages;
        if (keyword != null && !keyword.trim().isEmpty()) {
            messages = messageService.searchReceivedMessages(currentUser.getUserId(), keyword.trim());
        } else {
            messages = messageService.getReceivedMessagesWithUserInfo(currentUser.getUserId());
        }

        return Result.success(messages);
    }

    /**
     * 获取单条消息详情，并自动标记为已读
     */
    @GetMapping("/detail")
    public Result<?> getMessageDetail(@RequestParam Integer messageId, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error("请先登录");
        }

        // 先查收件箱
        List<Message> received = messageService.getReceivedMessages(currentUser.getUserId());
        Message msg = received.stream().filter(m -> m.getMessageId().equals(messageId)).findFirst().orElse(null);

        // 如果收件箱没有，查发件箱（允许查看自己发出的消息详情）
        if (msg == null) {
            List<Message> sent = messageService.getSentMessages(currentUser.getUserId());
            msg = sent.stream().filter(m -> m.getMessageId().equals(messageId)).findFirst().orElse(null);
        }

        if (msg == null) {
            return Result.error("消息不存在或无权查看");
        }

        // 如果是接收者且未读，标记为已读
        if (msg.getReceiverId().equals(currentUser.getUserId()) && msg.getStatus() == 1) {
            messageService.markAsRead(messageId);
            msg.setStatus(2);
        }

        return Result.success(msg);
    }

    /**
     * 统计未读消息数量
     */
    @GetMapping("/unread-count")
    public Result<?> getUnreadCount(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.success(0);
        }
        List<Message> messages = messageService.getReceivedMessages(currentUser.getUserId());
        long count = messages.stream().filter(m -> m.getStatus() == 1).count();
        return Result.success(count);
    }

    /**
     * 获取我的发件箱列表
     */
    @GetMapping("/sent")
    public Result<?> getSentBox(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error("请先登录");
        }
        // 直接使用新写的带用户信息的查询
        List<Message> messages = messageService.getSentMessagesWithUserInfo(currentUser.getUserId());
        return Result.success(messages);
    }
}