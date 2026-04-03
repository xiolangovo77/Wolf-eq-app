package com.ecnu.controller.user;

import com.ecnu.model.dto.MessageListQueryDTO;
import com.ecnu.model.entity.Message;
import com.ecnu.result.Result;
import com.ecnu.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user/chat/message")
@Slf4j
@Tag(name = "C端聊天消息")
public class MessageController {

    @Resource
    private MessageService messageService;

    @PostMapping("/list")
    @Operation(summary = "按会话查询历史消息")
    public Result<List<Message>> list(@RequestBody MessageListQueryDTO dto) {
        log.info("查询历史消息: {}", dto);
        if (dto == null || StringUtils.isBlank(dto.getConversationId())) {
            throw new RuntimeException("conversationId不能为空");
        }
        List<Message> list = messageService.listByConversationId(
                dto.getChatType(),
                dto.getConversationId().trim()
        );
        return Result.success(list);
    }
}
