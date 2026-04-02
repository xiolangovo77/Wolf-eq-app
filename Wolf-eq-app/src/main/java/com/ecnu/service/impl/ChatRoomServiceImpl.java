package com.ecnu.service.impl;

import com.ecnu.constant.ChatType;
import com.ecnu.context.BaseContext;
import com.ecnu.mapper.ChatRoomMapper;
import com.ecnu.mapper.MessageMapper;
import com.ecnu.model.dto.ChatRoomCreateDTO;
import com.ecnu.model.dto.ChatRoomListQueryDTO;
import com.ecnu.model.dto.ChatRoomUpdateDTO;
import com.ecnu.model.entity.ChatRoom;
import com.ecnu.model.vo.ChatRoomVO;
import com.ecnu.service.ChatRoomService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ChatRoomServiceImpl implements ChatRoomService {

    private static final int CONVERSATION_ID_MAX_LEN = 64;
    private static final int TITLE_MAX_LEN = 200;

    @Resource
    private ChatRoomMapper chatRoomMapper;

    @Resource
    private MessageMapper messageMapper;

    @Override
    public ChatRoomVO create(ChatRoomCreateDTO dto) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        Integer chatType = dto.getChatType() != null ? dto.getChatType() : ChatType.EQ_COACH;

        String conversationId = StringUtils.trimToNull(dto.getConversationId());
        if (conversationId == null) {
            conversationId = UUID.randomUUID().toString();
        }
        if (conversationId.length() > CONVERSATION_ID_MAX_LEN) {
            throw new RuntimeException("会话 ID 长度不能超过 " + CONVERSATION_ID_MAX_LEN);
        }

        ChatRoom existing = chatRoomMapper.getByUserIdAndChatTypeAndConversationId(userId, chatType, conversationId);
        if (existing != null) {
            throw new RuntimeException("该会话已存在");
        }

        String title = normalizeTitle(dto.getTitle());

        ChatRoom row = ChatRoom.builder()
                .userId(userId)
                .chatType(chatType)
                .conversationId(conversationId)
                .title(title)
                .build();
        chatRoomMapper.insert(row);

        ChatRoom saved = chatRoomMapper.getByUserIdAndChatTypeAndConversationId(userId, chatType, conversationId);
        return toVo(saved);
    }

    @Override
    public List<ChatRoomVO> list(ChatRoomListQueryDTO dto) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        Integer chatType = dto != null && dto.getChatType() != null ? dto.getChatType() : ChatType.EQ_COACH;
        List<ChatRoom> rows = chatRoomMapper.listByUserIdAndChatType(userId, chatType);
        return rows.stream().map(this::toVo).collect(Collectors.toList());
    }

    @Override
    public void updateTitle(ChatRoomUpdateDTO dto) {
        if (dto == null || dto.getId() == null) {
            throw new RuntimeException("会话 ID 不能为空");
        }
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        ChatRoom room = chatRoomMapper.getByIdAndUserId(dto.getId(), userId);
        if (room == null) {
            throw new RuntimeException("会话不存在");
        }
        String title = normalizeTitle(dto.getTitle());
        chatRoomMapper.updateTitle(dto.getId(), userId, title);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) {
            throw new RuntimeException("会话 ID 不能为空");
        }
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        ChatRoom room = chatRoomMapper.getByIdAndUserId(id, userId);
        if (room == null) {
            throw new RuntimeException("会话不存在");
        }
        messageMapper.deleteByConversationId(userId, room.getChatType(), room.getConversationId());
        chatRoomMapper.softDeleteById(id, userId);
    }

    @Override
    public void updateLastMessageTime(Long userId, Integer chatType, String conversationId) {
        if (userId == null || chatType == null || StringUtils.isBlank(conversationId)) {
            return;
        }
        chatRoomMapper.updateLastMessageTime(userId, chatType, conversationId.trim());
    }

    private ChatRoomVO toVo(ChatRoom e) {
        if (e == null) {
            return null;
        }
        return ChatRoomVO.builder()
                .id(e.getId())
                .conversationId(e.getConversationId())
                .chatType(e.getChatType())
                .title(e.getTitle())
                .lastMessageTime(e.getLastMessageTime())
                .createTime(e.getCreateTime())
                .build();
    }

    private static String normalizeTitle(String title) {
        if (title == null) {
            return null;
        }
        String t = title.trim();
        if (t.isEmpty()) {
            return null;
        }
        if (t.length() > TITLE_MAX_LEN) {
            return t.substring(0, TITLE_MAX_LEN);
        }
        return t;
    }
}
