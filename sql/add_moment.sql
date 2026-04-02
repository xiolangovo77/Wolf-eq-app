CREATE TABLE `moment` (
                          `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
                          `sync_status` TINYINT(1) DEFAULT 0 COMMENT '同步状态：0-未同步，1-已同步',
                          `content` VARCHAR(255) COMMENT '内容',
                          `scene_description` TEXT COMMENT '场景描述',

    -- 基础通用字段
                          `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
                          `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='朋友圈文案表';
