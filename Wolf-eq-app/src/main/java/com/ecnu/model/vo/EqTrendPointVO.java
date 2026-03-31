package com.ecnu.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "情商成长折线图单点数据")
public class EqTrendPointVO {

    @Schema(description = "日期")
    private LocalDate date;

    @Schema(description = "当日总分均值")
    private BigDecimal totalScore;
}
