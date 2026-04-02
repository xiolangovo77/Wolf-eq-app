package com.ecnu.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "创建聊天会话")
public class ChatRoomCreateDTO {

    @Schema(description = "聊天类型，默认 1-情商教练")
    private Integer chatType;

    @Schema(description = "会话 ID，不传则服务端生成 UUID")
    private String conversationId;

    @Schema(description = "标题，可空")
    private String title;
}
