CREATE TABLE IF NOT EXISTS message (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    is_deleted SMALLINT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    content TEXT NOT NULL,
    role SMALLINT NOT NULL,
    chat_type SMALLINT NOT NULL DEFAULT 1,
    conversation_id VARCHAR(64) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_message_user_id ON message (user_id);
CREATE INDEX IF NOT EXISTS idx_message_create_time ON message (create_time);
CREATE INDEX IF NOT EXISTS idx_message_user_chat_conversation ON message (user_id, chat_type, conversation_id, is_deleted, id);

COMMENT ON TABLE message IS '消息记录表';
COMMENT ON COLUMN message.role IS '角色：1-user，2-coach';
COMMENT ON COLUMN message.chat_type IS '聊天类型：1-情商教练';
COMMENT ON COLUMN message.conversation_id IS '会话ID';
