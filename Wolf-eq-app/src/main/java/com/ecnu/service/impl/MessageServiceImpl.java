package com.ecnu.service.impl;

import com.ecnu.constant.ChatType;
import com.ecnu.context.BaseContext;
import com.ecnu.mapper.MessageMapper;
import com.ecnu.model.entity.Message;
import com.ecnu.service.MessageService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    @Resource
    private MessageMapper messageMapper;

    @Override
    public void insert(Message message) {
        if (message == null) {
            return;
        }
        message.setUserId(BaseContext.getCurrentId());
        if (message.getChatType() == null) {
            message.setChatType(ChatType.EQ_COACH);
        }
        if (message.getConversationId() == null || message.getConversationId().isBlank()) {
            message.setConversationId("default");
        }
        messageMapper.insert(message);
    }

    @Override
    public void deleteById(Long id) {
        messageMapper.deleteById(id, BaseContext.getCurrentId());
    }

    @Override
    public Message getById(Long id) {
        return messageMapper.getById(id, BaseContext.getCurrentId());
    }

    @Override
    public List<Message> listByChatType(Integer chatType) {
        if (chatType == null) {
            chatType = ChatType.EQ_COACH;
        }
        return messageMapper.listByUserIdAndChatType(BaseContext.getCurrentId(), chatType);
    }

    @Override
    public List<Message> listByConversationId(Integer chatType, String conversationId) {
        if (chatType == null) {
            chatType = ChatType.EQ_COACH;
        }
        List<Message> list = messageMapper.listByUserIdAndChatTypeAndConversationId(
                BaseContext.getCurrentId(), chatType, conversationId
        );
        if (list == null || list.isEmpty()) {
            return List.of();
        }
        Collections.reverse(list);
        return list;
    }
}
