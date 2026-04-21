package com.example.lostfound.service.impl;

import com.example.lostfound.entity.Message;
import com.example.lostfound.mapper.MessageMapper;
import com.example.lostfound.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Override
    public boolean sendMessage(Message message) {
        if(message.getSenderId().equals(message.getReceiverId())){
            return false; // 不能发给自己
        }
        message.setSendTime(LocalDateTime.now());
        message.setStatus(1); // 默认未读
        return messageMapper.insert(message) > 0;
    }

    @Override
    public List<Message> getReceivedMessages(Integer userId) {
        return messageMapper.selectReceived(userId);
    }

    @Override
    public List<Message> getSentMessages(Integer userId) {
        return messageMapper.selectSent(userId);
    }

    @Override
    public boolean markAsRead(Integer messageId) {
        return messageMapper.markAsRead(messageId) > 0;
    }

    @Override
    public List<Message> getReceivedMessagesWithUserInfo(Integer userId) {
        return messageMapper.selectReceivedWithUserInfo(userId);
    }

    @Override
    public List<Message> searchReceivedMessages(Integer userId, String keyword) {
        return messageMapper.searchReceived(userId, keyword);
    }

    @Override
    public List<Message> getSentMessagesWithUserInfo(Integer userId) {
        return messageMapper.selectSentWithUserInfo(userId);
    }


}