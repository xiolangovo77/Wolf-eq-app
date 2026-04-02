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
@Schema(description = "聊天会话列表查询")
public class ChatRoomListQueryDTO {

    @Schema(description = "聊天类型，默认 1-情商教练")
    private Integer chatType;
}
