package com.ecnu.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "情商四维能力雷达图数据")
public class EqAbilityRadarVO {

    @Schema(description = "自我认知（情绪觉察）均值")
    private BigDecimal scoreSelfAwareness;

    @Schema(description = "自我管理（情绪调控）均值")
    private BigDecimal scoreSelfManagement;

    @Schema(description = "社会认知（共情感知）均值")
    private BigDecimal scoreSocialAwareness;

    @Schema(description = "关系管理（社交互动）均值")
    private BigDecimal scoreRelationManagement;
}
