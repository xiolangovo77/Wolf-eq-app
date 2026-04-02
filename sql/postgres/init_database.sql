-- PostgreSQL initialization script
-- Create database manually if needed:
-- CREATE DATABASE wolf_eq_app;
-- Then connect to that database before running this file.

CREATE TABLE IF NOT EXISTS eq_growth_record (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    module_type SMALLINT NOT NULL,
    scenario_description TEXT NOT NULL,
    scene_title VARCHAR(100) NOT NULL,
    opponent_identity VARCHAR(30) NOT NULL,
    relationship VARCHAR(50) NOT NULL,
    total_score INT NOT NULL,
    score_self_awareness INT NOT NULL,
    score_self_management INT NOT NULL,
    score_social_awareness INT NOT NULL,
    score_relation_management INT NOT NULL,
    reason_text TEXT NOT NULL,
    advice_text TEXT NOT NULL,
    is_deleted SMALLINT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_user_id ON eq_growth_record (user_id);
CREATE INDEX IF NOT EXISTS idx_create_time ON eq_growth_record (create_time);

CREATE TABLE IF NOT EXISTS dialogue_record (
    id BIGSERIAL PRIMARY KEY,
    record_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    round_num INT NOT NULL,
    role VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    npc_emotion_score INT,
    is_deleted SMALLINT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_record_id ON dialogue_record (record_id);

CREATE TABLE IF NOT EXISTS user_info (
    id BIGSERIAL PRIMARY KEY,
    openid VARCHAR(128) NOT NULL UNIQUE,
    nickname VARCHAR(50) DEFAULT '匿名修炼者',
    avatar_url VARCHAR(255),
    is_deleted SMALLINT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE eq_growth_record IS '情商成长记录表（体检报告沉淀）';
COMMENT ON TABLE dialogue_record IS '沙盘多轮对话记录表';
COMMENT ON TABLE user_info IS '小程序用户基础表';
