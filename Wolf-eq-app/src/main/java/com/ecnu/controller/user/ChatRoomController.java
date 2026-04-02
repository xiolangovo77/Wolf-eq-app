package com.ecnu.controller.user;

import com.ecnu.model.dto.ChatRoomCreateDTO;
import com.ecnu.model.dto.ChatRoomListQueryDTO;
import com.ecnu.model.dto.ChatRoomUpdateDTO;
import com.ecnu.model.vo.ChatRoomVO;
import com.ecnu.result.Result;
import com.ecnu.service.ChatRoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/chat/room")
@Slf4j
@Tag(name = "C端聊天会话（房间）")
public class ChatRoomController {

    @Resource
    private ChatRoomService chatRoomService;

    @PostMapping("/create")
    @Operation(summary = "创建会话")
    public Result<ChatRoomVO> create(@RequestBody ChatRoomCreateDTO dto) {
        log.info("创建聊天会话: {}", dto);
        ChatRoomVO vo = chatRoomService.create(dto);
        return Result.success(vo);
    }

    @PostMapping("/list")
    @Operation(summary = "会话列表")
    public Result<List<ChatRoomVO>> list(@RequestBody(required = false) ChatRoomListQueryDTO dto) {
        log.info("聊天会话列表: {}", dto);
        List<ChatRoomVO> list = chatRoomService.list(dto != null ? dto : new ChatRoomListQueryDTO());
        return Result.success(list);
    }

    @PutMapping("/update")
    @Operation(summary = "更新会话标题")
    public Result<Void> updateTitle(@RequestBody ChatRoomUpdateDTO dto) {
        log.info("更新聊天会话: {}", dto);
        chatRoomService.updateTitle(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除会话（同时软删除该会话下消息）")
    public Result<Void> delete(@PathVariable("id") Long id) {
        log.info("删除聊天会话 id={}", id);
        chatRoomService.delete(id);
        return Result.success();
    }
}
