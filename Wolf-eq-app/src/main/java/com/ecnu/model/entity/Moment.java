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
@Schema(description = "朋友圈文案实体类")
public class Moment {

    @Schema(description = "主键 ID")
    private Long id;

    @Schema(description = "同步状态：0-未同步，1-已同步")
    private Integer syncStatus;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "场景描述")
    private String sceneDescription;

    @Hidden
    @Schema(description = "逻辑删除标志：0-未删除，1-已删除")
    private Integer isDeleted;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
