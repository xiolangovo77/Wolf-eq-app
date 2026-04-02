ALTER TABLE dialogue_record
    ADD COLUMN IF NOT EXISTS chat_room_id BIGINT NOT NULL;

COMMENT ON COLUMN dialogue_record.chat_room_id IS '对话房间ID';
