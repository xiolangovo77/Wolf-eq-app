package com.ecnu.model.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "沙盘聊天室参数")
public class SandTableChat {

    @Schema(description = "聊天室 ID")
    private Long chatRoomId;

    @Schema(description = "场景标题")
    private String sceneTitle;

    @Schema(description = "场景描述/标签")
    private String scenarioDescription;

    @Schema(description = "对方身份：直属领导、同事、客户、父母等")
    private String opponentIdentity;

    @Schema(description = "双方关系：向上社交、平级协作、向下社交、亲密关系、萍水相逢等")
    private String relationship;

    @Schema(description = "对方开场白")
    private String opponentSay;

    @Schema(description = "NPC 当前情绪值/血条")
    private Integer npcEmotionScore;

    @Schema(description = "对话内容")
    private List<SandTableMessage> messages;
}
