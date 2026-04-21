package com.example.lostfound.service;

import com.example.lostfound.entity.Message;
import java.util.List;

public interface MessageService {
    boolean sendMessage(Message message);
    List<Message> getReceivedMessages(Integer userId);
    List<Message> getSentMessages(Integer userId);
    boolean markAsRead(Integer messageId);

    List<Message> getReceivedMessagesWithUserInfo(Integer userId);
    List<Message> searchReceivedMessages(Integer userId, String keyword);
    List<Message> getSentMessagesWithUserInfo(Integer userId);
}