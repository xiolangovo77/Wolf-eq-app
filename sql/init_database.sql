-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS `wolf_eq_app` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `wolf_eq_app`;

CREATE TABLE `eq_growth_record` (
                                    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
                                    `user_id` BIGINT NOT NULL COMMENT '用户ID',
                                    `module_type` TINYINT NOT NULL COMMENT '记录来源：1-诊断扫描, 2-沙盘演练',
                                    `scenario_description` TEXT NOT NULL COMMENT '场景描述/标签',
                                    `scene_title` VARCHAR(100) NOT NULL COMMENT '场景标题',
                                    `opponent_identity` VARCHAR(30) NOT NULL COMMENT '对方身份：直属领导、同事、客户、父母等',
                                    `relationship` VARCHAR(50) NOT NULL COMMENT '双方关系：向上社交、平级协作、向下社交、亲密关系、萍水相逢等',

    -- 得分沉淀
                                    `total_score` INT NOT NULL COMMENT '总得分',
                                    `score_self_awareness` INT NOT NULL COMMENT '自我认知（情绪觉察）',
                                    `score_self_management` INT NOT NULL COMMENT '自我管理（情绪调控）',
                                    `score_social_awareness` INT NOT NULL COMMENT '社会认知（共情感知）',
                                    `score_relation_management` INT NOT NULL COMMENT '关系管理（社交互动）',

    -- 总结沉淀
                                    `reason_text` TEXT NOT NULL COMMENT '评分原因 (scoreReason)',
                                    `advice_text` TEXT NOT NULL COMMENT '成长建议/话术处方 (actionableAdvice)',

    -- 基础通用字段
                                    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
                                    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

                                    INDEX `idx_user_id` (`user_id`),
                                    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='情商成长记录表（体检报告沉淀）';

CREATE TABLE `dialogue_record` (
                                   `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
                                   `record_id` BIGINT NOT NULL COMMENT '关联的情商记录ID (eq_growth_record.id)',
                                   `user_id` BIGINT NOT NULL COMMENT '用户ID',
                                   `round_num` INT NOT NULL COMMENT '对话轮次 (1, 2, 3...)',
                                   `role` VARCHAR(20) NOT NULL COMMENT '角色：user-用户, npc-AI考官',
                                   `content` TEXT NOT NULL COMMENT '对话内容',
                                   `npc_emotion_score` INT COMMENT 'NPC当前情绪值/血条 (仅当 role 为 npc 时记录)',

    -- 基础通用字段
                                   `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
                                   `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                   `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

                                   INDEX `idx_record_id` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='沙盘多轮对话记录表';

CREATE TABLE `user_info` (
                             `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
                             `openid` VARCHAR(128) NOT NULL UNIQUE COMMENT '微信小程序 OpenID',
                             `nickname` VARCHAR(50) DEFAULT '匿名修炼者' COMMENT '用户昵称',
                             `avatar_url` VARCHAR(255) COMMENT '用户头像',

    -- 基础通用字段
                             `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
                             `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小程序用户基础表';