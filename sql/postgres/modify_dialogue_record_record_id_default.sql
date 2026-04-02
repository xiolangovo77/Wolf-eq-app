ALTER TABLE dialogue_record
    ALTER COLUMN record_id SET DEFAULT 0;

COMMENT ON COLUMN dialogue_record.record_id IS '关联的情商记录ID (eq_growth_record.id)';
