-- Удаляем избыточные индексы
DROP INDEX IF EXISTS idx_chat_links_chat_id;

DROP INDEX IF EXISTS idx_chat_link_tags_chat_id;

DROP INDEX IF EXISTS idx_chat_link_filters_chat_id;

DROP INDEX IF EXISTS idx_chat_tags_chat_id;

DROP INDEX IF EXISTS idx_chat_tags_tag_id;
DROP INDEX IF EXISTS idx_chat_link_tags_tag_id;

