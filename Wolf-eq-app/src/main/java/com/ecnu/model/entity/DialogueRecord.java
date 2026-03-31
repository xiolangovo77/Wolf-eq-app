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
@Schema(description = "沙盘多轮对话记录实体类")
public class DialogueRecord {

    @Schema(description = "主键 ID")
    private Long id;

    @Schema(description = "聊天室 ID")
    private Long chatRoomId;

    @Schema(description = "关联的情商记录 ID")
    private Long recordId;

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "对话轮次")
    private Integer roundNum;

    @Schema(description = "角色：user-用户, npc-AI考官")
    private String role;

    @Schema(description = "对话内容")
    private String content;

    @Schema(description = "NPC 当前情绪值/血条")
    private Integer npcEmotionScore;

    @Hidden
    @Schema(description = "逻辑删除标志：0-未删除，1-已删除")
    private Integer isDeleted;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
