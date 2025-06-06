-- Удаляем избыточные индексы

-- chat_links: PRIMARY KEY (chat_id, link_id) уже обеспечивает быстрый поиск по chat_id
DROP INDEX IF EXISTS idx_chat_links_chat_id;

-- chat_link_tags: PRIMARY KEY (chat_id, link_id, tag_id) уже обеспечивает поиск по chat_id
DROP INDEX IF EXISTS idx_chat_link_tags_chat_id;

-- chat_link_filters: PRIMARY KEY (chat_id, link_id, filter_id) уже обеспечивает поиск по chat_id  
DROP INDEX IF EXISTS idx_chat_link_filters_chat_id;

-- chat_tags: PRIMARY KEY (chat_id, tag_id) уже обеспечивает поиск по chat_id
DROP INDEX IF EXISTS idx_chat_tags_chat_id;

-- Удаляем редко используемые индексы на tag_id
DROP INDEX IF EXISTS idx_chat_tags_tag_id;
DROP INDEX IF EXISTS idx_chat_link_tags_tag_id;

-- Оставляем только действительно нужные индексы:
-- idx_links_last_updated - для сортировки по времени обновления
-- idx_chat_links_link_id - для поиска чатов по ссылке
-- idx_chat_link_filters_filter_id - для join'ов с фильтрами (если используется)

-- Комментарий: Теперь у нас есть только необходимые индексы:
-- 1. Автоматические индексы на PRIMARY KEY и UNIQUE колонки
-- 2. idx_links_last_updated - для temporal queries  
-- 3. idx_chat_links_link_id - для reverse lookup (чаты по ссылке)
-- 4. idx_chat_link_filters_filter_id - для join performance 