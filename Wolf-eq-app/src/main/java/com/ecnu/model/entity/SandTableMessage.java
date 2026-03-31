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
    @Schema(description = "沙盘聊天消息")
    public class SandTableMessage {
        @Schema(description = "对话轮次")
        private Integer roundNum;

        @Schema(description = "角色：user-用户, npc-AI考官")
        private String role;

        @Schema(description = "对话内容")
        private String content;
    }
