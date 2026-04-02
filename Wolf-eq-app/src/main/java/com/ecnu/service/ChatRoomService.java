package com.ecnu.service;

import com.ecnu.model.dto.ChatRoomCreateDTO;
import com.ecnu.model.dto.ChatRoomListQueryDTO;
import com.ecnu.model.dto.ChatRoomUpdateDTO;
import com.ecnu.model.vo.ChatRoomVO;

import java.util.List;

public interface ChatRoomService {

    ChatRoomVO create(ChatRoomCreateDTO dto);

    List<ChatRoomVO> list(ChatRoomListQueryDTO dto);

    void updateTitle(ChatRoomUpdateDTO dto);

    void delete(Long id);

    /**
     * 会话产生新消息后更新排序时间（供 AI 聊天等内部调用）
     */
    void updateLastMessageTime(Long userId, Integer chatType, String conversationId);
}
