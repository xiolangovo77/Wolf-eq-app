package com.ecnu.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "朋友圈嘴替入参")
public class MomentsProxyDTO {

    @Schema(description = "用户输入的心情/场景描述")
    private String userMessage;
}
