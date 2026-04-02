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
@Schema(description = "消息实体类")
public class Message {

    @Schema(description = "主键 ID")
    private Long id;

    @Schema(description = "用户 ID")
    private Long userId;

    @Hidden
    @Schema(description = "逻辑删除标志：0-未删除，1-已删除")
    private Integer isDeleted;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "角色：1-user，2-coach")
    private Integer role;

    @Schema(description = "聊天类型：1-情商教练")
    private Integer chatType;

    @Schema(description = "会话ID")
    private String conversationId;
}
