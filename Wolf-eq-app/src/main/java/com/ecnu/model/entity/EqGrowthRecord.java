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
@Schema(description = "情商成长记录实体类")
public class EqGrowthRecord {

    @Schema(description = "主键 ID")
    private Long id;

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "记录来源：1-诊断扫描, 2-沙盘演练")
    private Integer moduleType;

    @Schema(description = "场景描述/标签")
    private String scenarioDescription;

    @Schema(description = "场景标题")
    private String sceneTitle;

    @Schema(description = "对方身份：直属领导、同事、客户、父母等")
    private String opponentIdentity;

    @Schema(description = "双方关系：向上社交、平级协作、向下社交、亲密关系、萍水相逢等")
    private String relationship;

    @Schema(description = "总得分")
    private Integer totalScore;

    @Schema(description = "自我认知（情绪觉察）")
    private Integer scoreSelfAwareness;

    @Schema(description = "自我管理（情绪调控）")
    private Integer scoreSelfManagement;

    @Schema(description = "社会认知（共情感知）")
    private Integer scoreSocialAwareness;

    @Schema(description = "关系管理（社交互动）")
    private Integer scoreRelationManagement;

    @Schema(description = "评分原因")
    private String reasonText;

    @Schema(description = "成长建议/话术处方")
    private String adviceText;

    @Hidden
    @Schema(description = "逻辑删除标志：0-未删除，1-已删除")
    private Integer isDeleted;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
