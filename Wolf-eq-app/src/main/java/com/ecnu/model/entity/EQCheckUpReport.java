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
@Schema(description = "情商体检报告")
public class EQCheckUpReport {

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
}
