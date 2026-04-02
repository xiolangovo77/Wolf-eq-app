CREATE TABLE IF NOT EXISTS moment (
    id BIGSERIAL PRIMARY KEY,
    sync_status SMALLINT DEFAULT 0,
    content VARCHAR(255),
    scene_description TEXT,
    is_deleted SMALLINT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE moment IS '朋友圈文案表';
