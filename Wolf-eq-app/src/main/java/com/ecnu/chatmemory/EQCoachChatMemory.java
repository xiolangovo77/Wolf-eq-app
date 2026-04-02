package com.ecnu.chatmemory;

import com.ecnu.constant.ChatType;
import com.ecnu.constant.CoachMessageRole;
import com.ecnu.context.BaseContext;
import com.ecnu.mapper.MessageMapper;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 基于 Postgres(message 表) 持久化的对话记忆
 */
@Component
public class EQCoachChatMemory implements ChatMemory {

    @Resource
    private MessageMapper messageMapper;

    @Override
    public void add(String conversationId, List<Message> messages) {
        if (messages == null || messages.isEmpty() || BaseContext.getCurrentId() == null) {
            return;
        }
        for (Message springAiMessage : messages) {
            if (springAiMessage == null || springAiMessage.getText() == null) {
                continue;
            }
            com.ecnu.model.entity.Message dbMessage = com.ecnu.model.entity.Message.builder()
                    .userId(BaseContext.getCurrentId())
                    .chatType(ChatType.EQ_COACH)
                    .conversationId(conversationId)
                    .role(toRole(springAiMessage.getMessageType()))
                    .content(springAiMessage.getText())
                    .build();
            messageMapper.insert(dbMessage);
        }
    }

    @Override
    public List<Message> get(String conversationId, int lastN) {
        if (BaseContext.getCurrentId() == null || lastN <= 0) {
            return List.of();
        }
        List<com.ecnu.model.entity.Message> storedMessages =
                messageMapper.listByUserIdAndChatTypeAndConversationId(
                        BaseContext.getCurrentId(),
                        ChatType.EQ_COACH,
                        conversationId
                );
        if (storedMessages == null || storedMessages.isEmpty()) {
            return List.of();
        }

        List<com.ecnu.model.entity.Message> orderedMessages = new ArrayList<>(storedMessages);
        // Mapper 按 id DESC 返回，这里反转成时间正序
        Collections.reverse(orderedMessages);

        int fromIndex = Math.max(0, orderedMessages.size() - lastN);
        List<Message> result = new ArrayList<>();
        for (int i = fromIndex; i < orderedMessages.size(); i++) {
            com.ecnu.model.entity.Message dbMessage = orderedMessages.get(i);
            if (CoachMessageRole.USER.equals(dbMessage.getRole())) {
                result.add(new UserMessage(dbMessage.getContent()));
            } else {
                result.add(new AssistantMessage(dbMessage.getContent()));
            }
        }
        return result;
    }

    @Override
    public void clear(String conversationId) {
        if (BaseContext.getCurrentId() == null) {
            return;
        }
        messageMapper.deleteByConversationId(BaseContext.getCurrentId(), ChatType.EQ_COACH, conversationId);
    }

    private Integer toRole(MessageType messageType) {
        if (MessageType.USER.equals(messageType)) {
            return CoachMessageRole.USER;
        }
        return CoachMessageRole.Coach;
    }
}
