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
@Schema(description = "情商教练聊天参数")
public class EQCoachDTO {
    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "会话ID")
    private String conversationId;
}
