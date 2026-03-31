package com.ecnu.model.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "沙盘NPC回答结果")
public class SandTableNPCAnswer {
    @Schema(description = "对话消息")
    private SandTableMessage message;

    @Schema(description = "NPC 当前情绪值/血条")
    private Integer npcEmotionScore;
}
