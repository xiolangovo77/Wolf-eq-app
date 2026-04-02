package com.ecnu.mapper;

import com.ecnu.annotation.AutoFill;
import com.ecnu.model.entity.ChatRoom;
import com.ecnu.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChatRoomMapper {

    @AutoFill(OperationType.INSERT)
    void insert(ChatRoom chatRoom);

    ChatRoom getByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    ChatRoom getByUserIdAndChatTypeAndConversationId(@Param("userId") Long userId,
                                                     @Param("chatType") Integer chatType,
                                                     @Param("conversationId") String conversationId);

    List<ChatRoom> listByUserIdAndChatType(@Param("userId") Long userId,
                                           @Param("chatType") Integer chatType);

    void updateTitle(@Param("id") Long id,
                     @Param("userId") Long userId,
                     @Param("title") String title);

    void updateLastMessageTime(@Param("userId") Long userId,
                               @Param("chatType") Integer chatType,
                               @Param("conversationId") String conversationId);

    void softDeleteById(@Param("id") Long id, @Param("userId") Long userId);
}
