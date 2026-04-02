package com.ecnu.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "新增朋友圈文案参数")
public class MomentDTO {

    @Schema(description = "内容")
    private String content;

    @Schema(description = "场景描述")
    private String sceneDescription;
}
