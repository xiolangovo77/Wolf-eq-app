package com.ecnu.model.dto;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "沙盘用户对话记录实体类")
public class SandTableUserMessage {
    @Schema(description = "聊天室 ID")
    private Long chatRoomId;

    @Schema(description = "对话轮次")
    private Integer roundNum;

    @Schema(description = "对话内容")
    private String content;

    @Schema(description = "NPC 当前情绪值/血条")
    private Integer npcEmotionScore;
}
