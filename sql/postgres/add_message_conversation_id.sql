ALTER TABLE message
    ADD COLUMN IF NOT EXISTS conversation_id VARCHAR(64);

UPDATE message
SET conversation_id = 'default'
WHERE conversation_id IS NULL;

ALTER TABLE message
    ALTER COLUMN conversation_id SET NOT NULL;

CREATE INDEX IF NOT EXISTS idx_message_user_chat_conversation
    ON message (user_id, chat_type, conversation_id, is_deleted, id);

COMMENT ON COLUMN message.conversation_id IS '会话ID';
