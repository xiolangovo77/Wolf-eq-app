package com.ecnu.model.vo;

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
@Schema(description = "聊天会话信息")
public class ChatRoomVO {

    @Schema(description = "主键 ID")
    private Long id;

    @Schema(description = "会话 ID（前端发消息时作为 conversationId）")
    private String conversationId;

    @Schema(description = "聊天类型")
    private Integer chatType;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "最后一条消息时间")
    private LocalDateTime lastMessageTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
