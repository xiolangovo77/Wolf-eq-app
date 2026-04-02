ALTER TABLE `dialogue_record`
    MODIFY `record_id` BIGINT NOT NULL DEFAULT 0 COMMENT '关联的情商记录ID (eq_growth_record.id)';