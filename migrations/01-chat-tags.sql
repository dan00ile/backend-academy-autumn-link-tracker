CREATE TABLE chat_tags
(
    chat_id BIGINT NOT NULL REFERENCES chats (id) ON DELETE CASCADE,
    tag_id  BIGINT NOT NULL REFERENCES tags (id) ON DELETE CASCADE,
    PRIMARY KEY (chat_id, tag_id)
);

CREATE INDEX idx_chat_tags_chat_id ON chat_tags (chat_id);
CREATE INDEX idx_chat_tags_tag_id ON chat_tags (tag_id);

INSERT INTO chat_tags (chat_id, tag_id)
SELECT DISTINCT chat_id, tag_id
FROM chat_link_tags; 