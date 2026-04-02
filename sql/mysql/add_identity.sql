CREATE TABLE `opponent_identity` (
                                 `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
                                 `identity` VARCHAR(50) NOT NULL COMMENT '对方身份名称/标识（例如：职场新人、管理层、销售精英等）',

    -- 基础通用字段
                                 `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
                                 `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对方身份字典表';