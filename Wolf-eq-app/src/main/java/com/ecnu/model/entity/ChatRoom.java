package com.ecnu.model.entity;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "聊天会话/房间")
public class ChatRoom {

    @Schema(description = "主键 ID")
    private Long id;

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "聊天类型，与 message.chat_type 一致")
    private Integer chatType;

    @Schema(description = "会话 ID，与 message.conversation_id 一致")
    private String conversationId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "最后一条消息时间")
    private LocalDateTime lastMessageTime;

    @Hidden
    @Schema(description = "逻辑删除：0-未删除，1-已删除")
    private Integer isDeleted;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
