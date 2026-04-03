package com.ecnu.service;

import com.ecnu.model.entity.Message;

import java.util.List;

public interface MessageService {

    void insert(Message message);

    void deleteById(Long id);

    Message getById(Long id);

    List<Message> listByChatType(Integer chatType);

    List<Message> listByConversationId(Integer chatType, String conversationId);
}
