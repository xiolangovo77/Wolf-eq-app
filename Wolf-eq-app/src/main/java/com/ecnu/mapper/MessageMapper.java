package com.ecnu.mapper;

import com.ecnu.annotation.AutoFill;
import com.ecnu.model.entity.Message;
import com.ecnu.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MessageMapper {

    @AutoFill(OperationType.INSERT)
    void insert(Message message);

    Message getById(@Param("id") Long id, @Param("userId") Long userId);

    List<Message> listByUserIdAndChatType(@Param("userId") Long userId, @Param("chatType") Integer chatType);

    List<Message> listByUserIdAndChatTypeAndConversationId(@Param("userId") Long userId,
                                                            @Param("chatType") Integer chatType,
                                                            @Param("conversationId") String conversationId);

    void deleteById(@Param("id") Long id, @Param("userId") Long userId);

    void deleteByConversationId(@Param("userId") Long userId,
                                @Param("chatType") Integer chatType,
                                @Param("conversationId") String conversationId);
}
