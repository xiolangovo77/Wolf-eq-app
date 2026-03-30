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
@Schema(description = "扫地雷参数")
public class SweepMines {

    @Schema(description = "场景描述/标签")
    private String scenarioDescription;

    @Schema(description = "对方身份：直属领导、同事、客户、父母等")
    private String opponentIdentity;

    @Schema(description = "双方关系：向上社交、平级协作、向下社交、亲密关系、萍水相逢等")
    private String relationship;

    @Schema(description = "对方的话")
    private String opponentSay;

    @Schema(description = "自己说的话")
    private String selfSay;
}
