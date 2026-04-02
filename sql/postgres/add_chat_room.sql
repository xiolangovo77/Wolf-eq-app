CREATE TABLE IF NOT EXISTS chat_room (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    chat_type SMALLINT NOT NULL,
    conversation_id VARCHAR(64) NOT NULL,
    title VARCHAR(200),
    last_message_time TIMESTAMP,
    is_deleted SMALLINT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_chat_room_user_type_conv_active
    ON chat_room (user_id, chat_type, conversation_id)
    WHERE is_deleted = 0;

CREATE INDEX IF NOT EXISTS idx_chat_room_user_type_time
    ON chat_room (user_id, chat_type, last_message_time DESC, id DESC);

COMMENT ON TABLE chat_room IS '聊天会话/房间表（与 message 表通过 user_id、chat_type、conversation_id 关联）';
COMMENT ON COLUMN chat_room.chat_type IS '聊天类型，与 message.chat_type 一致：1-情商教练';
COMMENT ON COLUMN chat_room.conversation_id IS '会话ID，与 message.conversation_id 一致';
COMMENT ON COLUMN chat_room.title IS '会话标题，可空';
COMMENT ON COLUMN chat_room.last_message_time IS '最后一条消息时间，用于列表排序';
